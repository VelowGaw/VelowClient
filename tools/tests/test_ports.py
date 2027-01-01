"""Regression contracts for the new engine adapters and baseline isolation."""
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]


class PortsTest(unittest.TestCase):
    def test_native_utilities_use_native_key_constants_not_glfw_numbers(self):
        with tempfile.TemporaryDirectory() as output:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-tools26.py'), output], check=True)
            source = (Path(output) / 'io/github/velowgaw/velow/ClientTools.java').read_text()
            self.assertIn('InputConstants.UNKNOWN.getValue()', source)
            self.assertIn('InputConstants.KEY_C', source)
            self.assertNotIn('GLFW', source)
            self.assertNotIn('InputConstants.Type.KEYBOARD,-1', source)
            self.assertNotIn('InputConstants.Type.KEYBOARD,67', source)

    def test_benchmark_entrypoints_do_not_link_new_ui_types(self):
        for base in ('src', 'next/src'):
            source = (ROOT / base / 'smoke/java/io/github/velowgaw/velow/SmokeClient.java').read_text()
            for name in ('HomeScreen', 'HubScreen', 'HudEditorScreen', 'ClientTools'):
                self.assertNotIn(name, source)
            self.assertIn('Class.forName(', source)
            self.assertLess(source.index('velow.menuBenchmark'), source.index('Class.forName('))

    def test_native_text_editors_translate_their_logical_keys(self):
        source = (ROOT / 'next/src/main/java/io/github/velowgaw/velow/ui/ScreenBase.java').read_text()
        for name, logical in (('ESCAPE', 256), ('RETURN', 257), ('BACKSPACE', 259), ('NUMPADENTER', 335)):
            self.assertIn(f'InputConstants.KEY_{name} -> {logical}', source)

    def test_native_drag_and_cps_normalize_sdl_mouse_button_numbers(self):
        source = (ROOT / 'next/src/main/java/io/github/velowgaw/velow/ui/ScreenBase.java').read_text()
        self.assertIn('logicalButton(e.button())', source)
        self.assertIn('InputConstants.MOUSE_BUTTON_LEFT?0:', source)
        with tempfile.TemporaryDirectory() as output:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-ui26.py'), output], check=True)
            editor = (Path(output) / 'io/github/velowgaw/velow/ui/HudEditorScreen.java').read_text()
            self.assertIn('logicalButton(event.button())', editor)

    def test_late_badge_accessor_uses_the_new_declaring_class_and_field(self):
        source = (ROOT / 'late/src/main/java/io/github/velowgaw/velow/mixin/PlayerPartsAccess.java').read_text()
        self.assertIn('@Mixin(PlayerLikeEntity.class)', source)
        self.assertIn('@Accessor("PLAYER_MODE_CUSTOMIZATION_ID")', source)
        self.assertNotIn('PLAYER_MODEL_PARTS', source)

    def test_default_top_row_hud_panels_are_not_blocked_by_the_toolbar(self):
        source = (ROOT / 'src/main/java/io/github/velowgaw/velow/ui/HudEditorScreen.java').read_text()
        self.assertNotIn('if(y<36)', source)
        self.assertIn('if(super.mouseClicked(x,y,button)) return true;', source)

    def test_late_crowd_descriptor_uses_the_declaring_package(self):
        with tempfile.TemporaryDirectory() as output:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-12111.py'), output], check=True)
            source = (Path(output) / 'io/github/velowgaw/velow/mixin/PlayerDetailMixin.java').read_text()
            self.assertIn('updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;', source)
            self.assertIn('import net.minecraft.entity.PlayerLikeEntity;', source)
            self.assertIn('velow$detail(PlayerLikeEntity player,', source)
            self.assertNotIn('AbstractClientPlayerEntity', source)
            self.assertNotIn('client/network/PlayerLikeEntity', source)

    def test_late_adapter_removes_only_its_own_obsolete_generated_overrides(self):
        for relative in ('mixin/PlayerPartsAccess.java', 'cosmetics/CosmeticMeshPart.java'):
            with self.subTest(relative=relative), tempfile.TemporaryDirectory() as output:
                old = Path(output) / ('io/github/velowgaw/velow/' + relative)
                old.parent.mkdir(parents=True)
                old.write_text('// Generated from shared sources; edit the source or adapter.\nold output')
                subprocess.run([sys.executable, str(ROOT / 'tools/port-12111.py'), output], check=True)
                self.assertFalse(old.exists())
                old.write_text('// user-owned file')
                result = subprocess.run([sys.executable, str(ROOT / 'tools/port-12111.py'), output], capture_output=True)
                self.assertNotEqual(0, result.returncode)
                self.assertEqual('// user-owned file', old.read_text())

    def test_late_adapter_is_repeatable_without_rewriting_unrelated_files(self):
        with tempfile.TemporaryDirectory() as output:
            command = [sys.executable, str(ROOT / 'tools/port-12111.py'), output]
            subprocess.run(command, check=True)
            root = Path(output)
            first = {file.relative_to(root): file.read_bytes() for file in root.rglob('*.java')}
            custom = root / 'Custom.java'
            custom.write_text('// user-owned file')
            subprocess.run(command, check=True)
            second = {file.relative_to(root): file.read_bytes() for file in root.rglob('*.java') if file != custom}
            self.assertEqual(first, second)
            self.assertEqual('// user-owned file', custom.read_text())

    def test_late_debris_hook_follows_its_new_world_owner(self):
        with tempfile.TemporaryDirectory() as output:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-12111.py'), output], check=True)
            source = (Path(output) / 'io/github/velowgaw/velow/mixin/ParticleManagerMixin.java').read_text()
            self.assertNotIn('addBlockBreakParticles', source)
            self.assertIn('skipAmbient(type,', source)
        source = (ROOT / 'late/src/main/java/io/github/velowgaw/velow/mixin/DebrisMixin.java').read_text()
        self.assertIn('@Mixin(ClientWorld.class)', source)
        self.assertIn('method="addBlockBreakParticles"', source)

    def test_native_entity_filter_uses_a_primitive_return_modifier(self):
        source = (ROOT / 'next/src/main/java/io/github/velowgaw/velow/mixin/FrameMixin.java').read_text()
        self.assertIn('@ModifyReturnValue(method = "isEntityVisible"', source)
        self.assertNotIn('CallbackInfoReturnable', source)

    def test_late_weather_limits_the_option_value_not_a_removed_constant(self):
        source = (ROOT / 'late/src/main/java/io/github/velowgaw/velow/mixin/WeatherMixin.java').read_text()
        self.assertIn('@ModifyExpressionValue(method="buildPrecipitationPieces"', source)
        self.assertIn('Ljava/lang/Integer;intValue()I', source)
        self.assertNotIn('@ModifyConstant', source)

    def test_production_tasks_identify_the_exact_jar_outside_the_run_directory(self):
        for build in ('build.gradle', 'late/build.gradle', 'next/build.gradle'):
            with self.subTest(build=build):
                source = (ROOT / build).read_text()
                self.assertIn("jvmArgs.add('-Dvelow.testJar='+testedJar)", source)
                self.assertIn('files(testedJar)', source)
                self.assertIn('.absolutePath', source)
        source = (ROOT / 'src/smoke/shared/io/github/velowgaw/velow/ParticleBenchmark.java').read_text()
        self.assertIn('System.getProperty("velow.testJar")', source)
        self.assertNotIn('Path.of("dist/', source)


if __name__ == '__main__':
    unittest.main()
