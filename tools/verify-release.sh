#!/usr/bin/env bash
# Usage: bash tools/verify-release.sh <directory with the universal JAR> [test targets...]
set -euo pipefail
script_dir=$(cd -- "$(dirname -- "$0")" && pwd)
version=$(sed -n 's/^mod_version=//p' "$(dirname "$0")/../gradle.properties")
loader=$(sed -n 's/^loader_version=//p' "$(dirname "$0")/../gradle.properties")
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
cd "${1:?Provide the release directory}"
shift
if (( !$# )); then set -- 1.20.1 1.21.1 1.21.4 1.21.11 26.3; fi
outer="VelowClient-${version}.jar"
unzip -tq "$outer"
manifest=$(unzip -p "$outer" fabric.mod.json)
manifest=${manifest//[[:space:]]/}
for field in '"id":"velowclient"' '"velowclient_engine":"*"' "\"version\":\"$version\"" "\"fabricloader\":\">=$loader\""; do
  grep -Fq "$field" <<< "$manifest"
done
contents=$(unzip -Z1 "$outer")
[[ $(grep -c '\.jar$' <<< "$contents") == "$#" ]]
if grep -Eq '\.class$' <<< "$contents"; then exit 1; fi
for resource in ui.json heading.json mono.json page.json jakarta-ofl.txt jakarta-regular.ttf jakarta-semibold.ttf jakarta-bold.ttf jetbrains-ofl.txt jetbrains-mono-medium.ttf; do
  grep -Fxq "assets/velowclient/font/$resource" <<< "$contents"
done
if grep -E '^assets/velowclient/font/(plex-|geist-|inter-|poppins-|outfit).*\.ttf$' <<< "$contents"; then exit 1; fi
grep -Fxq 'assets/velowclient/font/badge.json' <<< "$contents"
for texture in icons modules switches; do grep -Fxq "assets/velowclient/$texture.png" <<< "$contents"; done
grep -Fxq 'assets/velowclient/lucide-license.txt' <<< "$contents"
python3 - "$outer" "$script_dir" <<'PY'
from io import BytesIO
import json
from pathlib import PurePosixPath
import struct
import sys
from zipfile import ZipFile

sys.path.insert(0, sys.argv[2])
from universal import cosmetic_classes, verify_cosmetic_assets

with ZipFile(sys.argv[1]) as jar:
    verify_cosmetic_assets(jar.namelist(), jar.read)
    for entry in json.loads(jar.read('fabric.mod.json'))['jars']:
        with ZipFile(BytesIO(jar.read(entry['file']))) as engine:
            mc = json.loads(engine.read('fabric.mod.json'))['depends']['minecraft']
            if not set(cosmetic_classes(mc)).issubset(engine.namelist()):
                raise SystemExit(f'{mc}: missing production cosmetic classes')
    for name, expected in {'icons.png': (24*32, 32), 'modules.png': (64*32, 32),
                           'switches.png': (16*34, 34)}.items():
        data = jar.read(str(PurePosixPath('assets/velowclient') / name))
        if data[:8] != b'\x89PNG\r\n\x1a\n' or len(data) < 24 or struct.unpack('>II', data[16:24]) != expected:
            raise SystemExit(f'Unexpected packaged UI atlas: {name}')
PY
cmp <(unzip -p "$outer" assets/velowclient/icon.png) <(unzip -p "$outer" assets/velowclient/textures/font/icon.png)
for mc in "$@"; do
  path="META-INF/jars/VelowClient-${version}+mc${mc}.jar"
  grep -Fq "\"file\":\"$path\"" <<< "$manifest"
  jar="$tmp/engine.jar"
  unzip -p "$outer" "$path" > "$jar"
  unzip -tq "$jar"
  engine=$(unzip -p "$jar" fabric.mod.json)
  engine=${engine//[[:space:]]/}
  java=21
  if [[ $mc == 1.20.[1-4] ]]; then java=17; fi
  if [[ $mc == 26.3 ]]; then java=25; fi
  for field in '"id":"velowclient_engine"' '"fabric-api":"*"' \
      '"client":["io.github.velowgaw.velow.VelowClient"]' "\"velowclient\":\"$version\"" \
      "\"minecraft\":\"$mc\"" "\"fabricloader\":\">=$loader\"" "\"java\":\">=$java\"" \
      "\"version\":\"${version}-mc.${mc}\""; do
    grep -Fq "$field" <<< "$engine" || { echo "$mc: missing $field" >&2; exit 1; }
  done
  contents=$(unzip -Z1 "$jar")
  if grep -Eiq 'SmokeClient|IntegrationCheck|RenderScene|ScenePlayer|PeerCheck|MenuBenchmark|MenuMetrics|ParticleBenchmark|ZoomCheck|CrosshairCheck|BlockOverlayCheck|BlockOverlayClient|HudCheck|CosmeticRenderCheck|Test.class|astralite|oneclient|fastclient|\.jar$|^assets/' <<< "$contents"; then
    echo "Unexpected files in $jar" >&2
    exit 1
  fi
  for file in ClientTools FramePressure mixin/ItemCopiesMixin modules/Modules modules/ChatActions modules/ClickWindow DecoratedNames \
      modules/KeySettings modules/CoordinateSettings mixin/CapeMixin ui/LibraryScreen ui/HomeScreen ui/HubScreen ui/HudOverlay ui/HudEditorScreen; do
    grep -Fxq "io/github/velowgaw/velow/$file.class" <<< "$contents"
  done
  if [[ $mc == 1.21.11 ]]; then
    grep -Fq '"environment":"*"' <<< "$engine"
    grep -Fq '"main":["io.github.velowgaw.velow.BadgeRelay"]' <<< "$engine"
    grep -Fxq 'velowclient12111.mixins.json' <<< "$contents"
    for file in VelowClient RenderBudget FrameTimes Settings Optimizer Badges BadgeRelay BadgePackets BadgeClientPackets \
        mixin/PlayerLabelMixin mixin/TabBadgeMixin mixin/FrameMixin mixin/ParticleManagerMixin; do
      grep -Fxq "io/github/velowgaw/velow/$file.class" <<< "$contents"
    done
    continue
  fi
  if [[ $mc == 26.3 ]]; then
    grep -Fq '"environment":"client"' <<< "$engine"
    grep -Fxq 'velowclient26.mixins.json' <<< "$contents"
    for file in VelowClient Settings RenderBudget FrameTimes Appearance Optimizer Badges Crowd BadgeSignal Presence \
        SpatialIndex ChunkWork ui/Panel ui/VelowScreen ui/MenuAccess ui/MenuLayout ui/SettingsSearch ui/BoundedCache \
        mixin/KeyboardMixin mixin/FrameMixin mixin/PlayerPartsAccess mixin/BadgeOptionsMixin \
        mixin/TabBadgeMixin mixin/PlayerLabelMixin mixin/PlayerDetailMixin mixin/ShadowMixin \
        mixin/ParticleManagerMixin mixin/DebrisMixin mixin/WeatherMixin mixin/CloudMixin mixin/SoundMixin \
        mixin/FpsLimiterMixin mixin/BlockDetailMixin mixin/SignMixin; do
      grep -Fxq "io/github/velowgaw/velow/$file.class" <<< "$contents"
    done
    continue
  fi
  grep -Fq '"environment":"*"' <<< "$engine"
  grep -Fq '"main":["io.github.velowgaw.velow.BadgeRelay"]' <<< "$engine"
  refmap=$(unzip -p "$jar" 'VelowClient-refmap.json')
  if [[ $mc == 1.21.1 ]]; then
    # A name-only renderStack selector silently maps to the World overload (method_56857).
    grep -Fq 'Lnet/minecraft/class_916;method_56858(Lnet/minecraft/class_918;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_1799;Lnet/minecraft/class_1087;ZLnet/minecraft/class_5819;)V' <<< "$refmap"
  fi
  for file in VelowClient RenderBudget FrameTimes Settings Optimizer SpatialIndex ui/VelowScreen mixin/EntityRendererMixin \
      BadgeRelay Badges BadgeClientPackets BadgePackets BadgeSignal Presence ChunkWork Crowd Appearance \
      ui/MenuLayout ui/MenuAccess ui/SettingsSearch ui/BoundedCache \
      mixin/PlayerPartsAccess mixin/BadgeOptionsMixin \
      mixin/UploadAccess mixin/PlayerDetailMixin mixin/PlayerLabelMixin mixin/TabBadgeMixin \
      mixin/HitMarkMixin mixin/BlockDetailMixin \
      mixin/FpsLimiterMixin mixin/ParticleManagerMixin mixin/WeatherMixin mixin/CloudMixin mixin/ShadowMixin \
      mixin/FrameMixin mixin/SignMixin mixin/SoundMixin mixin/SpawnerMixin mixin/KeyboardMixin; do
    grep -Fxq "io/github/velowgaw/velow/$file.class" <<< "$contents"
    if [[ $file == mixin/* ]]; then grep -Fq "io/github/velowgaw/velow/$file\"" <<< "$refmap"; fi
  done
done
sha256sum "$outer"
