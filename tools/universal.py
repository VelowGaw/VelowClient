"""Assemble one Fabric jar from the exact remapped engines built by this workflow."""
import json
import os
import sys
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZIP_STORED, ZipFile, ZipInfo

if os.environ.get('GITHUB_ACTIONS') != 'true':
    sys.exit('Packaging is handled by GitHub Actions.')

props = dict(line.split('=', 1) for line in Path('gradle.properties').read_text().splitlines() if '=' in line)
version = props['mod_version']
targets = json.loads(sys.argv[1])
source = Path('src/main/resources')
manifest = json.loads((source / 'fabric.mod.json').read_text())
for key in ('entrypoints', 'mixins', 'custom'):
    del manifest[key]
manifest.update(id='velowclient', name='VelowClient', version=version, jars=[],
                icon='assets/velowclient/icon.png',
                description='Opt-in terrain, crowd, particle and frame-rate controls for Minecraft Java.')
manifest['depends'] = {'minecraft': targets, 'java': '>=17', 'fabric-api': '*',
                       'fabricloader': '>=' + props['loader_version'], 'velowclient_engine': '*'}

output = Path('dist') / f'VelowClient-{version}.jar'
output.parent.mkdir(exist_ok=True)
with ZipFile(output, 'w') as jar:
    for mc in targets:
        engine = Path('engines') / f'VelowClient-{version}+mc{mc}.jar'
        with ZipFile(engine) as src:
            data = json.loads(src.read('fabric.mod.json'))
            assert data['id'] == 'velowclient_engine' and data['version'] == f'{version}-mc.{mc}'
            assert data['depends']['minecraft'] == mc and data['depends']['velowclient'] == version
            assert not any(path.startswith('assets/') for path in src.namelist())
        path = 'META-INF/jars/' + engine.name
        manifest['jars'].append({'file': path})
        jar.writestr(ZipInfo(path), engine.read_bytes(), ZIP_STORED)
    for file in sorted((source / 'assets').rglob('*')):
        if file.is_file():
            jar.writestr(ZipInfo(file.relative_to(source).as_posix()), file.read_bytes(), ZIP_DEFLATED)
    icon = (source / manifest['icon']).read_bytes()
    jar.writestr(ZipInfo('assets/velowclient/textures/font/icon.png'), icon, ZIP_DEFLATED)
    jar.writestr(ZipInfo('fabric.mod.json'), json.dumps(manifest, indent=2), ZIP_DEFLATED)
print(f'{output}: {len(targets)} engines, {output.stat().st_size} bytes')
