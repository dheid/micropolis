#!/usr/bin/env bash
# Run once while online, and again after pulling main: fetches what development needs, so that it works
# without network afterwards (CONTRIBUTING.md, "Working offline").
set -euo pipefail
cd "$(dirname "$0")/.."

git fetch origin

tasks=(build)
# with an Android SDK, found as in settings.gradle.kts, also the Android checks of CI (job "Android check")
if [[ -n "${ANDROID_HOME:-}${ANDROID_SDK_ROOT:-}" ]] || grep -qs 'sdk\.dir' local.properties; then
  tasks+=(
    :micropolis-android-check:assembleRelease
    :micropolis-android-check:lintRelease
    :micropolis-presentation-compose:compileAndroidMain
    :micropolis-presentation-compose:lintAndroidMain
    :micropolis-presentation-compose:lint
  )
fi

# a build resolves every dependency and tool, also when its tasks come from the build cache
./gradlew "${tasks[@]}"

if command -v npm >/dev/null; then
  (cd website && npm ci)
fi

# the Python scripts of tools/: their packages, pxl for the modern pictures and the soundfont for music and sounds
if command -v uv >/dev/null; then
  uv sync --locked
fi

pxl_commit=$(sed -n 's/.*checkout \([0-9a-f]\{40\}\)$/\1/p' tools/draw_modern.py)
[[ -d build/pxl ]] || git clone https://github.com/uilianks/pxl.git build/pxl
git -C build/pxl cat-file -e "$pxl_commit^{commit}" 2>/dev/null || git -C build/pxl fetch origin
git -C build/pxl checkout --quiet "$pxl_commit"

# Linux has a package of the soundfont (docs/MUSIC.md), macOS has none, so its file comes from the one of Debian
soundfont="$HOME/Library/Audio/Sounds/Banks/FluidR3_GM.sf2"
if [[ $(uname) == Darwin && ! -f $soundfont ]]; then
  package=https://deb.debian.org/debian/pool/main/f/fluid-soundfont/fluid-soundfont-gm_3.1-5.3_all.deb
  checksum=$(grep -F FluidR3_GM.sf2 tools/music/SOURCES.md | grep -oE '[0-9a-f]{64}')
  download=$(mktemp -d)
  trap 'rm -rf "$download"' EXIT
  curl --fail --location --silent --show-error --output "$download/package.deb" "$package"
  bsdtar -xOf "$download/package.deb" 'data.tar.*' |
    bsdtar -xOf - ./usr/share/sounds/sf2/FluidR3_GM.sf2 >"$download/FluidR3_GM.sf2"
  echo "$checksum  $download/FluidR3_GM.sf2" | shasum -a 256 --check
  mkdir -p "$(dirname "$soundfont")"
  mv "$download/FluidR3_GM.sf2" "$soundfont"
fi

for program in uv node ffmpeg fluidsynth; do
  command -v "$program" >/dev/null || echo "$program is missing, some scripts of tools/ need it (docs/PYTHON.md)."
done

# things to read offline; skipped without a signed-in GitHub CLI
if gh auth status >/dev/null 2>&1; then
  mkdir -p build/offline
  gh issue list --state open --limit 500 --json number,title,labels,milestone,body,comments \
    >build/offline/issues.json
  run=$(gh run list -w build.yml -b main -e push -s success -L 1 --json databaseId -q '.[0].databaseId')
  rm -rf build/main-coverage
  gh run download -n module-coverage -D build/main-coverage "$run" ||
    echo "No coverage report of main available."
fi

echo "Ready to work offline."
