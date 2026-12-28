# Sound effects

The sound effects and ambient sounds of the modern mode are made by Python scripts in
[`tools/sounds/`](../tools/sounds), so that every one can be made again and changed later. The classic mode keeps the
sounds of the original. How they should sound is in [SOUND_DIRECTION.md](SOUND_DIRECTION.md), how a sound gets into the game is in [EXTENDING.md](EXTENDING.md), the music in
[MUSIC.md](MUSIC.md), the scripts and their checks in [PYTHON.md](PYTHON.md).

A sound file is committed only after the maintainer has heard and approved it, unless the maintainer accepts it unheard, as
the [musical signals](SOUND_DIRECTION.md#the-musical-signals). Until then it stays in
`tools/sounds/out/`, which git ignores.

## Setup

- [uv](https://docs.astral.sh/uv/), which installs Python and the packages of [`uv.lock`](../uv.lock): `numpy`, `scipy`,
  `numba`, `pedalboard` and `mido`
- `ffmpeg` (with `libmp3lame`)
- for tonal sounds `fluidsynth` and the soundfont FluidR3 GM (on Ubuntu the packages `fluidsynth` and
  `fluid-soundfont-gm`, on macOS `brew install fluid-synth` and [`tools/prepare-offline.sh`](../CONTRIBUTING.md#working-offline),
  which puts the soundfont into `~/Library/Audio/Sounds/Banks/`)

Neither a display nor a sound card is needed. CI makes no sounds; it only checks the scripts and runs their tests.

## Commands

```bash
uv run python tools/sounds/render.py demo             # the sounds of a script: make and check them
uv run python tools/sounds/render.py hammer chime     # single sounds
uv run python tools/sounds/render.py faraway traffic nature wildlife playground waterside   # the ambience of the land
uv run python tools/sounds/render.py works shops powerhouse rails aircraft construction stadium sirens   # and of the districts
uv run python tools/sounds/render.py --audition demo  # one MP3 file to listen to: out/audition-demo.mp3
uv run python tools/sounds/render.py --check          # every shipped file is what its script makes
```

The exit status is 1 if a check failed. The first run compiles the loops of `numba`, which takes about two seconds.

`effects/demo.py` is the demo set of the tool chain: a hammer blow in three variants, the crackle of a power line, a
chime, a rumble and a loop of wind. None of them is a sound of the game.

## Adding a sound

In `tools/sounds/effects/<family>.py` (`building.py`, `interface.py`, `news.py`, `disasters.py`, `traffic.py` …) write
a function and register it in `SOUNDS` of the same file:

```python
def knock(seed: int) -> Audio:
    """A knock on a wooden door."""
    wood = bodies.struck(bodies.WOOD, 180, 0.2, seed)
    return finish.in_room(wood, 0.4)


SOUNDS = (Effect("knock", BUILDING, knock, variants=3, often=True),)
```

- The function returns samples at 96 kHz (`synth.RATE`), mono or with a column for each ear. It takes everything random
  from the seed; variant 1 gets seed 1.
- `Effect` names the file, the [family](../tools/sounds/families.py) with its limits, the number of variants (files
  `knock-1` to `knock-3`), the classic sound it replaces (`replaces="tool-res.wav"`, for the audition) and whether it
  is a sound of a tool, which the audition plays at work (`often=True`).
- The sounds of the ambience (families `ambience` and `scenery`) are written into the folder `ambience/` of the set.
- `muffled=True` lets a sound go without the highs that the check asks for. It is only for what is far away or has none in
  nature: the hum of the city, the owl, the horns at sea, what sounds behind walls (the large hall, the stadium), across the
  town (whistle, train horn, sirens) or in the sky. A test names them all.
- A loop belongs to a family with `loop=True`. Its function returns one period, a whole number of tenths of a second:
  make it longer by an overlap and pass it to `synth.looped`, or build it as a circle from the start (`circles.py`),
  which needs no fade.
- Loudness, trimming the silent end, the fades of 1 ms and 5 ms, the sample rate of 48 kHz and the file format are the
  work of `render.py`, not of the function.

A second concept of a sound for a listening round goes into `effects/drafts.py`, with a letter behind the name
(`build-wire-b`). Once one of the two is chosen, the other one is deleted.

### Building blocks

|                       Module                       |                                                                                                 Content                                                                                                 |
|----------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| [`synth.py`](../tools/sounds/synth.py)             | waves with a pitch for each sample, white to brown noise, envelopes, filters that move (`shaded` for slow changes, much faster than `swept`), saturation, grains (crackle, gravel, rain), layers, loops |
| [`bodies.py`](../tools/sounds/bodies.py)           | bodies of wood, tin, steel and glass and the tongues of a music box, struck by a hammer, a stick or felt; plucked strings                                                                               |
| [`debris.py`](../tools/sounds/debris.py)           | gravel and rubble: `tumbling` stone by stone, `grinding` under pressure                                                                                                                                 |
| [`water.py`](../tools/sounds/water.py)             | bubbles, single or many: drops, a brook, a flood                                                                                                                                                        |
| [`drama.py`](../tools/sounds/drama.py)             | what the disasters share: rows of strokes, grains for each ear, a boom, the room and the end                                                                                                            |
| [`circles.py`](../tools/sounds/circles.py)         | loops without a seam: noise, slow courses and places that go round, bands that follow a gust                                                                                                            |
| [`distance.py`](../tools/sounds/distance.py)       | what is far away: the highs go, the land answers; `around` does it for a loop, whose echo goes on behind the seam                                                                                       |
| [`cries.py`](../tools/sounds/cries.py)             | calls drawn as points of time, pitch and level: birds, gulls, toy children                                                                                                                              |
| [`motion.py`](../tools/sounds/motion.py)           | what passes the ear: level, highs and pitch change with the distance                                                                                                                                    |
| [`voices.py`](../tools/sounds/voices.py)           | engines (cylinders that fire unequally, exhaust, the knock of a diesel, gears), the voices of a crowd                                                                                                   |
| [`toys.py`](../tools/sounds/toys.py)               | what the answers of the buildings share: small mouths and horns whose shape moves, whistles, air around a pitch, rows of strokes, the short end                                                         |
| [`people.py`](../tools/sounds/people.py)           | small toy figures: a `Figure` (pitch, size of the mouth, hoarseness) makes a `Call` (cheer, boo, sigh, mumble), `said` by its mouth; clapping hands                                                     |
| [`crowds.py`](../tools/sounds/crowds.py)           | the citizens together: single ones with their places, the mass of a square, applause, a wooden rattle                                                                                                   |
| [`babble.py`](../tools/sounds/babble.py)           | many people who talk at once: phrases of syllables without a word                                                                                                                                       |
| [`instruments.py`](../tools/sounds/instruments.py) | notes of the soundfont FluidR3 GM, such as its glockenspiel; `synthetic` plays the bell and the pluck of its synthesizer                                                                                |
| [`finish.py`](../tools/sounds/finish.py)           | the common room (`ROOM`, the only place with its settings), effects of pedalboard, the step down to 48 kHz                                                                                              |
| [`tools/music/synth.py`](../tools/music/synth.py)  | `noise`, `band` and instruments such as `Steam`, `Press`, `Boom`, `Transformer` and `Relay`; give them `synth.RATE` as their rate                                                                       |

`finish.finished` runs a sound through `Compressor`, `Limiter`, shelf and peak filters or `Chorus` of pedalboard. Only
its built-in effects, never an external plugin, because nobody else could make the sound again.

## Files

Everything has 48 kHz. A sound of up to 2 seconds is a WAV file with 16 bits (dithered), mono or stereo as the function
returns it. A loop or a longer sound is a stereo MP3 file with 192 kbit/s, encoded once from the unrounded samples, and
**always without a Xing header** (`-write_xing 0`): the game cuts exactly 1105 samples from the start of every MP3
effect, the delay of encoder and decoder of such a file.

A loop in MP3 has a run-in (its last 100 ms) before and a run-out (its first 100 ms) after it, and is a whole number of
tenths of a second long. The game repeats what starts at sample 1105 + 4800 and lasts
`(decoded samples - 1105 - 9600) // 4800 * 4800` samples.

A file may have 1 MB, all files of the modern set together 30 MB; `render.py` prints the total. If it gets tight, drop
variants or shorten loops before lowering the quality.

## The checks

`render.py` judges a file as the game plays it. The limits are constants of
[`checks.py`](../tools/sounds/checks.py) and [`families.py`](../tools/sounds/families.py).

|   Check   |                                                                 Limit                                                                 |
|-----------|---------------------------------------------------------------------------------------------------------------------------------------|
| length    | at most that of the family, a loop at least 20 s                                                                                      |
| loudness  | the loudest 400 ms within 1 dB of that of the family; a mono file counts on both speakers                                             |
| true peak | at most -1 dBTP                                                                                                                       |
| clicks    | first and last sample below -40 dBFS                                                                                                  |
| onset     | heard (30 dB below its peak) within 10 ms, except what comes nearer (`swells=True`)                                                   |
| one place | in a family with `mono=True` the difference of the ears lies 40 dB below what they share                                              |
| mono      | loses at most 3 dB, the range below 200 Hz too                                                                                        |
| highs     | at most 35 % of the energy above 8 kHz, and not less than -60 dB above 11.5 kHz, where the classic sounds end (except `muffled=True`) |
| loop      | the jump at the seam no larger than the steps between neighbouring samples, the level within 3 dB across it                           |
| variants  | differ by at least 1 dB in colour or course, by at most 1 dB in loudness                                                              |
| MP3       | no Xing header                                                                                                                        |
| size      | 1 MB for a file, 30 MB for the set                                                                                                    |

The loudness and lengths of the families and their reasons are in
[SOUND_DIRECTION.md](SOUND_DIRECTION.md#families); a test compares that table with `families.py`.

## The audition file

`--audition <script>` writes one MP3 file (320 kbit/s): each sound alone, after the classic one it replaces at the same
loudness; the building ones as they are heard at work: ticks while a tool is dragged and one sound when it is released, then six single clicks at the uneven pace of a hand; all of them over *village by day*; and the busiest moment that the
game allows (12 sounds at once, each as often as its pacing lets it, over the music). Effects and music have the volumes
with which the game starts (`EFFECTS_GAIN`, `MUSIC_GAIN`), and the sum of the effects is bent as the
[sound direction](SOUND_DIRECTION.md#priority-and-room) says. It fails if the busiest moment clips.

[`scenes.py`](../tools/sounds/scenes.py) mixes the ambience as the game does: the loops at the levels that a view gives them,
which step back under single sounds, and cars that pass from one ear to the other. Judge a new loop or single sound in it,
not alone.

## Shipped files and `--check`

The shipped files are in `micropolis-sounds/src/main/resources/sounds/modern/`, with a `SOURCES.md` whose table has the
columns File, Script (relative to `tools/sounds/`), Function, Author and Licence. `--check` makes every file again from
the function of its row and fails if the file has no row, the script or function is missing, or the result differs
audibly (the difference is less than 60 dB below the sound). It compares decoded samples, not bytes, because numerical
libraries differ.

Run it before an update of `numpy`, `scipy`, `numba`, `pedalboard`, ffmpeg or the soundfont is merged, and after a
change of a shared building block, such as the room.

## What was learned

- The same script gives the same files byte by byte on one computer, with compiled loops and with
  `NUMBA_DISABLE_JIT=1`. Keep `fastmath` and `parallel` of numba off, and draw random numbers outside its functions.
- Saturation at 96 kHz alone still folds overtones back at a high drive, so `synth.saturate` computes four times
  finer: a saturated tone of 5 kHz keeps everything between its harmonics below -80 dB.
- A sound that begins with noise at full strength starts with a click, hence the fade of 1 ms. MP3 smears such a start
  into one before it too: let a long sound rise over some milliseconds.
- The limiter of pedalboard adds gain and clips at 0 dB, so the loudness is set with the limiter of ffmpeg, as for the
  music.
- ffmpeg and JLayer, the decoder of the game, gave the same MP3 samples at the same places (largest difference -60 dB).
- `SoftKnee` of the game bends the effects only above 0.9 of full scale (2026-12-24). With the music on a line of its own
  the busiest moment can then pass 0 dBTP, so the game has to follow the lower limits of
  [the sound direction](SOUND_DIRECTION.md#priority-and-room), with which `audition.py` already computes.
- Judge levels as heard, not in the files: at the starting volumes the music is 8.9 dB quieter than its file, the effects
  only 1.9 dB.
- Three loops of the ambience at once stay at -32.5 LUFS or less as heard, lift the music by at most 0.4 LU and lie
  10 dB below it between 1 and 4 kHz (all 364 combinations with *village by day*, 2026-12-24).
- What lives only below 200 Hz vanishes on small speakers, so an exhaust and a thud need overtones or stones above it.

