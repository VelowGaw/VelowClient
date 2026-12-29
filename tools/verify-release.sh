#!/usr/bin/env bash
# Usage: bash tools/verify-release.sh <directory with the universal JAR> [test targets...]
set -euo pipefail
version=$(sed -n 's/^mod_version=//p' "$(dirname "$0")/../gradle.properties")
loader=$(sed -n 's/^loader_version=//p' "$(dirname "$0")/../gradle.properties")
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
cd "${1:?Provide the release directory}"
shift
if (( !$# )); then set -- 1.20.1 1.21.1 1.21.4; fi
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
grep -Fxq 'assets/velowclient/font/ofl.txt' <<< "$contents"
grep -Fxq 'assets/velowclient/font/plex-OFL.txt' <<< "$contents"
grep -Fxq 'assets/velowclient/font/heading.json' <<< "$contents"
grep -Fxq 'assets/velowclient/font/badge.json' <<< "$contents"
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
  for field in '"id":"velowclient_engine"' '"environment":"*"' '"fabric-api":"*"' '"main":["io.github.velowgaw.velow.BadgeRelay"]' \
      '"client":["io.github.velowgaw.velow.VelowClient"]' "\"velowclient\":\"$version\"" \
      "\"minecraft\":\"$mc\"" "\"fabricloader\":\">=$loader\"" "\"java\":\">=$java\"" \
      "\"version\":\"${version}-mc.${mc}\""; do
    grep -Fq "$field" <<< "$engine" || { echo "$mc: missing $field" >&2; exit 1; }
  done
  refmap=$(unzip -p "$jar" 'VelowClient-refmap.json')
  contents=$(unzip -Z1 "$jar")
  for file in VelowClient RenderBudget Settings Optimizer SpatialIndex ui/VelowScreen mixin/EntityRendererMixin \
      BadgeRelay Badges BadgeClientPackets BadgePackets BadgeSignal Presence ChunkWork Crowd Appearance \
      ui/MenuLayout \
      mixin/PlayerPartsAccess mixin/BadgeOptionsMixin \
      mixin/UploadAccess mixin/PlayerDetailMixin mixin/PlayerLabelMixin mixin/TabBadgeMixin \
      mixin/HitMarkMixin mixin/BlockDetailMixin \
      mixin/FpsLimiterMixin mixin/ParticleManagerMixin mixin/WeatherMixin mixin/CloudMixin mixin/ShadowMixin \
      mixin/FrameMixin mixin/SignMixin mixin/SoundMixin mixin/SpawnerMixin mixin/KeyboardMixin; do
    grep -Fxq "io/github/velowgaw/velow/$file.class" <<< "$contents"
    if [[ $file == mixin/* ]]; then grep -Fq "io/github/velowgaw/velow/$file\"" <<< "$refmap"; fi
  done
  if grep -Eiq 'SmokeClient|RenderScene|ScenePlayer|PeerCheck|Test.class|astralite|oneclient|\.jar$' <<< "$contents"; then
    echo "Unexpected files in $jar" >&2
    exit 1
  fi
done
sha256sum "$outer"
