"""The native workspace must stay generated from the exact shared UI source."""
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]


class NativeUiTest(unittest.TestCase):
    def test_generation_ports_all_three_fonts_and_input_without_yarn_types(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-ui26.py'), directory], check=True)
            output = Path(directory) / 'io/github/velowgaw/velow/ui'
            panel = (output / 'Panel.java').read_text()
            screen = (output / 'VelowScreen.java').read_text()
            workspace = (output / 'Workspace.java').read_text()
            hub = (output / 'HubScreen.java').read_text()
            for page in (screen,hub):
                self.assertIn('extends Workspace',page)
                self.assertIn('setupWorkspace();',page)
                self.assertIn('frame(g,',page)
            self.assertIn('void dismiss(){onClose();}',workspace)
            for identifier in ('FONT', 'HEADING', 'MONO'):
                self.assertIn(f'new net.minecraft.network.chat.FontDescription.Resource({identifier})', panel)
            for source in (panel, screen, workspace, hub):
                for legacy in ('net.minecraft.text', 'DrawContext', 'MinecraftClient', 'static Text ', 'Text text'):
                    self.assertNotIn(legacy, source)
            self.assertIn('MouseButtonEvent event,boolean doubleClick', screen)
            self.assertIn('protected boolean type(int codepoint)', screen)
            self.assertIn('SettingsSearch.matches', screen)
            self.assertIn('public void onClose()', screen)
            self.assertIn('extractContents(GuiGraphicsExtractor', panel)
            self.assertIn('isHovered = isMouseOver(mx,my)', panel)
            self.assertIn('void renderMenu(GuiGraphicsExtractor', panel)
            self.assertIn('row.renderMenu(g,rowMouseX,my - lift - slide)', screen)
            self.assertIn('MenuViewport.of(client.getWindow().getWidth(),client.getWindow().getHeight()', workspace)
            self.assertIn('matrices.scale((float)viewport.scaleX(),(float)viewport.scaleY())', screen)
            self.assertIn('matrices.translate(0,offset)', screen)
            self.assertIn('x = viewport.localX(x)', screen)
            self.assertIn('viewport.screenLeft(layout.body())', screen)
            self.assertNotIn('getFramebufferWidth', screen)
            self.assertNotIn('getFramebufferHeight', screen)


if __name__ == '__main__':
    unittest.main()
