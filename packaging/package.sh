#!/usr/bin/env bash
# Builds a native installer and a portable app image that bundle a minimal Java runtime
# (jlink via jpackage), so users do not need to install Java.
#
# Usage: packaging/package.sh [installer-type...]
#   installer-type: msi | exe | dmg | pkg | deb | rpm (default: msi on Windows, dmg on macOS,
#                   deb on Linux); several types may be given
# Requires JDK 25+ (jpackage on PATH) and the platform's packaging tools (WiX on Windows,
# fakeroot/dpkg-deb on Linux for deb, rpmbuild for rpm). Results are written to target/dist.
set -euo pipefail

cd "$(dirname "$0")/.."

case "$(uname -s)" in
  Linux*)  os=linux;  default_type=deb; icon=packaging/icons/micropolis.png ;;
  Darwin*) os=macos;  default_type=dmg; icon=packaging/icons/micropolis.icns ;;
  MINGW*|MSYS*|CYGWIN*) os=windows; default_type=msi; icon=packaging/icons/micropolis.ico ;;
  *) echo "Unsupported OS: $(uname -s)" >&2; exit 1 ;;
esac
types=("$@")
[[ ${#types[@]} -eq 0 ]] && types=("$default_type")

version="$(./mvnw -q -ntp -N help:evaluate -Dexpression=project.version -DforceStdout)"
# jpackage needs a plain numeric version (no -SNAPSHOT etc.); macOS must not start with 0
app_version="$(echo "$version" | sed -E 's/^([0-9]+(\.[0-9]+){0,2}).*/\1/')"
[[ "$app_version" == 0.* ]] && app_version="1.${app_version#0.}"

if [[ ! -f "target/micropolis-$version.jar" ]]; then
  ./mvnw -B -ntp -DskipTests clean package
fi

input=target/jpackage-input
dist=target/dist
rm -rf "$input" "$dist"
mkdir -p "$input" "$dist"
cp "target/micropolis-$version.jar" "$input/"

common=(
  --name Micropolis
  --app-version "$app_version"
  --vendor "Daniel Heid"
  --description "Micropolis - open source city simulation based on the classic city-building game"
  --copyright "GNU General Public License v3.0"
  --icon "$icon"
  --input "$input"
  --main-jar "micropolis-$version.jar"
  --add-modules java.desktop,java.logging,java.prefs
  --java-options "-Xmx1g"
  --java-options "--enable-native-access=ALL-UNNAMED"
  --temp target/jpackage-work
)

platform_opts=()
case "$os" in
  windows) platform_opts=(--win-menu --win-shortcut --win-dir-chooser --win-per-user-install) ;;
  linux)   platform_opts=(--linux-shortcut --linux-menu-group Game --linux-app-category games
             --resource-dir packaging/linux) ;;
  macos)   platform_opts=(--mac-package-name Micropolis) ;;
esac

echo "==> Portable app image ($os)"
# jpackage requires an empty --temp directory for every invocation
rm -rf target/jpackage-work
jpackage "${common[@]}" --type app-image --dest target/app-image-out
case "$os" in
  windows) archive="micropolis-$version-windows-portable.zip" ;;
  macos)   archive="micropolis-$version-macos-portable.zip" ;;
  linux)   archive="micropolis-$version-linux-portable.tar.gz" ;;
esac
case "$archive" in
  *.zip)    (cd target/app-image-out && jar --create --file "../../$dist/$archive" --no-manifest Micropolis* ) ;;
  *.tar.gz) tar -C target/app-image-out -czf "$dist/$archive" Micropolis ;;
esac

for type in "${types[@]}"; do
  echo "==> Installer ($type)"
  rm -rf target/jpackage-work
  jpackage "${common[@]}" "${platform_opts[@]}" --license-file LICENSE --type "$type" --dest "$dist"
done

rm -rf target/app-image-out
echo "==> Done:"
ls -lh "$dist"
