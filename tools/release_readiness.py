"""Fail closed on parity/hardware gaps. CI smoke alone never authorizes a public release."""
import json
import math
from pathlib import Path

from universal import RELEASE_TARGETS


def require_release_ready(root=Path('.')):
    parity = json.loads((root / 'docs/2.0/feature-parity.json').read_text())
    inventory = json.loads((root / 'docs/2.0/fastclient-inventory.json').read_text())
    sources = [row['source'] for row in parity['modules']]
    expected = [row['name'] for row in inventory['modules']]
    if not expected or len(sources) != len(set(sources)) or set(sources) != set(expected):
        raise ValueError('Release blocked: parity inventory is incomplete or duplicated')
    pending = [row['source'] for row in parity['modules'] if row['status'] != 'implemented']
    if pending or parity.get('release_ready') is not True:
        raise ValueError('Release blocked: incomplete FastClient parity: ' + ', '.join(pending))
    candidate = json.loads((root / 'dist/release-evidence.json').read_text())
    if not candidate.get('sha256') or [row['minecraft'] for row in candidate['engines']] != list(RELEASE_TARGETS):
        raise ValueError('Release blocked: incomplete production matrix')
    for engine in candidate['engines']:
        required = {f'{scene}={enabled}' for scene in ('STACKS', 'CHUNKS') for enabled in (0, 1)}
        if engine.get('peer_clients') != 2 or engine.get('terrain_verified') is not True \
                or not required.issubset(engine.get('scenes', {})):
            raise ValueError('Release blocked: missing independent peers, terrain or performance scenes: ' + engine['minecraft'])
    hardware = json.loads((root / 'evidence/hardware.json').read_text())
    for platform in ('android', 'desktop'):
        rows = [row for row in hardware if row.get('platform') == platform]
        if {row.get('minecraft') for row in rows} != set(RELEASE_TARGETS):
            raise ValueError(f'Release blocked: {platform} physical-device matrix incomplete')
        for row in rows:
            if row.get('sha256') != candidate['sha256'] or row.get('physical_device') is not True:
                raise ValueError('Release blocked: hardware results must use the exact candidate on physical devices')
            if any(not row.get(key) for key in ('device', 'os', 'runtime', 'renderer', 'settings', 'raw_intervals_file')):
                raise ValueError('Release blocked: missing hardware metadata/raw intervals')
            raw = (root / 'evidence' / row['raw_intervals_file']).resolve()
            if not raw.is_relative_to((root / 'evidence').resolve()) or not raw.is_file():
                raise ValueError('Release blocked: missing raw hardware frame intervals')
            if row.get('manual_checks_passed') is not True:
                raise ValueError('Release blocked: manual gameplay/UI/badge checks incomplete')
            for metric in ('off_p95_ms', 'on_p95_ms', 'off_median_fps', 'on_median_fps'):
                n = row.get(metric)
                if type(n) not in (int, float) or not math.isfinite(n) or n <= 0:
                    raise ValueError('Release blocked: invalid hardware measurements')
            if row['on_p95_ms'] > row['off_p95_ms'] or row['on_median_fps'] < row['off_median_fps']:
                raise ValueError('Release blocked: hardware regression needs investigation')
    return candidate


if __name__ == '__main__':
    require_release_ready()
    print('Parity, production matrix and physical-device evidence accepted; review the raw measurements before publishing.')
