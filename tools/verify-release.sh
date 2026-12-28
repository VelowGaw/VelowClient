#!/usr/bin/env bash
# Usage: bash tools/verify-release.sh <directory with all remapped JARs>
set -euo pipefail
version=$(sed -n 's/^mod_version=//p' "$(dirname "$0")/../gradle.properties")
loader=$(sed -n 's/^loader_version=//p' "$(dirname "$0")/../gradle.properties")
cd "${1:?Provide the release directory}"
files=()
for mc in 1.20.{1..6} 1.21 1.21.{1..4}; do
  jar="VelowClient-${version}+mc${mc}.jar"
  unzip -tq "$jar"
  manifest=$(unzip -p "$jar" fabric.mod.json)
  manifest=${manifest//[[:space:]]/}
  java=21
  if [[ $mc == 1.20.[1-4] ]]; then java=17; fi
  for field in '"id":"velowclient"' '"environment":"*"' '"fabric-api":"*"' '"main":["io.github.velowgaw.velow.BadgeRelay"]' \
      "\"minecraft\":\"$mc\"" "\"fabricloader\":\">=$loader\"" "\"java\":\">=$java\"" \
      "\"version\":\"${version}+mc${mc}\""; do
    grep -Fq "$field" <<< "$manifest" || { echo "$jar: missing $field" >&2; exit 1; }
  done
  refmap=$(unzip -p "$jar" 'VelowClient-refmap.json')
  contents=$(unzip -Z1 "$jar")
  for file in VelowClient RenderBudget Settings Optimizer SpatialIndex ui/VelowScreen mixin/EntityRendererMixin \
      BadgeRelay Badges BadgeClientPackets BadgePackets Presence ChunkWork Crowd \
      mixin/UploadAccess mixin/PlayerDetailMixin mixin/PlayerLabelMixin mixin/TabBadgeMixin \
      mixin/FpsLimiterMixin mixin/ParticleManagerMixin mixin/WeatherMixin mixin/CloudMixin mixin/ShadowMixin \
      mixin/FrameMixin mixin/SignMixin mixin/SoundMixin mixin/SpawnerMixin mixin/KeyboardMixin; do
    grep -Fxq "io/github/velowgaw/velow/$file.class" <<< "$contents"
    if [[ $file == mixin/* ]]; then grep -Fq "io/github/velowgaw/velow/$file\"" <<< "$refmap"; fi
  done
  grep -Fxq 'assets/velowclient/font/ofl.txt' <<< "$contents"
  grep -Fxq 'assets/velowclient/font/badge.json' <<< "$contents"
  cmp <(unzip -p "$jar" assets/velowclient/icon.png) <(unzip -p "$jar" assets/velowclient/textures/font/icon.png)
  if grep -Eiq 'SmokeClient|RenderScene|ScenePlayer|Test.class|astralite|oneclient|\.jar$' <<< "$contents"; then
    echo "Unexpected files in $jar" >&2
    exit 1
  fi
  files+=("$jar")
done
sha256sum "${files[@]}"
