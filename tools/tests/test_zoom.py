"""Zoom adapter contracts complement shared state tests and actual production input/FOV checks."""
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]
JAVA = 'io/github/velowgaw/velow/'


class ZoomTest(unittest.TestCase):
    def test_late_adapter_keeps_key_matching_and_the_settings_page(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-12111.py'), directory], check=True)
            output = Path(directory) / JAVA
            tools = (output / 'ClientTools.java').read_text()
            self.assertIn('zoomKey(net.minecraft.client.input.KeyInput key,int action)', tools)
            self.assertIn('zoom.matchesKey(key)', tools)
            self.assertNotIn('zoom.matchesKey(key,scan)', tools)
            screen = (output / 'ui/ModuleSettingsScreen.java').read_text()
            self.assertIn('net.minecraft.client.gui.Click event,boolean doubleClick', screen)
            self.assertIn('matrices.scale((float)view.scaleX(),(float)view.scaleY())', screen)
            self.assertIn('parent.shouldPause()', screen)

    def test_native_adapter_uses_native_keys_and_preserves_raw_mouse_numbers(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-tools26.py'), directory], check=True)
            tools = (Path(directory) / JAVA / 'ClientTools.java').read_text()
            self.assertIn('zoomKey(net.minecraft.client.input.KeyEvent key,int action)', tools)
            self.assertIn('zoom.matches(key)', tools)
            self.assertIn('KeyMappingHelper.getBoundKeyOf(zoom)', tools)
            self.assertIn('InputConstants.Type.MOUSE.getOrCreate(button)', tools)
            self.assertIn('c.gui.overlay()==null', tools)
            self.assertNotIn('c.getOverlay()', tools)
            self.assertNotIn('InputUtil', tools)
            self.assertNotIn('GLFW', tools)
        mixin = (ROOT / 'next/src/main/java' / JAVA / 'mixin/MouseInputMixin.java').read_text()
        self.assertIn('ClientTools.zoomMouse(input.button(),action)', mixin)

    def test_native_settings_ui_ports_close_pause_input_and_matrix_operations(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-ui26.py'), directory], check=True)
            output = Path(directory) / JAVA / 'ui'
            screen = (output / 'ModuleSettingsScreen.java').read_text()
            for legacy in ('net.minecraft.text', 'DrawContext', 'MinecraftClient', 'this::close', 'parent.shouldPause()', ',1);'):
                self.assertNotIn(legacy, screen)
            for native in ('Component.literal', 'this::onClose', 'parent.isPauseScreen()', 'MouseButtonEvent event,boolean doubleClick',
                           'matrices.scale((float)view.scaleX(),(float)view.scaleY())', 'logicalButton(event.button())'):
                self.assertIn(native, screen)
            self.assertIn('new ModuleSettingsScreen(this,f)', (output / 'HubScreen.java').read_text())

    def test_zoom_sampling_only_modifies_the_returned_fov_not_saved_game_options(self):
        source = (ROOT / 'src/main/java' / JAVA / 'ClientTools.java').read_text()
        sample = source[source.index('public static double zoomFov'):source.index('public static void zoomKey')]
        self.assertIn('return original*ZOOM.sample(', sample)
        self.assertIn('ZOOM.sample(true,zoomHeld,', sample)
        self.assertIn('if (!zoomAllowed(c)) { clearZoom(); return original; }', sample)
        self.assertNotIn('zoom.isPressed()', sample)
        self.assertIn('if (!OPTIONS.enabled(Feature.ZOOM))', sample)
        for forbidden in ('new ', '->', '.setValue(', 'OPTIONS.save(', 'Thread.sleep('):
            self.assertNotIn(forbidden, sample)
        self.assertIn('action!=GLFW.GLFW_PRESS', source)
        self.assertIn('action==GLFW.GLFW_RELEASE', source)
        self.assertIn('zoomHeld=false;ZOOM.reset()', source)
        self.assertNotIn('zoom.setPressed(', source)
        self.assertIn('c.getOverlay()==null && c.isWindowFocused() && !c.isPaused()', source)
        state = (ROOT / 'src/shared/java' / JAVA / 'modules/ZoomState.java').read_text()
        for forbidden in ('new ', '->', 'Minecraft', 'Thread.sleep('):
            self.assertNotIn(forbidden, state)

    def test_production_checks_use_actual_renderer_methods_not_a_replacement_fov(self):
        for path, method in (('src/smoke/java', 'method_3196'), ('late/src/smoke/java', 'method_3196'),
                             ('next/src/smoke/java', 'calculateFov')):
            name = 'SmokeClient' if path.startswith('late/') else 'IntegrationCheck'
            source = (ROOT / path / JAVA / f'{name}.java').read_text()
            self.assertIn('ZoomCheck.method(', source)
            self.assertIn(f'"{method}"', source)
            self.assertIn('ZoomCheck.readFov(', source)
            self.assertIn('ZoomCheck.EVIDENCE', source)
            self.assertIn('ZoomCheck.editSettings(', source)
            self.assertIn('zoom-settings.png', source)
            self.assertNotIn('ClientTools.zoomFov(', source)

    def test_settings_capture_is_uploaded_from_old_and_new_engines(self):
        workflow = (ROOT / '.github/workflows/build.yml').read_text()
        for path in ('run/zoom-settings.png', 'late/run/*.png', 'next/run/*.png'):
            self.assertIn(path, workflow)


if __name__ == '__main__':
    unittest.main()
