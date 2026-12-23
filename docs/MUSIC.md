# Composing and rendering the music

The background music is written as Python scripts and rendered to MP3 files. The game does not play music yet; the
player, the selection and the other pieces are planned in
[milestone 13](https://github.com/dheid/micropolis/milestone/13). The scripts in [`tools/music/`](../tools/music) are the
starting point for that work.

```text
pieces/<piece>.py  →  MIDI file  →  Ardour with FluidR3 GM  →  loudness, MP3  →  checks
```

MIDI is only the step between the script and Ardour; the game never plays it.

**The script of every shipped piece and sound stays in the repository** (maintainer decision), so that each can be made
again and changed later. An audio file without its script is not committed.

## Setup

On Ubuntu 26.04, where this was tried with Ardour 9.0.0:

```bash
sudo apt install ardour ardour-lv2-plugins fluidsynth fluid-soundfont-gm ffmpeg
python3 -m venv ~/.venvs/music
~/.venvs/music/bin/pip install -r tools/music/requirements.txt
```

Neither a display nor a sound card is needed. The soundfont is FluidR3 GM for all pieces (maintainer decision, chosen by
ear); its licence is in [`tools/music/SOURCES.md`](../tools/music/SOURCES.md).

## Commands

```bash
~/.venvs/music/bin/python tools/music/render.py village-day               # about 25 seconds
~/.venvs/music/bin/python -m unittest discover -s tools/music
```

`render.py` writes the MIDI file, a WAV file with 24 bits and the MP3 file (320 kbit/s, 48 kHz) to
`tools/music/out/<piece>/`, which git ignores. It fails if the loudness is not −17 LUFS ± 1, the true peak of the MP3 is
above −1 dBTP, more than 3 dB are lost in mono, or an instrument is missing or wrong.

## The files

- [`score.py`](../tools/music/score.py): chords, melodies as text, swing, small deviations, and the MIDI file.
- [`pieces/`](../tools/music/pieces): one script per piece with its form, melodies, parts and instruments. The name of the
  file is the name of the piece.
  - `village_day.py`: the reference of the maintainer for character, sound and mix.
  - `metropolis_night.py`: approved by the maintainer, the reference for the big city.
- [`session.lua`](../tools/music/session.lua) and [`session.py`](../tools/music/session.py): build the Ardour session, with
  one track per part, a gentle equalizer and one reverb for all.
- [`render.py`](../tools/music/render.py): the whole way from the script to the checked file.

## Writing a piece

- **Start from one of the two pieces** and keep its structure: form and melodies at the top, one function per part.
- **Balance the instruments by measuring.** Those of the soundfont differ in loudness by up to 20 dB. Measure each part
  alone in its loudest section, then set the volumes in `INSTRUMENTS`.
- **Let the accompaniment leave out a tone a semitone below a long melody note**, because the two would rub
  (`Harmony` in `metropolis_night.py`).
- **Avoid piercing samples.** A muted trumpet had 61 % of its energy above 4 kHz, a soprano saxophone 0.1 %.
- **Written-out solos need rests, swing and approach notes**, or they sound like an exercise.

## What Ardour needs

Each of these cost a wrong render:

- **It loses instrument settings at the start**, because it loads the soundfont while the export already runs; the part
  then sounds as a piano. So every file begins with 60 silent seconds that repeat the settings each second, and
  `render.py` cuts them off.
- **At most seven tracks.** With nine, the first two stayed silent. `session.py` puts further parts on the last track,
  each on a MIDI channel of its own.
- **Drum kits need bank 128**: controller 0 with the value 1 before the program change, otherwise a violin plays the
  brushes.
- **The export sometimes blocks for good.** `render.py` stops it after 40 seconds and tries again, three times at most.
- **Low rumble**: some samples contain an offset or sound below 20 Hz, which costs headroom, so the mix is filtered below
  25 Hz.
- `DummyMidiBuffer: it's too late for this event` and an error about `fluid_synth_set_sample_rate()` are harmless.

To find such errors, `render.py` also plays each part with FluidSynth alone and compares the sum with the render of
Ardour. Good renders differ by at most 2 dB, one with a silent part by more than 20 dB.
