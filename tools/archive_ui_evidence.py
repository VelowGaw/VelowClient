"""Archive unchanged production UI captures after the exact-JAR Actions gate."""
import base64
import hashlib
import json
import os
from pathlib import Path
import re
import struct
from urllib.error import HTTPError
from urllib.request import Request, urlopen
import zlib

REPOSITORY = 'VelowGaw/VelowClient'
BRANCH = 'feat/velowclient-2.0'
VERSIONS = ('1.20.1', '1.21.1', '1.21.4', '1.21.11', '26.3')
ARCHIVE = 'docs/2.0/jakarta'
PICTURES = {'boost-optimizer': (1920, 1080), 'modules': (1920, 1080),
            'boost-optimizer-720': (1280, 720), 'modules-720': (1280, 720)}
REPRESENTATIVE = '1.21.4'
# Original framebuffer sizes are pinned to the production smoke fixtures.
EXTRA_PICTURES = {
    'home': (1920, 1080),
    'cosmetics': (1920, 1080),
    'mods': (1920, 1080),
    'fps-boost': (1920, 1080),
    'adaptive-fps': (1920, 1080),
    'velow-ui': (1920, 1080),
    'hud-editor': (1920, 1080),
    'hud-100': (1920, 1080),
    'hud-75': (1920, 1080),
    'hud-50': (1920, 1080),
    'coordinates-settings': (1920, 1080),
    'keys-settings': (1920, 1080),
    'zoom-settings': (1920, 1080),
    'crosshair-settings': (1920, 1080),
    'search': (1920, 1080),
    'reset': (1920, 1080),
    'ui-gui-1': (1920, 1080),
    'ui-gui-3': (1920, 1080),
    'players': (1920, 1080),
    'theme-slate': (1920, 1080),
    'theme-mist': (1920, 1080),
    'theme-ocean': (1920, 1080),
    'theme-iris': (1920, 1080),
    'theme-rose': (1920, 1080),
    'theme-sage': (1920, 1080),
    'theme-clay': (1920, 1080),
    'theme-graphite': (1920, 1080),
    'hud-layout': (720, 480),
    'hud': (720, 480),
    'monitor-ready': (720, 480),
    'players-compact': (720, 480),
    'badges': (720, 480),
    'both-left': (720, 480),
    'nametag-left': (720, 480),
    'tab-left': (720, 480),
    'crosshair-background': (720, 480),
    'crosshair-vanilla': (720, 480),
    'crosshair-cross': (720, 480),
    'crosshair-dot': (720, 480),
    'crosshair-circle': (720, 480),
    'crosshair-square': (720, 480),
    'crosshair-color': (720, 480),
    'crosshair-restored': (720, 480),
    'crosshair-third': (720, 480),
    'crosshair-hidden': (720, 480),
    'crosshair-menu': (720, 480),
    'pair/host': (1280, 720),
    'pair/guest/guest': (1280, 720),
}
# Menu previews are separate evidence from actual third-person player rendering.
WARDROBE_CATEGORIES = (('capes', 'Jubah / Capes'), ('heads', 'Kepala / Heads'),
                      ('backs', 'Punggung / Backs'), ('wings', 'Sayap / Wings'))
WARDROBE_VIEWS = ((1080, 1), (720, 1), (720, 3), (1080, 3))
WARDROBE_PICTURES = {
    f'cosmetics-{category}-{resolution}-gui{scale}':
        (1920, 1080) if resolution == 1080 else (1280, 720)
    for category, _ in WARDROBE_CATEGORIES for resolution, scale in WARDROBE_VIEWS
} | {'cosmetics-equipped-1080-gui3': (1920, 1080),
     'cosmetics-save-failed': (1920, 1080)}
EXTRA_PICTURES |= WARDROBE_PICTURES
START = '<!-- VELOW_PRODUCTION_UI:START -->'
END = '<!-- VELOW_PRODUCTION_UI:END -->'


def context(event, env):
    """Reject unrelated events before creating a client or touching GitHub."""
    if env.get('GITHUB_ACTIONS') != 'true':
        raise ValueError('UI evidence archival runs only in GitHub Actions')
    pr = event.get('pull_request', {})
    head, base = pr.get('head', {}), pr.get('base', {})
    if (env.get('GITHUB_EVENT_NAME') != 'pull_request'
            or env.get('GITHUB_REPOSITORY') != REPOSITORY
            or env.get('GITHUB_SERVER_URL') != 'https://github.com'
            or head.get('repo', {}).get('full_name') != REPOSITORY
            or base.get('repo', {}).get('full_name') != REPOSITORY
            or head.get('ref') != BRANCH):
        return None
    source, merge = head.get('sha', ''), env.get('GITHUB_SHA', '')
    if not all(re.fullmatch(r'[0-9a-f]{40}', value) for value in (source, merge)):
        raise ValueError('Missing exact source/merge SHA')
    run = env.get('GITHUB_RUN_ID', '')
    if not run.isdecimal() or not str(env.get('VELOW_CANDIDATE_ARTIFACT_ID', '')).isdecimal():
        raise ValueError('Missing Actions run or candidate artifact ID')
    return {'source_head': source, 'tested_merge': merge, 'run_id': int(run),
            'run': f'https://github.com/{REPOSITORY}/actions/runs/{run}',
            'candidate_artifact_id': int(env['VELOW_CANDIDATE_ARTIFACT_ID'])}


def png_size(data):
    """Read dimensions without decoding, editing or recompressing the image."""
    if (len(data) < 33 or data[:8] != b'\x89PNG\r\n\x1a\n'
            or data[8:16] != b'\x00\x00\x00\rIHDR'
            or zlib.crc32(data[12:29]) != struct.unpack('>I', data[29:33])[0]):
        raise ValueError('Invalid production PNG header')
    return struct.unpack('>II', data[16:24])


def wardrobe_gallery():
    """Link the unchanged full PNGs while displaying small menu-preview thumbnails."""
    lines = [f'### Lemari kosmetik lokal / Local wardrobe — Minecraft {REPRESENTATIVE}', '',
             'Gambar berikut adalah pratinjau **menu** untuk koleksi lokal, bukan bukti render '
             'kosmetik pada model pemain atau visibilitas ke pemain lain. '
             'Wardrobe menu previews do not establish actual player-model rendering or peer visibility. '
             'Klik thumbnail untuk PNG framebuffer asli; ukuran asli dicatat pada tabel arsip di atas.', '',
             '| Kategori / Category | 1080p · GUI 1 | 720p · GUI 1 | 720p · GUI 3 | 1080p · GUI 3 |',
             '| --- | --- | --- | --- | --- |']
    for category, label in WARDROBE_CATEGORIES:
        cells = []
        for resolution, scale in WARDROBE_VIEWS:
            target = f'{REPRESENTATIVE}-cosmetics-{category}-{resolution}-gui{scale}.png'
            title = f'Pratinjau menu / Menu preview: {label}, {resolution}p, GUI {scale}'
            cells.append(f'<a href="{target}"><img src="{target}" alt="{title}" width="240"></a>')
        lines.append('| ' + label + ' | ' + ' | '.join(cells) + ' |')
    lines += ['', '| Status dipakai / Equipped state | Gagal simpan / Save failed |', '| --- | --- |']
    states = []
    for name, label in (('cosmetics-equipped-1080-gui3', 'Status dipakai / Equipped state'),
                        ('cosmetics-save-failed', 'Gagal simpan / Save failed')):
        target = f'{REPRESENTATIVE}-{name}.png'
        states.append(f'<a href="{target}"><img src="{target}" alt="{label}: menu" width="480"></a>')
    lines += ['| ' + ' | '.join(states) + ' |', '']
    return lines


def gallery(readme, verified):
    """Replace only a marked generated section; preserve the historical baseline."""
    if readme.count(START) != readme.count(END) or readme.count(START) > 1:
        raise ValueError('Ambiguous generated gallery markers')
    lines = [START, '## PNG produksi asli — arsip otomatis', '',
             f'Gate kode produksi lulus untuk source `{verified["source_head"]}`; '
             f'merge yang diuji `{verified["tested_merge"]}`.', '',
             f'[Run {verified["run_id"]}]({verified["run"]}) · '
             '[Bukti mentah](release-evidence.json) · [Verifikasi arsip](verification.json)', '',
             f'SHA-256 JAR: `{verified["jar_sha256"]}`.', '',
             'PNG berikut disalin byte demi byte dari artifact game-* pada run tersebut; '
             'resolusi framebuffer asli setiap PNG dicatat dalam verifikasi arsip. '
             'Tidak dipotong, dibesarkan atau dikompresi ulang. '
             '**Belum dinilai secara visual:** lolos gate dan dimensi tidak membuktikan ketajaman font. '
             'Commit dokumentasi arsip ini bukan commit kode yang diuji.', '',
             '| Minecraft | Optimizer 1080p | Modul 1080p | Optimizer 720p | Modul 720p |',
             '| --- | --- | --- | --- | --- |']
    for mc in VERSIONS:
        lines.append(f'| {mc} | [PNG asli]({mc}-boost-optimizer.png) | [PNG asli]({mc}-modules.png) '
                     f'| [PNG asli]({mc}-boost-optimizer-720.png) | [PNG asli]({mc}-modules-720.png) |')
    lines += ['', f'### Seluruh tampilan tambahan — Minecraft {REPRESENTATIVE}', '',
              'Tangkapan berikut memakai JAR produksi yang sama. HUD dan pilihan modul '
              'sengaja diatur driver untuk pengujian; gambar bukan layout default yang disarankan.', '',
              '| Tampilan | Resolusi asli | PNG |', '| --- | --- | --- |']
    for name, (width, height) in EXTRA_PICTURES.items():
        target = name.replace('/', '-')
        lines.append(f'| {name} | {width}×{height} | [PNG asli]({REPRESENTATIVE}-{target}.png) |')
    lines += [''] + wardrobe_gallery()
    lines += ['![Home produksi asli 1.21.4](1.21.4-home.png)', '',
              '![Cosmetics produksi asli 1.21.4](1.21.4-cosmetics.png)', '',
              '![Editor HUD produksi asli 1.21.4](1.21.4-hud-editor.png)', '',
              '![HUD produksi asli 1.21.4](1.21.4-hud-layout.png)', '',
              '![Optimizer produksi asli 1.21.4](1.21.4-boost-optimizer.png)', '',
              '![Modul produksi asli 1.21.4](1.21.4-modules.png)', '',
              'Arsip otomatis ini tidak menyatakan 2.0 stabil atau membuktikan FPS perangkat fisik. '
              'Pengujian terrain engine baru dan blocker rilis tetap berlaku.', END]
    section = '\n'.join(lines)
    if START not in readme:
        return readme.rstrip() + '\n\n' + section + '\n'
    before, after = readme.split(START, 1)
    if END not in after:
        raise ValueError('Generated gallery end precedes start')
    return before + section + after.split(END, 1)[1]


def checkpoint(text, verified):
    start, end = '<!-- VELOW_PRODUCTION_CHECKPOINT:START -->', '<!-- VELOW_PRODUCTION_CHECKPOINT:END -->'
    if text.count(start) != text.count(end) or text.count(start) > 1:
        raise ValueError('Ambiguous checkpoint markers')
    section = (f'{start}\n**Checkpoint produksi terbaru:** source {verified["source_head"]}; '
               f'merge diuji {verified["tested_merge"]}; [run {verified["run_id"]}]({verified["run"]}). '
               f'Gate JAR produksi, {verified["unit_test_executions"]} eksekusi Java dan '
               f'{verified["required_captures"]} capture wajib lulus. Dua klien per engine; '
               f'{len(verified["images"])} PNG asli di docs/2.0/jakarta/, termasuk seluruh tampilan '
               f'tambahan {REPRESENTATIVE}. Ketajaman font belum dinilai visual; '
               'rilis dan bukti GPU/HP fisik tetap belum terpenuhi. Commit dokumentasi arsip '
               f'bukan source kode yang diuji.\n{end}')
    if start in text:
        before, after = text.split(start, 1)
        if end not in after:
            raise ValueError('Checkpoint end precedes start')
        return before + section + after.split(end, 1)[1]
    return section + '\n\n' + text


def prepare_archive(root, info):
    """Validate every input before any GitHub mutations; retain original bytes."""
    root = Path(root)
    dist = root / 'dist'
    raw_report = (dist / 'release-evidence.json').read_bytes()
    report = json.loads(raw_report)
    if report.get('commit') != info['tested_merge'] or report.get('run') != info['run']:
        raise ValueError('Evidence belongs to a different merge or Actions run')
    filename = report.get('file', '')
    if not re.fullmatch(r'VelowClient-[A-Za-z0-9.+_-]+\.jar', filename):
        raise ValueError('Invalid candidate filename')
    digest = hashlib.sha256((dist / filename).read_bytes()).hexdigest()
    checksum = (dist / 'jar.sha256').read_bytes()
    if (report.get('sha256') != digest
            or checksum.decode('utf-8').strip() != f'{digest}  {filename}'):
        raise ValueError('Candidate JAR, checksum and evidence disagree')
    engines = report.get('engines', [])
    if (len(engines) != len(VERSIONS)
            or {row.get('minecraft') for row in engines} != set(VERSIONS)
            or any(type(row.get('unit_tests')) is not int or row['unit_tests'] <= 0
                   or type(row.get('screenshots')) is not int or row['screenshots'] <= 0
                   or row.get('peer_clients') != 2 for row in engines)):
        raise ValueError('Incomplete five-engine candidate evidence')
    files = {f'{ARCHIVE}/release-evidence.json': raw_report,
             f'{ARCHIVE}/jar.sha256': checksum}
    pictures = []
    for mc in VERSIONS:
        game = root / 'evidence' / f'game-{mc}'
        if (game / 'jar.sha256').read_bytes() != checksum:
            raise ValueError(f'{mc}: captures use a different JAR')
        selected = PICTURES | (EXTRA_PICTURES if mc == REPRESENTATIVE else {})
        for name, dimensions in selected.items():
            path = game / f'{name}.png'
            data = path.read_bytes()
            if png_size(data) != dimensions:
                raise ValueError(f'{mc}/{name}: expected original {dimensions[0]}x{dimensions[1]} PNG')
            target = f'{ARCHIVE}/{mc}-{name.replace("/", "-")}.png'
            files[target] = data
            pictures.append({'minecraft': mc, 'source_artifact': f'game-{mc}',
                             'source_path': f'{name}.png', 'archive_path': target,
                             'sha256': hashlib.sha256(data).hexdigest(),
                             'width': dimensions[0], 'height': dimensions[1], 'bytes': len(data)})
    verified = dict(info, schema=1, code_gate_passed=True, visual_reviewed=False,
                    release_ready=False, archive_parent=info['source_head'],
                    jar_file=filename, jar_sha256=digest,
                    unit_test_executions=sum(row['unit_tests'] for row in engines),
                    required_captures=sum(row['screenshots'] for row in engines),
                    engines=[{key: row[key] for key in ('minecraft', 'java', 'unit_tests',
                              'screenshots', 'peer_clients', 'terrain_verified')} for row in engines],
                    images=pictures,
                    scope='Exact-JAR production gate and original PNG provenance only; '
                          'font sharpness has not been visually reviewed. Wardrobe captures are menu previews; '
                          'actual player rendering and peer visibility require separate evidence. The generated documentation '
                          'commit is not the tested source commit. Physical GPUs remain unverified.')
    files[f'{ARCHIVE}/verification.json'] = (json.dumps(verified, indent=2) + '\n').encode()
    readme = (root / ARCHIVE / 'README.md').read_bytes().decode('utf-8')
    readme = readme.replace('**Status revisi ini: menunggu CI untuk commit baru.**',
                            '**Status revisi ini: gate produksi lulus; pemeriksaan visual font menunggu.**')
    readme = readme.replace('Pengujian baru masih menunggu.',
                            f'Pengujian kode baru lulus pada run {verified["run_id"]}.')
    files[f'{ARCHIVE}/README.md'] = gallery(readme, verified).encode('utf-8')
    for document in ('PROGRESS.md', 'docs/2.0/SESSION-HANDOFF.md'):
        original = (root / document).read_bytes().decode('utf-8')
        files[document] = checkpoint(original, verified).encode('utf-8')
    return files, verified


class GitHub:
    def __init__(self, token):
        self.token = token

    def __call__(self, method, path, data=None):
        request = Request('https://api.github.com/repos/' + REPOSITORY + '/' + path,
                          data=None if data is None else json.dumps(data).encode(),
                          method=method,
                          headers={'Authorization': 'Bearer ' + self.token,
                                   'Accept': 'application/vnd.github+json',
                                   'X-GitHub-Api-Version': '2022-11-28',
                                   'Content-Type': 'application/json',
                                   'User-Agent': 'VelowClient-production-ui-archive'})
        with urlopen(request, timeout=45) as response:
            return json.load(response)


def publish(root, event, env, api):
    info = context(event, env)
    if info is None:
        print('::notice::UI archive skipped: event is not the same-repository 2.0 development PR.')
        return None
    ref = 'heads/' + BRANCH
    expected = info['source_head']

    def moved():
        current = api('GET', 'git/ref/' + ref)['object']['sha']
        if current == expected:
            return False
        print(f'::notice::UI archive skipped: {BRANCH} moved from tested source {expected} to {current}.')
        return True

    if moved():
        return None
    files, verified = prepare_archive(root, info)
    if moved():
        return None
    parent = api('GET', 'git/commits/' + expected)
    entries = []
    for path, data in sorted(files.items()):
        if not path.startswith(ARCHIVE + '/') and path not in ('PROGRESS.md', 'docs/2.0/SESSION-HANDOFF.md'):
            raise ValueError('Archive may only write its documentation directory')
        blob = api('POST', 'git/blobs', {'content': base64.b64encode(data).decode('ascii'),
                                        'encoding': 'base64'})
        entries.append({'path': path, 'mode': '100644', 'type': 'blob', 'sha': blob['sha']})
    tree = api('POST', 'git/trees', {'base_tree': parent['tree']['sha'], 'tree': entries})
    commit = api('POST', 'git/commits', {
        'message': f'Archive original production UI evidence for {expected[:12]}',
        'tree': tree['sha'], 'parents': [expected]})
    if moved():
        return None
    try:
        api('PATCH', 'git/refs/' + ref, {'sha': commit['sha'], 'force': False})
    except HTTPError as error:
        if error.code in (409, 422) and moved():
            return None
        raise
    print(f'Archived original PNGs: https://github.com/{REPOSITORY}/commit/{commit["sha"]}')
    print(f'Tested code remains {expected}; archive documentation commit was not tested as code.')
    summary = env.get('GITHUB_STEP_SUMMARY')
    if summary:
        with Path(summary).open('a') as output:
            output.write(f'\nOriginal production UI PNGs archived in documentation commit '
                         f'[{commit["sha"][:12]}](https://github.com/{REPOSITORY}/commit/{commit["sha"]}). '
                         f'Tested source: {expected}; visual font review remains pending.\n')
    return commit['sha']


def main():
    if os.environ.get('GITHUB_ACTIONS') != 'true':
        raise ValueError('UI evidence archival runs only in GitHub Actions')
    event = json.loads(Path(os.environ['GITHUB_EVENT_PATH']).read_bytes())
    if context(event, os.environ) is None:
        print('::notice::UI archive skipped: unsupported repository, branch or event.')
        return
    publish(Path('.'), event, os.environ, GitHub(os.environ['GH_TOKEN']))


if __name__ == '__main__':
    main()

