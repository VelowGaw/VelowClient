"""Assemble one Fabric jar from the exact remapped engines built by this workflow."""
import json
import os
import sys
import tempfile
from functools import lru_cache
from types import MappingProxyType
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZIP_STORED, ZipFile, ZipInfo

LEGACY_TARGETS = ('1.20.1', '1.21.1', '1.21.4')
RELEASE_TARGETS = (*LEGACY_TARGETS, '1.21.11', '26.3')


def java_level(mc):
    return 25 if mc == '26.3' else 17 if mc == '1.20.1' else 21


def engine_contract(mc):
    native = mc == '26.3'
    entrypoints = {'client': ['io.github.velowgaw.velow.VelowClient']}
    if not native:
        entrypoints['main'] = ['io.github.velowgaw.velow.BadgeRelay']
    mixin = 'velowclient26.mixins.json' if native else 'velowclient12111.mixins.json' if mc == '1.21.11' else 'velowclient.mixins.json'
    return ('client' if native else '*', entrypoints, [mixin])


def cosmetic_classes(mc):
    classes = ('modules/CosmeticCatalog', 'modules/CosmeticCatalog$Slot', 'modules/CosmeticCatalog$Item',
               'modules/CosmeticSettings', 'modules/CosmeticPlayers', 'modules/CosmeticPreviewState',
               'modules/CosmeticAnimation', 'modules/CosmeticAnimation$Profile', 'modules/CosmeticAnimation$Pose',
               'ui/WardrobePreview', 'modules/CosmeticGeometry', 'modules/CosmeticGeometry$Box',
               'modules/CosmeticGeometry$Part', 'modules/CosmeticGeometry$Shape',
               'modules/CosmeticMesh', 'modules/CosmeticMesh$Vertex', 'modules/CosmeticMesh$Surface',
               'cosmetics/CosmeticMeshPart', 'cosmetics/CosmeticMeshPart$MeshCuboid',
               'cosmetics/CosmeticMeshPart$Section', 'cosmetics/CosmeticMeshPart$Bounds',
               'cosmetics/CosmeticRenderer',
               'cosmetics/CosmeticRenderer$Baked', 'cosmetics/CosmeticRenderer$Layer')
    if mc in ('1.21.11', '26.3'):
        classes += ('cosmetics/CosmeticRenderer$CosmeticModel',)
    return tuple('io/github/velowgaw/velow/' + name + '.class' for name in classes)


@lru_cache(maxsize=1)
def cosmetic_assets():
    """The exact offline-generated resources required by the bundled local collection."""
    import capes
    import cosmetics
    resources = {}
    with tempfile.TemporaryDirectory(prefix='velow-cosmetic-contract-') as directory:
        output = Path(directory)
        capes.bake(output)
        for file in sorted(output.iterdir()):
            resources['assets/velowclient/textures/capes/' + file.name] = file.read_bytes()
    for name, content in cosmetics.assets().items():
        resources['assets/velowclient/textures/cosmetics/' + name] = content
    if len(resources) != 34:
        raise ValueError('Expected 32 cosmetic textures and two preview atlases')
    return MappingProxyType(resources)


def verify_cosmetic_assets(names, read):
    """Reject absent, stale, duplicate or extra collection resources before they can ship."""
    expected = cosmetic_assets()
    prefixes = ('assets/velowclient/textures/capes/', 'assets/velowclient/textures/cosmetics/')
    actual = [name for name in names if name.startswith(prefixes)]
    if len(actual) != len(set(actual)) or set(actual) != set(expected):
        raise ValueError('Packaged cosmetics do not match the 32-item local collection')
    for name, content in expected.items():
        if read(name) != content:
            raise ValueError(f'Packaged cosmetic texture or atlas differs from its baked definition: {name}')


def assemble(targets, root=Path('.')):
    # Never publish a partial matrix, even when a toolchain or game test fails.
    if not isinstance(targets, list) or targets != list(RELEASE_TARGETS):
        raise ValueError(f'Release targets must be exactly {list(RELEASE_TARGETS)}')
    props = dict(line.split('=', 1) for line in (root / 'gradle.properties').read_text().splitlines() if '=' in line)
    version = props['mod_version']
    source = root / 'src/main/resources'
    manifest = json.loads((source / 'fabric.mod.json').read_text())
    for key in ('entrypoints', 'mixins', 'custom'):
        manifest.pop(key, None)
    manifest.update(id='velowclient', name='VelowClient', version=version, jars=[],
                    icon='assets/velowclient/icon.png',
                    description='Velow performance controls, customizable HUD and opt-in gameplay utilities for Minecraft Java.')
    manifest['depends'] = {'minecraft': targets, 'java': '>=17', 'fabric-api': '*',
                           'fabricloader': '>=' + props['loader_version'], 'velowclient_engine': '*'}
    engines = []
    for mc in targets:
        engine = root / 'engines' / f'VelowClient-{version}+mc{mc}.jar'
        with ZipFile(engine) as src:
            names = src.namelist()
            if len(names) != len(set(names)) or src.testzip() is not None:
                raise ValueError(f'{mc}: corrupt or duplicate engine entries')
            if not set(cosmetic_classes(mc)).issubset(names):
                raise ValueError(f'{mc}: missing production cosmetic classes')
            data = json.loads(src.read('fabric.mod.json'))
            java = java_level(mc)
            environment, entrypoints, mixins = engine_contract(mc)
            expected = {'minecraft': mc, 'velowclient': version, 'java': f'>={java}',
                        'fabricloader': '>=' + props['loader_version'], 'fabric-api': '*'}
            if (data.get('id') != 'velowclient_engine' or data.get('version') != f'{version}-mc.{mc}'
                    or data.get('depends') != expected or data.get('environment') != environment
                    or data.get('entrypoints') != entrypoints or data.get('mixins') != mixins):
                raise ValueError(f'{mc}: engine metadata does not match the release')
            if any(path.startswith('assets/') or path.endswith('.jar') or path.endswith('Test.class')
                    or any(name in path for name in ('SmokeClient', 'IntegrationCheck', 'RenderScene', 'ScenePlayer', 'PeerCheck', 'MenuBenchmark', 'MenuMetrics', 'ParticleBenchmark', 'ZoomCheck', 'CrosshairCheck', 'HudCheck', 'CosmeticRenderCheck', 'CosmeticVolumeCheck'))
                   for path in names):
                raise ValueError(f'{mc}: engine contains shared resources, nested mods or test drivers')
        path = 'META-INF/jars/' + engine.name
        manifest['jars'].append({'file': path})
        engines.append((path, engine.read_bytes()))
    verify_cosmetic_assets((file.relative_to(source).as_posix() for file in (source / 'assets').rglob('*')
                            if file.is_file()), lambda name: (source / name).read_bytes())
    icon = (source / manifest['icon']).read_bytes()
    output = root / 'dist' / f'VelowClient-{version}.jar'
    output.parent.mkdir(exist_ok=True)
    with tempfile.NamedTemporaryFile(dir=output.parent, suffix='.tmp', delete=False) as file:
        temp = Path(file.name)
    try:
        with ZipFile(temp, 'w') as jar:
            for path, content in engines:
                jar.writestr(ZipInfo(path), content, ZIP_STORED)
            badge_icon = 'assets/velowclient/textures/font/icon.png'
            # Keep historical assets in Git for older releases, outside the 2.0 download.
            retired = {'plex-regular.ttf', 'plex-medium.ttf', 'geist-mono-medium.ttf',
                       'inter-regular.ttf', 'inter-semibold.ttf', 'inter-medium.ttf', 'outfit.ttf',
                       'poppins-regular.ttf', 'poppins-medium.ttf', 'poppins-semibold.ttf'}
            for file in sorted((source / 'assets').rglob('*')):
                if file.parent == source / 'assets/velowclient/font' and file.name in retired:
                    continue
                if file.is_file() and file.relative_to(source).as_posix() != badge_icon:
                    jar.writestr(ZipInfo(file.relative_to(source).as_posix()), file.read_bytes(), ZIP_DEFLATED)
            jar.writestr(ZipInfo(badge_icon), icon, ZIP_DEFLATED)
            jar.writestr(ZipInfo('fabric.mod.json'), json.dumps(manifest, indent=2), ZIP_DEFLATED)
        temp.replace(output)
    finally:
        temp.unlink(missing_ok=True)
    return output


if __name__ == '__main__':
    if sys.argv[1:] == ['--targets']:
        print(json.dumps(RELEASE_TARGETS, separators=(',', ':')))
    elif sys.argv[1:] == ['--legacy-targets']:
        print(json.dumps(LEGACY_TARGETS, separators=(',', ':')))
    elif os.environ.get('GITHUB_ACTIONS') != 'true':
        sys.exit('Packaging is handled by GitHub Actions.')
    else:
        output = assemble(json.loads(sys.argv[1]))
        print(f'{output}: {len(RELEASE_TARGETS)} engines, {output.stat().st_size} bytes')

