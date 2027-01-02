"""Contracts supplement shared geometry tests and production pixel comparisons on every engine."""
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]
JAVA = 'io/github/velowgaw/velow/'


class CrosshairTest(unittest.TestCase):
    def test_native_ports_painter_half_pixels_and_shared_eligibility(self):
        with tempfile.TemporaryDirectory() as directory:
            for tool in ('port-ui26.py', 'port-tools26.py'):
                subprocess.run([sys.executable, str(ROOT / 'tools' / tool), directory], check=True)
            output = Path(directory) / JAVA
            painter = (output / 'ui/CrosshairPainter.java').read_text()
            self.assertIn('GuiGraphicsExtractor', painter)
            self.assertIn('matrices.scale(scale,scale)', painter)
            self.assertNotIn('DrawContext', painter)
            self.assertNotIn('matrices.scale(scale,scale,1)', painter)
            tools = (output / 'ClientTools.java').read_text()
            self.assertIn('!c.gui.hud.isHidden()', tools)
            self.assertIn('c.options.getCameraType()==net.minecraft.client.CameraType.FIRST_PERSON', tools)
            self.assertNotIn('net.minecraft.client.option.Perspective', tools)

    def test_late_ports_the_actual_settings_painter_and_eligibility_policy(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-12111.py'), directory], check=True)
            output = Path(directory) / JAVA
            painter = (output / 'ui/CrosshairPainter.java').read_text()
            self.assertIn('matrices.pushMatrix()', painter)
            self.assertIn('matrices.scale(scale,scale)', painter)
            self.assertIn('ClientTools.customCrosshair()', (output / 'mixin/CrosshairMixin.java').read_text())

    def test_painting_has_no_geometry_construction_or_per_frame_callbacks(self):
        painter = (ROOT / 'src/main/java' / JAVA / 'ui/CrosshairPainter.java').read_text()
        for forbidden in ('new ', '->', 'Math.sqrt', 'Math.sin', 'String.format', 'Text.literal'):
            self.assertNotIn(forbidden, painter)
        self.assertIn('options.geometry()', painter)
        hud = (ROOT / 'src/main/java' / JAVA / 'ui/HudOverlay.java').read_text()
        self.assertIn('if(!ClientTools.OPTIONS.hud().isEmpty() || !ClientTools.warning.isEmpty())', hud)
        self.assertIn('if(ClientTools.customCrosshair())CrosshairPainter.draw(', hud)

    def test_vanilla_and_custom_crosshair_share_the_same_gate(self):
        for folder in ('src/main/java', 'next/src/main/java'):
            mixin = (ROOT / folder / JAVA / 'mixin/CrosshairMixin.java').read_text()
            self.assertIn('if(ClientTools.customCrosshair())ci.cancel();', mixin)
        source = (ROOT / 'src/main/java' / JAVA / 'ClientTools.java').read_text()
        policy = source[source.index('public static boolean customCrosshair()'):source.index('public static double zoomFov')]
        for condition in ('OPTIONS.enabled(Feature.CROSSHAIR)', 'c.world!=null', 'c.player!=null', 'c.currentScreen==null',
                          'c.getOverlay()==null', '!c.options.hudHidden', '!c.player.isSpectator()', 'Perspective.FIRST_PERSON'):
            self.assertIn(condition, policy)

    def test_native_settings_hex_input_keeps_native_logical_key_translation(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-ui26.py'), directory], check=True)
            screen = (Path(directory) / JAVA / 'ui/ModuleSettingsScreen.java').read_text()
            for required in ('Character.digit(codepoint,16)', 'hex.length()==6', 'Integer.parseInt(hex,16)', 'this::onClose',
                             'CrosshairPainter.draw(', 'parent.isPauseScreen()'):
                self.assertIn(required, screen)
            for old in ('DrawContext', 'getFramebufferWidth', 'matrices.scale((float)view.scaleX(),(float)view.scaleY(),1)'):
                self.assertNotIn(old, screen)

    def test_production_driver_verifies_pixels_and_keeps_all_captures(self):
        source = (ROOT / 'src/smoke/shared' / JAVA / 'CrosshairCheck.java').read_text()
        for behavior in ('ImageIO.read(', 'inside!=ink', 'Vanilla crosshair not restored', 'CrosshairSettings.Style',
                         'ClientTools.customCrosshair()', 'CrosshairCheck(Driver driver)', 'settings(Style.SQUARE,7,1.5,3,0x18d25a)'):
            self.assertIn(behavior, source)
        for folder, name in (('src/smoke/java', 'IntegrationCheck'), ('late/src/smoke/java', 'SmokeClient'), ('next/src/smoke/java', 'IntegrationCheck')):
            driver = (ROOT / folder / JAVA / f'{name}.java').read_text()
            self.assertIn('CrosshairCheck.EVIDENCE', driver)
            self.assertIn('CrosshairCheck.editSettings(', driver)
            self.assertIn('new CrosshairCheck.Driver()', driver)
            self.assertIn('crosshair-settings.png', driver)
        workflow = (ROOT / '.github/workflows/build.yml').read_text()
        for capture in ('run/crosshair-*.png', 'late/run/*.png', 'next/run/*.png'):
            self.assertIn(capture, workflow)


if __name__ == '__main__':
    unittest.main()
