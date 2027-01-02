"""Release contract checks using synthetic engines; no Minecraft download or launch."""
import importlib.util
import json
from pathlib import Path
import tempfile
import sys
import unittest
import warnings
from zipfile import ZipFile

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

spec = importlib.util.spec_from_file_location('universal', Path(__file__).resolve().parents[1] / 'universal.py')
universal = importlib.util.module_from_spec(spec)
spec.loader.exec_module(universal)


class UniversalTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.targets = list(universal.RELEASE_TARGETS)
        (self.root / 'gradle.properties').write_text('mod_version=1.5\nloader_version=0.20.1\n')
        self.source = self.root / 'src/main/resources'
        self.source.mkdir(parents=True)
        (self.source / 'fabric.mod.json').write_text(json.dumps({
            'schemaVersion': 1, 'entrypoints': {}, 'mixins': [], 'custom': {}}))
        self.assets = self.source / 'assets/velowclient'
        self.assets.mkdir(parents=True)
        (self.assets / 'icon.png').write_bytes(b'fixture-icon')
        for name, content in universal.cosmetic_assets().items():
            file = self.source / name
            file.parent.mkdir(parents=True, exist_ok=True)
            file.write_bytes(content)
        (self.root / 'engines').mkdir()
        for mc in self.targets:
            self.engine(mc)

    def engine(self, mc, change=None, extra=None, omit=None):
        environment, entrypoints, mixins = universal.engine_contract(mc)
        manifest = {
            'id': 'velowclient_engine', 'version': f'1.5-mc.{mc}', 'environment': environment,
            'entrypoints': entrypoints, 'mixins': mixins,
            'depends': {'minecraft': mc, 'velowclient': '1.5', 'fabricloader': '>=0.20.1',
                        'fabric-api': '*', 'java': f'>={universal.java_level(mc)}'}}
        if change:
            change(manifest)
        path = self.root / f'engines/VelowClient-1.5+mc{mc}.jar'
        with ZipFile(path, 'w') as jar:
            jar.writestr('fabric.mod.json', json.dumps(manifest))
            jar.writestr('io/github/velowgaw/velow/VelowClient.class', b'fixture-class')
            for name in universal.cosmetic_classes(mc):
                if name != omit:
                    jar.writestr(name, b'fixture-cosmetic-class')
            if extra:
                jar.writestr(extra, b'fixture-extra')
        return path

    def test_manifest_contains_only_the_exact_supported_matrix(self):
        with ZipFile(universal.assemble(self.targets, self.root)) as jar:
            manifest = json.loads(jar.read('fabric.mod.json'))
            self.assertEqual(self.targets, manifest['depends']['minecraft'])
            self.assertEqual('velowclient', manifest['id'])
            self.assertNotIn('entrypoints', manifest)
            self.assertNotIn('mixins', manifest)
            self.assertNotIn('custom', manifest)
            self.assertEqual(5, len(manifest['jars']))
            self.assertFalse(any(path.endswith('.class') for path in jar.namelist()))
            for mc in self.targets:
                path = f'META-INF/jars/VelowClient-1.5+mc{mc}.jar'
                self.assertEqual((self.root / 'engines' / Path(path).name).read_bytes(), jar.read(path))

    def test_packaging_is_reproducible_and_icons_are_identical(self):
        first = universal.assemble(self.targets, self.root).read_bytes()
        second = universal.assemble(self.targets, self.root).read_bytes()
        self.assertEqual(first, second)
        with ZipFile(universal.assemble(self.targets, self.root)) as jar:
            self.assertEqual(jar.read('assets/velowclient/icon.png'),
                             jar.read('assets/velowclient/textures/font/icon.png'))

    def test_only_active_font_binaries_are_shipped(self):
        fonts = self.assets / 'font'
        fonts.mkdir()
        for file in ('plex-medium.ttf', 'plex-regular.ttf', 'geist-mono-medium.ttf', 'outfit.ttf',
                     'jakarta-regular.ttf', 'jakarta-semibold.ttf', 'poppins-medium.ttf', 'poppins-ofl.txt',
                     'inter-medium.ttf', 'inter-regular.ttf', 'inter-semibold.ttf', 'inter-ofl.txt',
                     'jakarta-bold.ttf', 'jakarta-ofl.txt', 'jetbrains-mono-medium.ttf', 'jetbrains-ofl.txt'):
            (fonts / file).write_bytes(b'fixture')
        with ZipFile(universal.assemble(self.targets, self.root)) as jar:
            self.assertEqual({'jakarta-regular.ttf', 'jakarta-semibold.ttf', 'jakarta-bold.ttf',
                              'jetbrains-mono-medium.ttf', 'jakarta-ofl.txt', 'jetbrains-ofl.txt',
                              'inter-ofl.txt', 'poppins-ofl.txt'},
                             {Path(p).name for p in jar.namelist() if '/font/' in p and not p.endswith('.png')})

    def test_invalid_matrices_are_rejected_before_output(self):
        for targets in ([], self.targets[:2], self.targets + ['26.3'], self.targets + self.targets,
                        list(reversed(self.targets)), '1.21.4', None):
            with self.subTest(targets=targets), self.assertRaises(ValueError):
                universal.assemble(targets, self.root)
        self.assertFalse((self.root / 'dist').exists())

    def test_metadata_drift_is_rejected_even_with_python_optimizations(self):
        for field, value in (('id', 'wrong'), ('version', '1.3'), ('environment', 'client'),
                             ('entrypoints', {}), ('mixins', []), ('depends', {})):
            with self.subTest(field=field):
                self.engine(self.targets[0], lambda m: m.update({field: value}))
                with self.assertRaises(ValueError):
                    universal.assemble(self.targets, self.root)
        self.assertFalse((self.root / 'dist').exists())

    def test_shared_resources_nested_jars_and_test_drivers_cannot_leak(self):
        for extra in ('assets/velowclient/icon.png', 'META-INF/jars/unexpected.jar',
                       'io/github/velowgaw/velow/SmokeClient.class',
                       'io/github/velowgaw/velow/IntegrationCheck.class',
                      'io/github/velowgaw/velow/MenuBenchmark.class',
                      'io/github/velowgaw/velow/MenuMetrics.class',
                       'io/github/velowgaw/velow/ParticleBenchmark.class',
                       'io/github/velowgaw/velow/StackRenderScene.class',
                       'io/github/velowgaw/velow/ZoomCheck.class',
                       'io/github/velowgaw/velow/ZoomCheck$Driver.class',
                       'io/github/velowgaw/velow/CrosshairCheck.class',
                       'io/github/velowgaw/velow/HudCheck.class',
                       'io/github/velowgaw/velow/CosmeticRenderCheck.class',
                       'io/github/velowgaw/velow/CosmeticRenderCheck$Driver.class',
                       'io/github/velowgaw/velow/modules/CosmeticSettingsTest.class',
                       'io/github/velowgaw/velow/CrosshairCheck$Driver.class',
                      'io/github/velowgaw/velow/PeerCheck$Guest.class'):
            with self.subTest(extra=extra):
                self.engine(self.targets[0], extra=extra)
                with self.assertRaises(ValueError):
                    universal.assemble(self.targets, self.root)

    def test_duplicate_zip_entries_are_rejected(self):
        path = self.root / f'engines/VelowClient-1.5+mc{self.targets[0]}.jar'
        with warnings.catch_warnings():
            warnings.simplefilter('ignore', UserWarning)
            with ZipFile(path, 'a') as jar:
                jar.writestr('fabric.mod.json', '{}')
        with self.assertRaises(ValueError):
            universal.assemble(self.targets, self.root)

    def test_failed_assembly_preserves_the_previous_candidate(self):
        output = universal.assemble(self.targets, self.root)
        previous = output.read_bytes()
        (self.assets / 'icon.png').unlink()
        with self.assertRaises(FileNotFoundError):
            universal.assemble(self.targets, self.root)
        self.assertEqual(previous, output.read_bytes())
        self.assertEqual([output], list(output.parent.iterdir()))

    def test_native_engine_requires_java25_and_client_only_metadata(self):
        for field, value in (('environment', '*'), ('mixins', ['velowclient.mixins.json']),
                             ('entrypoints', {'main': ['io.github.velowgaw.velow.BadgeRelay']})):
            with self.subTest(field=field):
                self.engine('26.3', lambda m: m.update({field: value}))
                with self.assertRaisesRegex(ValueError, '26.3'):
                    universal.assemble(self.targets, self.root)
        self.engine('26.3', lambda m: m['depends'].update(java='>=21'))
        with self.assertRaises(ValueError):
            universal.assemble(self.targets, self.root)

    def test_all_ten_capes_and_both_exact_atlases_are_in_the_outer_jar(self):
        expected = universal.cosmetic_assets()
        self.assertEqual(12, len(expected))
        with ZipFile(universal.assemble(self.targets, self.root)) as jar:
            universal.verify_cosmetic_assets(jar.namelist(), jar.read)
            for name, content in expected.items():
                self.assertEqual(content, jar.read(name), name)
        with self.assertRaises(TypeError):
            expected['injected'] = b'not-an-asset'

    def test_every_missing_or_changed_collection_resource_rejects_assembly_and_preserves_candidate(self):
        output = universal.assemble(self.targets, self.root)
        previous = output.read_bytes()
        for name, content in universal.cosmetic_assets().items():
            path = self.source / name
            with self.subTest(name=name, change='missing'):
                path.unlink()
                with self.assertRaisesRegex(ValueError, 'cosmetics'):
                    universal.assemble(self.targets, self.root)
                self.assertEqual(previous, output.read_bytes())
            with self.subTest(name=name, change='stale'):
                path.write_bytes(content[:-1]+bytes([content[-1]^1]))
                with self.assertRaisesRegex(ValueError, 'baked definition'):
                    universal.assemble(self.targets, self.root)
                self.assertEqual(previous, output.read_bytes())
            path.write_bytes(content)
        self.assertEqual([output], list(output.parent.iterdir()))

    def test_extra_and_duplicate_collection_entries_are_rejected(self):
        names = list(universal.cosmetic_assets())
        read = universal.cosmetic_assets().__getitem__
        for changed in (names+[names[0]], names+['assets/velowclient/textures/cosmetics/unlisted.png']):
            with self.assertRaisesRegex(ValueError, 'ten-cape'):
                universal.verify_cosmetic_assets(changed, read)
        extra = self.assets / 'textures/cosmetics/unlisted.png'
        extra.write_bytes(b'not-a-catalog-item')
        with self.assertRaisesRegex(ValueError, 'ten-cape'):
            universal.assemble(self.targets, self.root)
        self.assertFalse((self.root / 'dist').exists())

    def test_every_engine_must_bundle_the_actual_cape_catalog_settings_and_preview(self):
        for mc in self.targets:
            for name in universal.cosmetic_classes(mc):
                with self.subTest(mc=mc, missing=name):
                    self.engine(mc, omit=name)
                    with self.assertRaisesRegex(ValueError, 'missing production cosmetic classes'):
                        universal.assemble(self.targets, self.root)
            self.engine(mc)
        self.assertFalse((self.root / 'dist').exists())

    def test_retired_accessory_classes_cannot_survive_in_any_engine(self):
        for mc in self.targets:
            for name in ('cosmetics/CosmeticRenderer.class', 'cosmetics/CosmeticMeshPart$Section.class',
                         'modules/CosmeticGeometry$Box.class', 'modules/CosmeticMesh.class',
                         'modules/CosmeticAnimation$Pose.class'):
                with self.subTest(mc=mc, retired=name):
                    self.engine(mc, extra='io/github/velowgaw/velow/' + name)
                    with self.assertRaisesRegex(ValueError, 'retired accessory classes'):
                        universal.assemble(self.targets, self.root)
            self.engine(mc)
        self.assertFalse((self.root / 'dist').exists())

    def test_all_five_targets_are_required_including_the_new_engines(self):
        self.assertEqual(['1.20.1', '1.21.1', '1.21.4', '1.21.11', '26.3'], self.targets)
        with self.assertRaises(ValueError):
            universal.assemble(list(universal.LEGACY_TARGETS), self.root)


if __name__ == '__main__':
    unittest.main()
