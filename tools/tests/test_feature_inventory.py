import json
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[2]


class FeatureInventoryTest(unittest.TestCase):
    def test_every_supplied_module_is_accounted_for_without_claiming_completion(self):
        inventory = json.loads((ROOT / 'docs/2.0/fastclient-inventory.json').read_text())
        parity = json.loads((ROOT / 'docs/2.0/feature-parity.json').read_text())
        names = [row['name'] for row in inventory['modules']]
        mapped = [row['source'] for row in parity['modules']]
        self.assertEqual(41, inventory['module_count'])
        self.assertEqual(len(names), len(set(names)))
        self.assertEqual(set(names), set(mapped))
        self.assertEqual(len(names), len(mapped))
        self.assertFalse(parity['release_ready'])
        self.assertTrue(any(row['status'] == 'pending' for row in parity['modules']))
        for row in parity['modules']:
            self.assertIn(row['status'], ('implemented', 'partial', 'pending', 'external-service'))
            if row['status'] in ('partial', 'external-service'):
                self.assertTrue(row.get('gap'))

    def test_implemented_module_ids_exist_and_are_bilingual(self):
        parity = json.loads((ROOT / 'docs/2.0/feature-parity.json').read_text())
        source = (ROOT / 'src/shared/java/io/github/velowgaw/velow/modules/Modules.java').read_text()
        labels = [json.loads((ROOT / f'src/main/resources/assets/velowclient/lang/{language}.json').read_text())
                  for language in ('en_us', 'id_id')]
        for row in parity['modules']:
            feature = row.get('replacement', '')
            if not feature or '.' in feature:
                continue
            self.assertIn(feature, source)
            for language in labels:
                self.assertTrue(language['velow.module.' + feature.lower()])
                self.assertTrue(language['velow.module.' + feature.lower() + '.desc'])


if __name__ == '__main__':
    unittest.main()
