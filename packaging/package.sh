#!/usr/bin/env bash
# Builds a native installer and a portable app image that bundle a minimal Java runtime
# (jlink via jpackage), so users do not need to install Java.
#
# Usage: packaging/package.sh [installer-type...]
#   installer-type: msi | exe | dmg | pkg | deb | rpm (default: msi on Windows, dmg on macOS,
#                   deb on Linux); several types may be given; snap stages the app image in
#                   build/snap for snapcraft (snap/snapcraft.yaml); appimage builds the AppImage
#                   with its .zsync file (Linux, needs zsyncmake, downloads appimagetool)
# Requires JDK 25+ (jpackage on PATH) and the platform's packaging tools (WiX on Windows,
# fakeroot/dpkg-deb on Linux for deb, rpmbuild for rpm). Results are written to build/dist.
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

version="$(sed -n 's/^version=//p' gradle.properties)"
# jpackage needs a plain numeric version (no -SNAPSHOT etc.); macOS must not start with 0
app_version="$(echo "$version" | sed -E 's/^([0-9]+(\.[0-9]+){0,2}).*/\1/')"
[[ "$app_version" == 0.* ]] && app_version="1.${app_version#0.}"

# the JAR only: no tests and checks, and the sources stay as they are
if [[ ! -f "build/libs/micropolis-$version.jar" ]]; then
  ./gradlew :micropolis-distribution:shadowJar -x spotlessApply
fi

# keep_own_skiko <jar> <os> <arch>: Compose Desktop ships the native Skiko libraries of all six systems
# (about 95 MB), so the copy of the player JAR in the package keeps only the library of the system it is built
# for (and icudtl.dat, which all share); the JAR is re-packed with the jar tool, which every JDK has
keep_own_skiko() {
  local jar=$1 os=$2 arch=$3 work=build/jpackage-jar
  local own
  case "$os" in
    linux) own="libskiko-linux-$arch.so" ;;
    macos) own="libskiko-macos-$arch.dylib" ;;
    windows) own="skiko-windows-$arch.dll" ;;
  esac
  rm -rf "$work"
  mkdir -p "$work"
  (cd "$work" && jar --extract --file "../../$jar")
  find "$work" -maxdepth 1 \( -name 'libskiko-*' -o -name 'skiko-windows-*' \) \
    ! -name "$own" ! -name "$own.sha256" -delete
  [[ -f "$work/$own" ]] || { echo "The player JAR has no $own" >&2; return 1; }
  jar --create --file "$jar" --manifest "$work/META-INF/MANIFEST.MF" -C "$work" .
  rm -rf "$work"
}

description="Micropolis - open source city simulation based on the classic city-building game"
input=build/jpackage-input
dist=build/dist
rm -rf "$input" "$dist" build/app-image-out
mkdir -p "$input" "$dist"
cp "build/libs/micropolis-$version.jar" "$input/"
case "$(uname -m)" in
  x86_64|amd64) arch=x64 ;;
  aarch64|arm64) arch=arm64 ;;
  *) echo "Unsupported processor: $(uname -m)" >&2; exit 1 ;;
esac
keep_own_skiko "$input/micropolis-$version.jar" "$os" "$arch"

# the options of the JVM are the same in every launcher (packaging/jvm-options.sh); the launcher expands the
# variable of the player's home, which is HOME on Linux and macOS and USERPROFILE on Windows
# shellcheck source=packaging/jvm-options.sh
source packaging/jvm-options.sh
home_variable="\${HOME}"
[[ "$os" == windows ]] && home_variable="\${USERPROFILE}"
# the default options of jpackage for jlink, without --strip-native-commands (the CDS archive is made with bin/java),
# and the CDS archive of the JDK classes, which a runtime made by jlink lacks: without it the game starts without
# class sharing and the archive of the game (jvm-options.sh) has no base to build on
jlink_options="--strip-debug --no-man-pages --no-header-files --generate-cds-archive"
java_options=()
while IFS= read -r option; do
  java_options+=(--java-options "$option")
done < <(jvm_options "$home_variable/.micropolis/micropolis.jsa")

common=(
  --name Micropolis
  --app-version "$app_version"
  --vendor "Daniel Heid"
  --description "$description"
  --copyright "Copyright (C) 1989-2007 Electronic Arts Inc., 2013 Jason Long, 2020-2026 Daniel Heid"
  --icon "$icon"
  --input "$input"
  --main-jar "micropolis-$version.jar"
  --add-modules "java.desktop,java.logging,java.prefs"
  --jlink-options "$jlink_options"
  "${java_options[@]}"
  --temp build/jpackage-work
)

platform_opts=()
case "$os" in
  windows) platform_opts=(--win-menu --win-shortcut --win-dir-chooser --win-per-user-install) ;;
  linux)   platform_opts=(--linux-shortcut --linux-menu-group Game --linux-app-category games
             --resource-dir build/jpackage-resources)
           source packaging/linux-metadata.sh
           source packaging/appimage.sh
           prepare_linux_metadata "$app_version" ;;
  macos)   platform_opts=(--mac-package-name Micropolis) ;;
esac

echo "==> Portable app image ($os)"
# jpackage requires an empty --temp directory for every invocation
rm -rf build/jpackage-work
jpackage "${common[@]}" --type app-image --dest build/app-image-out
case "$os" in
  windows) archive="micropolis-$version-windows-portable.zip" ;;
  macos)   archive="micropolis-$version-macos-portable.zip" ;;
  linux)   archive="micropolis-$version-linux-portable.tar.gz" ;;
esac
case "$os" in
  windows) (cd build/app-image-out && jar --create --file "../../$dist/$archive" --no-manifest Micropolis* ) ;;
  # jar stores no permissions, so the launcher would not be executable after unpacking; ditto keeps them, the symbolic
  # links and the signature, and --sequesterRsrc puts extended attributes next to the app instead of into it
  macos)   ditto -c -k --sequesterRsrc --keepParent build/app-image-out/Micropolis.app "$dist/$archive" ;;
  linux)   tar -C build/app-image-out -czf "$dist/$archive" Micropolis ;;
esac

for type in "${types[@]}"; do
  if [[ "$type" == snap ]]; then
    echo "==> Snap input (build/snap)"
    prepare_snap "$description"
    continue
  fi
  if [[ "$type" == appimage ]]; then
    echo "==> AppImage"
    build_appimage "$version" "$description"
    continue
  fi
  echo "==> Installer ($type)"
  rm -rf build/jpackage-work
  type_opts=()
  case "$type" in
    deb) type_opts=(--linux-deb-maintainer mail@daniel-heid.de --linux-package-name "$deb_package") ;;
    rpm) type_opts=(--linux-rpm-license-type GPL-3.0-only); prepare_rpm_spec ;;
  esac
  # ${array[@]+...}: an empty array is "unbound" for the old bash of macOS
  jpackage "${common[@]}" "${platform_opts[@]}" ${type_opts[@]+"${type_opts[@]}"} \
    --about-url https://micropolis.daniel-heid.de --license-file LICENSE --type "$type" --dest "$dist"
  if [[ "$type" == deb ]]; then
    complete_deb "$(echo "$dist"/"$deb_package"_*.deb)"
  fi
done

rm -rf build/app-image-out
echo "==> Done:"
ls -lh "$dist"
