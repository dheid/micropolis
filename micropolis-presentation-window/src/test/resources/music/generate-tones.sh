#!/usr/bin/env bash
# Writes the short tones that the tests of the music player and of the sound output read.
set -euo pipefail
cd "$(dirname "$0")"

tone() {
  ffmpeg -y -loglevel error -f lavfi -i "sine=frequency=440:sample_rate=$1:duration=1" \
    -ac "$2" -b:a "$3" -map_metadata -1 -fflags +bitexact "$4"
}

tone 48000 2 320k tone.mp3
tone 48000 1 128k mono.mp3
tone 44100 2 128k tone-44100.mp3

# a long sound effect of three seconds, encoded as those of the modern set: without a Xing header,
# and a cosine, so that its first sample is loud
ffmpeg -y -loglevel error -f lavfi -i "aevalsrc=0.5*cos(2*PI*440*t):s=48000:d=3" -ac 1 -b:a 32k \
  -map_metadata -1 -fflags +bitexact -write_xing 0 effect.mp3
