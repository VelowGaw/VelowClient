"""The generated engine adapters retain the shared FPS controls and cache path."""
from pathlib import Path
import json
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]


class ReadoutPortsTest(unittest.TestCase):
    def test_native_fps_utilities_translate_minecraft_api_and_keep_monitor_history(self):
        with tempfile.TemporaryDirectory() as output:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-tools26.py'), output], check=True)
            source = (Path(output) / 'io/github/velowgaw/velow/ClientTools.java').read_text()
            self.assertIn('READOUTS.fps(c.getFps(),VelowClient.BUDGET.averageFps(),VelowClient.BUDGET.minimumFps()', source)
            self.assertIn('net.minecraft.client.resources.language.I18n.get("velow.fps.average")', source)
            self.assertNotIn('net.minecraft.client.resource.language.I18n', source)
            self.assertNotIn('c.getCurrentFps()', source)
        with tempfile.TemporaryDirectory() as output:
            subprocess.run([sys.executable, str(ROOT / 'tools/port-ui26.py'), output], check=True)
            base = Path(output) / 'io/github/velowgaw/velow/ui'
            settings = (base / 'ModuleSettingsScreen.java').read_text()
            overlay = (base / 'HudOverlay.java').read_text()
            self.assertIn('if(feature==Feature.FPS){fps();return;}', settings)
            self.assertIn('I18n.get("velow."+key)', settings)
            self.assertIn('fps.ink(palette().text,ClientTools.currentFps())', overlay)

    def test_fps_controls_are_localized_and_name_sample_history(self):
        required = {'hint', 'average', 'minimum', 'background', 'opacity', 'opacity.less', 'opacity.more',
                    'color.mode', 'color.theme', 'color.custom', 'color.dynamic', 'text', 'current'}
        for language in ('en_us', 'id_id'):
            with self.subTest(language=language):
                values = json.loads((ROOT / f'src/main/resources/assets/velowclient/lang/{language}.json').read_text())
                for key in required:
                    self.assertTrue(values['velow.fps.' + key])
                self.assertIn('30', values['velow.fps.average'])
                self.assertIn('30', values['velow.fps.minimum'])


if __name__ == '__main__':
    unittest.main()
