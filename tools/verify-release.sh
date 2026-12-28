#!/usr/bin/env bash
# Usage: bash tools/verify-release.sh <directory with all remapped JARs>
set -euo pipefail
version=$(sed -n 's/^mod_version=//p' "$(dirname "$0")/../gradle.properties")
cd "${1:?Provide the release directory}"
files=()
for mc in 1.20.{1..6} 1.21 1.21.{1..4}; do
  jar="VelowClient-${version}+mc${mc}.jar"
  unzip -tq "$jar"
  manifest=$(unzip -p "$jar" fabric.mod.json)
  grep -Eq '"id"[[:space:]]*:[[:space:]]*"velowclient"' <<< "$manifest"
  grep -Eq '"minecraft"[[:space:]]*:[[:space:]]*"'"${mc//./\.}"'"' <<< "$manifest"
  contents=$(unzip -Z1 "$jar")
  for file in VelowClient RenderBudget Settings Optimizer SpatialIndex ui/VelowScreen mixin/EntityRendererMixin \
      mixin/FpsLimiterMixin mixin/ParticleManagerMixin mixin/WeatherMixin mixin/CloudMixin mixin/ShadowMixin \
      mixin/FrameMixin mixin/SignMixin mixin/SoundMixin mixin/SpawnerMixin; do
    grep -Fxq "io/github/velowgaw/velow/$file.class" <<< "$contents"
  done
  grep -Fxq 'assets/velowclient/font/ofl.txt' <<< "$contents"
  if grep -Eiq 'SmokeClient|RenderScene|Test.class|astralite|oneclient|\.jar$' <<< "$contents"; then
    echo "Unexpected files in $jar" >&2
    exit 1
  fi
  files+=("$jar")
done
sha256sum "${files[@]}"
