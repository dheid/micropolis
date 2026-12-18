#!/usr/bin/env bash
# Renders all application icon files from micropolis.svg. Needs ImageMagick 7 and Python 3.
set -euo pipefail

cd "$(dirname "$0")"
resources=../../micropolis-presentation-window/src/main/resources
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

magick -background none micropolis.svg -strip "PNG32:$tmp/16.png"
# whole multiples of the 16 pixel grid stay crisp; -scale repeats pixels
for size in 32 48 64 128 256 512 1024; do
  magick "$tmp/16.png" -scale "${size}x${size}" -strip "PNG32:$tmp/$size.png"
done
magick "$tmp/48.png" -scale 24x24 -strip "PNG32:$tmp/24.png"

for size in 16 24 32 48 128 256; do
  cp "$tmp/$size.png" "$resources/micropolism-$size.png"
done
cp "$tmp/64.png" "$resources/micropolism.png"
cp "$tmp/256.png" micropolis.png
magick "$tmp"/{16,24,32,48,64,128,256}.png micropolis.ico
python3 -I - "$tmp" micropolis.icns <<'PYTHON'
import struct, sys

sizes = dict(icp4=16, icp5=32, icp6=64, ic07=128, ic08=256, ic09=512, ic10=1024,
             ic11=32, ic12=64, ic13=256, ic14=512)
entries = b""
for kind, size in sizes.items():
    data = open(f"{sys.argv[1]}/{size}.png", "rb").read()
    entries += kind.encode() + struct.pack(">I", len(data) + 8) + data
with open(sys.argv[2], "wb") as icns:
    icns.write(b"icns" + struct.pack(">I", len(entries) + 8) + entries)
PYTHON
