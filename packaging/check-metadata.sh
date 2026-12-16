#!/usr/bin/env bash
# Checks that the Linux packages in target/dist name publisher, license, homepage and long
# description and ship AppStream metadata and an icon, so software centers can show them.
# Reads the package files without installing them.
#
# Usage: packaging/check-metadata.sh   (after packaging/package.sh deb [rpm])
#        packaging/check-metadata.sh <file.snap>   (checks the snap instead)
set -euo pipefail

cd "$(dirname "$0")/.."
dist=target/dist
homepage=https://micropolis.daniel-heid.de
# the languages of the game besides English
languages="bn de es fr hi ja pt_BR sv zh_CN"
component=io.github.dheid.micropolis
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT

# expect <name> <actual text> <extended regex a line has to match>
expect() {
  if ! grep -qE -- "$3" <<< "$2"; then
    printf 'Package metadata: %s does not match "%s":\n%s\n' "$1" "$3" "$2" >&2
    exit 1
  fi
}

# check_files <root of the extracted package> <package name>
check_files() {
  local metainfo="$1/usr/share/metainfo/$component.metainfo.xml"
  [[ -f "$metainfo" ]] || { echo "Missing AppStream metadata: $metainfo" >&2; exit 1; }
  [[ -f "$1/usr/share/icons/hicolor/256x256/apps/$component.png" ]] \
    || { echo "Missing icon for software centers" >&2; exit 1; }
  appstreamcli validate --no-net "$metainfo"
  # the launchable must name the desktop entry the package registers
  local desktop_id
  desktop_id="$(sed -n 's/.*<launchable type="desktop-id">\(.*\)<\/launchable>.*/\1/p' "$metainfo")"
  [[ -f "$1/opt/$2/lib/$desktop_id" ]] \
    || { echo "No desktop entry named '$desktop_id' in the package" >&2; exit 1; }
}

# check_translations <root of the extracted package> <package name>: the website, the manual and
# the texts in every language of the game
check_translations() {
  local metainfo desktop language
  metainfo="$(cat "$1/usr/share/metainfo/$component.metainfo.xml")"
  desktop="$(cat "$1/opt/$2/lib/$2-Micropolis.desktop")"
  expect "AppStream homepage" "$metainfo" "<url type=\"homepage\">$homepage</url>"
  expect "AppStream help" "$metainfo" "<url type=\"help\">$homepage/manual/</url>"
  expect "desktop keywords" "$desktop" '^Keywords=.+;$'
  expect "desktop generic name" "$desktop" '^GenericName=.+'
  for language in $languages; do
    expect "AppStream summary $language" "$metainfo" "<summary xml:lang=\"$language\">"
    expect "AppStream description $language" "$metainfo" "<p xml:lang=\"$language\">"
    expect "desktop comment $language" "$desktop" "^Comment\[$language\]=.+"
  done
}

# check_snap <snap file>: what the App Center shows, taken from the AppStream metadata
check_snap() {
  local info
  info="$(snap info --verbose "$1")"
  expect "snap license" "$info" "^license: +GPL-3\.0-only\$"
  expect "snap summary" "$info" "^summary: +.{10}"
  expect "snap description" "$info" "^  .{20}"
  expect "snap homepage" "$info" "^    - $homepage\$"
  expect "snap contact" "$info" "^  contact:\$"
  echo "OK: snap metadata is complete"
}

if [[ $# -gt 0 ]]; then
  check_snap "$1"
  exit
fi

deb="$(echo "$dist"/micropolis-java_*.deb)"
expect Maintainer "$(dpkg-deb -f "$deb" Maintainer)" '^Daniel Heid <[^@]+@[^@]+>$'
expect Homepage "$(dpkg-deb -f "$deb" Homepage)" "^$homepage\$"
expect "long description" "$(dpkg-deb -f "$deb" Description)" '^ .{20}'
dpkg-deb -x "$deb" "$work/deb"
expect copyright "$(cat "$work/deb/opt/micropolis-java/share/doc/copyright")" \
  '^Copyright: .*Electronic Arts.*Jason Long.*Daniel Heid'
check_files "$work/deb" micropolis-java
check_translations "$work/deb" micropolis-java
expect Conflicts "$(dpkg-deb -f "$deb" Conflicts)" '^micropolis \(>= 1~\)$'
expect Replaces "$(dpkg-deb -f "$deb" Replaces)" '^micropolis \(>= 1~\)$'

rpm_file="$(echo "$dist"/micropolis-*.rpm)"
if [[ -f "$rpm_file" ]]; then
  info="$(rpm -qip "$rpm_file")"
  expect Vendor "$info" '^Vendor *: Daniel Heid'
  expect License "$info" '^License *: GPL-3\.0-only'
  expect URL "$info" "^URL *: $homepage\$"
  expect "long description" "$(rpm -qp --qf '%{description}' "$rpm_file" | wc -l)" '^[1-9]'
  mkdir "$work/rpm"
  rpm2cpio "$(realpath "$rpm_file")" | (cd "$work/rpm" && cpio -idm --quiet)
  check_files "$work/rpm" micropolis
  check_translations "$work/rpm" micropolis
fi
echo "OK: package metadata is complete"
