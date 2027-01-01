"""Gate release candidates on evidence from every production game and unit-test job."""
import hashlib
import json
import math
import os
from pathlib import Path
import re
import xml.etree.ElementTree as ET

from universal import RELEASE_TARGETS, java_level
from menu_evidence import compare
from frame_evidence import monitor_sample
from particle_evidence import measurement as particle_measurement
from cosmetic_animation_cost import measurement as cosmetic_cost_measurement
from cosmetic_volume_evidence import measurement as cosmetic_volume_measurement, PICTURES as COSMETIC_VOLUME_PICTURES
from cosmetic_evidence import (EVIDENCE as COSMETIC_EVIDENCE, PICTURES as COSMETIC_PICTURES,
                               ANIMATION_PICTURES as COSMETIC_ANIMATION_PICTURES, measurement as cosmetic_measurement)

READABILITY_PICTURES = {
    'modules': (1920, 1080), 'boost-optimizer': (1920, 1080),
    'modules-720': (1280, 720), 'boost-optimizer-720': (1280, 720),
}

WARDROBE_EVIDENCE = "All 32 local cosmetics previewed without saving at GUI scales 1/3 in 720p/1080p; independent equip/remove and failed-save rollback passed"
WARDROBE_PICTURES = {
    "cosmetics-capes-720-gui1": (
        1280,
        720
    ),
    "cosmetics-heads-720-gui1": (
        1280,
        720
    ),
    "cosmetics-backs-720-gui1": (
        1280,
        720
    ),
    "cosmetics-wings-720-gui1": (
        1280,
        720
    ),
    "cosmetics-capes-720-gui3": (
        1280,
        720
    ),
    "cosmetics-heads-720-gui3": (
        1280,
        720
    ),
    "cosmetics-backs-720-gui3": (
        1280,
        720
    ),
    "cosmetics-wings-720-gui3": (
        1280,
        720
    ),
    "cosmetics-capes-1080-gui1": (
        1920,
        1080
    ),
    "cosmetics-heads-1080-gui1": (
        1920,
        1080
    ),
    "cosmetics-backs-1080-gui1": (
        1920,
        1080
    ),
    "cosmetics-wings-1080-gui1": (
        1920,
        1080
    ),
    "cosmetics-capes-1080-gui3": (
        1920,
        1080
    ),
    "cosmetics-heads-1080-gui3": (
        1920,
        1080
    ),
    "cosmetics-backs-1080-gui3": (
        1920,
        1080
    ),
    "cosmetics-wings-1080-gui3": (
        1920,
        1080
    ),
    "cosmetics-equipped-1080-gui3": (
        1920,
        1080
    ),
    "cosmetics-save-failed": (
        1920,
        1080
    )
}
READABILITY_PICTURES.update(WARDROBE_PICTURES)

CROSSHAIR_PICTURES = tuple('crosshair-' + name for name in (
    'settings', 'background', 'vanilla', 'cross', 'dot', 'circle', 'square', 'color', 'restored', 'third', 'hidden', 'menu'))


def collect(root=Path('.')):
    props = dict(line.split('=', 1) for line in (root / 'gradle.properties').read_text().splitlines() if '=' in line)
    name = f'VelowClient-{props["mod_version"]}.jar'
    dist = root / 'dist'
    checksum = (dist / 'jar.sha256').read_text()
    digest = hashlib.sha256((dist / name).read_bytes()).hexdigest()
    if checksum.strip() != f'{digest}  {name}':
        raise ValueError('Candidate checksum does not match the tested JAR')
    report = {'version': props['mod_version'], 'sha256': digest, 'file': name,
              'commit': os.environ['GITHUB_SHA'],
              'run': f'{os.environ["GITHUB_SERVER_URL"]}/{os.environ["GITHUB_REPOSITORY"]}/actions/runs/{os.environ["GITHUB_RUN_ID"]}',
              'engines': []}
    themes = ('slate', 'ocean', 'sage', 'iris', 'clay', 'mist', 'rose', 'graphite')
    for mc in RELEASE_TARGETS:
        native = mc == '26.3'
        late = mc == '1.21.11'
        pictures = (('optimizer', 'players', 'players-compact', 'search', 'reset') if native or late else
                     ('velow-ui', 'players', 'players-compact', 'badges', 'both-left', 'tab-left', 'nametag-left', 'search', 'reset'))
        pictures += ('home', 'modules', 'hud-editor', 'hud', 'zoom-settings')
        pictures += ('hud-layout', 'coordinates-settings', 'keys-settings', 'cosmetics', 'mods')
        pictures += ('hud-50', 'hud-75', 'hud-100')
        pictures += ('fps-boost', 'adaptive-fps', 'boost-optimizer', 'monitor-ready', 'modules-720', 'boost-optimizer-720')
        pictures += CROSSHAIR_PICTURES + tuple(WARDROBE_PICTURES)
        game = root / 'evidence' / f'game-{mc}'
        if (game / 'jar.sha256').read_text() != checksum:
            raise ValueError(f'{mc}: game job tested a different JAR')
        java = java_level(mc)
        world = (game / 'world-check.txt').read_text().splitlines()
        if world[:2] != [f'Java {java}', f'Engine {mc}']:
            raise ValueError(f'{mc}: wrong engine or Java runtime')
        if 'UI search, reset and tap access passed' not in world:
            raise ValueError(f'{mc}: missing UI interaction checks')
        if '2.0 home, module defaults, profile isolation, HUD editor and gameplay HUD passed' not in world:
            raise ValueError(f'{mc}: missing 2.0 module interaction checks')
        if 'All opt-in HUD samplers and client daylight passed' not in world:
            raise ValueError(f'{mc}: missing HUD sampler/daylight checks')
        if 'HUD settings, independent resize, Overworld conversion and graphical keys passed' not in world:
            raise ValueError(f'{mc}: missing HUD settings and pixel checks')
        if 'Module, HUD, Preset, adaptive 240 FPS Boost, PvP exclusions and local cape restoration passed' not in world:
            raise ValueError(f'{mc}: missing Boost, sidebar or local cape checks')
        if WARDROBE_EVIDENCE not in world:
            raise ValueError(f'{mc}: missing complete wardrobe interaction checks')
        if 'Configurable zoom UI, raw keyboard, render FOV and smooth release passed' not in world:
            raise ValueError(f'{mc}: missing zoom UI/input/renderer checks')
        if 'Configurable crosshair UI, four rendered shapes, RGB and Vanilla restoration passed' not in world:
            raise ValueError(f'{mc}: missing crosshair UI/pixel/restoration checks')
        if 'Ambient particle density and close/combat safeguards passed' not in world:
            raise ValueError(f'{mc}: missing ambient particle safeguards')
        if COSMETIC_EVIDENCE not in world:
            raise ValueError(f'{mc}: missing actual player cosmetic render checks')
        cosmetics = cosmetic_measurement(game, mc, digest)
        cosmetic_cost = cosmetic_cost_measurement(game, mc, digest)
        cosmetic_volume = cosmetic_volume_measurement(game, mc, digest)
        particles = particle_measurement(game, mc, props['mod_version'], digest)
        peers = (
                ('pair/host.txt', 'host saw VelowGuest in TAB and nametag without relay'),
                ('pair/guest/guest.txt', 'guest saw Player123 in TAB and nametag without relay'))
        for file, expected in peers:
            verification = (game / file).read_text().splitlines()
            if expected not in verification:
                raise ValueError(f'{mc}: missing independent peer check: {file}')
            measured = re.fullmatch(r'Rendered two TAB badges and one remote nametag: (\d+) / (\d+) pixels', verification[-1])
            if not measured or int(measured[1]) < 80 or int(measured[2]) < 35:
                raise ValueError(f'{mc}: missing independent peer pixels: {file}')
            pictures += (file[:-4],)
        for picture in (*pictures, *(f'theme-{theme}' for theme in themes)):
            image = (game / f'{picture}.png').read_bytes()
            if not image.startswith(b'\x89PNG\r\n\x1a\n'):
                raise ValueError(f'{mc}: missing or invalid screenshot: {picture}')
            if picture in READABILITY_PICTURES:
                dimensions = tuple(int.from_bytes(image[offset:offset + 4], 'big') for offset in (16, 20))
                if len(image) < 24 or image[12:16] != b'IHDR' or dimensions != READABILITY_PICTURES[picture]:
                    raise ValueError(f'{mc}: wrong screenshot dimensions for {picture}: {dimensions}')
        suites = sorted((root / 'evidence' / f'tests-{mc}').rglob('TEST-*.xml'))
        count = 0
        if not suites:
            raise ValueError(f'{mc}: no JUnit results')
        for file in suites:
            suite = ET.parse(file).getroot()
            count += int(suite.attrib['tests'])
            if any(int(suite.attrib.get(key, 0)) for key in ('failures', 'errors', 'skipped')):
                raise ValueError(f'{mc}: failed, errored or skipped tests in {file.name}')
        if count == 0:
            raise ValueError(f'{mc}: no unit tests ran')
        # The published 1.6 baseline has no 1.21.11 engine. Never invent a comparison.
        menu = None if late else compare(game, mc, props['mod_version'], digest)
        if late and '1.21.11 world, item coalescing, particles and relay badge opt-out passed' not in world:
            raise ValueError(f'{mc}: missing 1.21.11 world checks')
        if native and 'Native world, item coalescing and particles passed' not in world:
            raise ValueError(f'{mc}: missing native world checks')
        if native and 'Native debris UI, queue counts, close range and tick reset passed' not in world:
            raise ValueError(f'{mc}: missing native debris checks')
        legacy = not (late or native)
        if not (game / 'scene.txt').is_file():
            raise ValueError(f'{mc}: missing production scene')
        scene_text = (game / 'scene.txt').read_text()
        scenes = {}
        raw, allocations = {}, {}
        for line in scene_text.splitlines():
            if line.startswith('raw_bytes '):
                _, key, values = line.split(' ', 2)
                samples = json.loads(values)
                if key in allocations or not isinstance(samples, list) or len(samples) != 120 or not any(samples) \
                        or any(type(v) is not int or v < 0 for v in samples):
                    raise ValueError(f'{mc}: invalid scene allocation data: {key}')
                allocations[key] = samples
                continue
            if line.startswith('raw_ns '):
                _, key, values = line.split(' ', 2)
                samples = json.loads(values)
                if key in raw or not isinstance(samples, list) or len(samples) != 120 or any(type(v) is not int or v <= 0 for v in samples):
                    raise ValueError(f'{mc}: invalid scene intervals: {key}')
                raw[key] = samples
                continue
            match = re.fullmatch(r'(DROPS|CROWD|GEAR|MARKS|CHUNKS|STACKS|STACKS_REPEAT|BOOST)=([01]); frames=(\d+); events=(\d+); p50=([\d.]+) ms; p95=([\d.]+) ms', line)
            if match:
                option, enabled, frames, events, p50, p95 = match.groups()
                key = f'{option}={enabled}'
                if key in scenes or int(frames) != 120 or not 0 < float(p50) <= float(p95):
                    raise ValueError(f'{mc}: invalid paired measurement: {line}')
                scenes[key] = {'frames': int(frames), 'events': int(events), 'p50_ms': float(p50), 'p95_ms': float(p95)}
        options = (('DROPS', 'CROWD', 'GEAR', 'MARKS', 'CHUNKS') if legacy else ()) + ('STACKS', 'STACKS_REPEAT', 'BOOST')
        expected = {f'{option}={enabled}' for option in options for enabled in (0, 1)}
        measured = ('STACKS_REPEAT', 'BOOST') if legacy else ('STACKS', 'STACKS_REPEAT', 'BOOST')
        if set(allocations) != {f'{name}={n}' for name in measured for n in (0, 1)}:
            raise ValueError(f'{mc}: incomplete allocation evidence')
        terrain = bool(re.search(r'^32 FIFO probes drained in [1-9]\d* frames$', scene_text, re.M)
                       and 'Terrain ready at eight successive chunk crossings' in scene_text.splitlines())
        if set(scenes) != expected or set(raw) != expected or (legacy and not terrain):
            raise ValueError(f'{mc}: incomplete frame-time or terrain checks')
        for key, row in scenes.items():
            ordered = sorted(raw[key])
            if not math.isclose(row['p50_ms'], (ordered[59] + ordered[60]) / 2e6, abs_tol=.000501, rel_tol=0) \
                    or not math.isclose(row['p95_ms'], ordered[113] / 1e6, abs_tol=.000501, rel_tol=0):
                raise ValueError(f'{mc}: timing mismatch for {key}')
            if (row['events'] > 0) != key.endswith('=1') \
                    or key in ('STACKS=1', 'STACKS_REPEAT=1') and row['events'] != 3 * 256 * 120 \
                    or key == 'BOOST=1' and row['events'] != 255 * 120:
                raise ValueError(f'{mc}: invalid render event count for {key}')
            row.update(p99_ms=ordered[118] / 1e6, raw_ns=raw[key])
            if key in allocations:
                row.update(allocated_p95_bytes=sorted(allocations[key])[113], raw_bytes=allocations[key])
        engine = {'minecraft': mc, 'java': java, 'unit_tests': count, 'screenshots': len(pictures) + len(themes) + len(COSMETIC_PICTURES) + len(COSMETIC_ANIMATION_PICTURES) + len(COSMETIC_VOLUME_PICTURES),
                  'peer_clients': len(peers), 'terrain_verified': legacy and terrain,
                  'scenes': scenes, 'menu_benchmark': menu, 'particle_benchmark': particles,
                  'monitor_export': monitor_sample(game, mc, java), 'cosmetic_render': cosmetics,
                  'cosmetic_animation_policy_cost': cosmetic_cost, 'cosmetic_volume': cosmetic_volume}
        if not legacy:
            engine['coverage'] = 'Two independent clients; STACKS, STACKS_REPEAT and BOOST via HUD callbacks; terrain pacing pending'
        report['engines'].append(engine)
    return report


if __name__ == '__main__':
    report = collect()
    output = Path('dist/release-evidence.json')
    output.write_text(json.dumps(report, indent=2) + '\n')
    summary = ['## Verified release candidate', '', f'`{report["file"]}` · commit `{report["commit"]}`', '',
               '| Minecraft | Java | JUnit passed | Screenshots | Independent clients |',
               '| --- | ---: | ---: | ---: | ---: |']
    for engine in report['engines']:
        summary.append('| {minecraft} | {java} | {unit_tests} | {screenshots} | {peer_clients} |'.format(**engine))
    summary.extend(['', '### Menu comparison: published 1.6 → candidate', '',
                    '| Minecraft | CPU p95 (ms) | Frame interval p95 (ms) |',
                    '| --- | ---: | ---: |'])
    for engine in report['engines']:
        menu = engine['menu_benchmark']
        if menu is None:
            summary.append(f'| {engine["minecraft"]} | N/A: no published baseline | Not measured |')
            continue
        old, new = menu['baseline']['menu'], menu['current']['menu']
        summary.append(f'| {engine["minecraft"]} | {old["cpu_ms"]["p95"]:.3f} → {new["cpu_ms"]["p95"]:.3f}'
                       f' | {old["frame_ms"]["p95"]:.3f} → {new["frame_ms"]["p95"]:.3f} |')
    summary.extend(['', '### Ambient factory calls: option off → on (not FPS)', '',
                    '64 colocated smoke requests per burst at six blocks; nearby smoke and combat particles are checked separately.', '',
                    '| Minecraft | Elapsed p95 / burst (ms) | Allocated p95 / burst (bytes) |',
                    '| --- | ---: | ---: |'])
    for engine in report['engines']:
        particles = engine['particle_benchmark']['summary']
        old, new = particles['off'], particles['on']
        allocations = 'Unsupported' if old['allocated_bytes'] is None else f'{old["allocated_bytes"]["p95"]:.0f} → {new["allocated_bytes"]["p95"]:.0f}'
        summary.append(f'| {engine["minecraft"]} | {old["elapsed_ms"]["p95"]:.3f} → {new["elapsed_ms"]["p95"]:.3f} | {allocations} |')
    summary.extend(['', '### Resting stacks: original → lighter (same JAR, 256 full stacks)', '',
                    '| Minecraft | Copies saved / frame | p50 (ms) | p95 (ms) | p99 (ms) |',
                    '| --- | ---: | ---: | ---: | ---: |'])
    for engine in report['engines']:
        if engine['scenes']:
            off, on = (engine['scenes'][f'STACKS={n}'] for n in (0, 1))
            values = ' | '.join(f'{off[k]:.3f} → {on[k]:.3f}' for k in ('p50_ms', 'p95_ms', 'p99_ms'))
            summary.append(f'| {engine["minecraft"]} | {on["events"] // on["frames"]} | {values} |')
    for scene, label in [('STACKS_REPEAT', 'Repeat of the lighter stacks comparison'), ('BOOST', 'Vanilla → FPS Boost, 256 colocated full stacks')]:
        summary.extend(['', '### ' + label, '', '| Minecraft | p50 ms | p95 ms | p99 ms | Render-thread allocation p95 (bytes) |',
                        '| --- | ---: | ---: | ---: | ---: |'])
        for engine in report['engines']:
            off, on = (engine['scenes'][f'{scene}={n}'] for n in (0, 1))
            values = ' | '.join(f'{off[k]:.3f} → {on[k]:.3f}' for k in ('p50_ms', 'p95_ms', 'p99_ms'))
            summary.append(f'| {engine["minecraft"]} | {values} | {off["allocated_p95_bytes"]} → {on["allocated_p95_bytes"]} |')
    summary.extend(['', f'SHA-256: `{report["sha256"]}`', '',
                    '1.21.11 and 26.3 measure between HUD callbacks; terrain tests pending. Compare each engine only with itself.',
                    'Frame times use Linux software rendering; physical GPUs and Android remain unverified.'])
    text = '\n'.join(summary) + '\n'
    print(text)
    with Path(os.environ['GITHUB_STEP_SUMMARY']).open('a') as file:
        file.write(text)

