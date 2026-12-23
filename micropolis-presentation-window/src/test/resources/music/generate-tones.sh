#!/usr/bin/env bash
# Writes the short tones that the tests of the music player read, one second each.
set -euo pipefail
cd "$(dirname "$0")"

tone() {
  ffmpeg -y -loglevel error -f lavfi -i "sine=frequency=440:sample_rate=$1:duration=1" \
    -ac "$2" -b:a "$3" -map_metadata -1 -fflags +bitexact "$4"
}

tone 48000 2 320k tone.mp3
tone 48000 1 128k mono.mp3
tone 44100 2 128k tone-44100.mp3
