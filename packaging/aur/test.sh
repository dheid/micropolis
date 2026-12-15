#!/usr/bin/env bash
# Builds the AUR package in a fresh Arch Linux container, checks it with namcap and starts the
# installed game on a virtual display. Needs docker.
#
# Usage: packaging/aur/test.sh
set -euo pipefail

cd "$(dirname "$0")"

docker run --rm -v "$PWD/PKGBUILD:/PKGBUILD:ro" archlinux:base-devel bash -euc '
  pacman -Syu --noconfirm --needed jdk-openjdk maven namcap pacman-contrib appstream desktop-file-utils \
    xorg-server-xvfb xorg-xwininfo ttf-dejavu > /dev/null
  useradd -m build
  echo "build ALL=(ALL) NOPASSWD: ALL" > /etc/sudoers.d/build
  install -d -o build /work
  install -o build -m644 /PKGBUILD /work/
  cd /work
  # the repository holds the checksum of the last release whose PKGBUILD was tested; the version may be newer
  su build -c "updpkgsums && makepkg --syncdeps --noconfirm && makepkg --printsrcinfo > .SRCINFO"
  namcap PKGBUILD *.pkg.tar.zst
  pacman -U --noconfirm *.pkg.tar.zst > /dev/null
  appstreamcli validate --no-net /usr/share/metainfo/io.github.dheid.micropolis.metainfo.xml
  desktop-file-validate /usr/share/applications/micropolis-java-Micropolis.desktop
  cat /usr/share/applications/micropolis-java-Micropolis.desktop
  su build -c "xvfb-run -a sh -c \"micropolis-java > /tmp/game.log 2>&1 & sleep 20; \
    xwininfo -root -tree | grep -i micropolis\"" || { cat /tmp/game.log; exit 1; }
  cat /tmp/game.log
'
