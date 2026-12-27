# Composing and rendering the music

The background music is written as Python scripts and rendered to MP3 files. How the music should
sound is decided in [MUSIC_DIRECTION.md](MUSIC_DIRECTION.md). All planned
pieces are composed; what is left to do is in [milestone 13](https://github.com/dheid/micropolis/milestone/13). The
scripts in [`tools/music/`](../tools/music) are the starting point for another piece.

```text
                         ┌→  Ardour with FluidR3 GM (INSTRUMENTS)  ─┐
pieces/<piece>.py  →  MIDI file                                     ├→  loudness, MP3  →  checks
                         └→  our own synthesizer (MIX)             ─┘
```

A piece with `INSTRUMENTS` is played by Ardour, one with a `MIX` by
[our own synthesizer](#pieces-with-digital-sounds). MIDI is only a step on the way; the game never plays it.

**The script of every shipped piece and sound stays in the repository** (maintainer decision), so that each can be made
again and changed later. An audio file without its script is not committed.

## Setup

On Ubuntu 26.04, where this was tried with Ardour 9.0.0:

```bash
sudo apt install ardour ardour-lv2-plugins fluidsynth fluid-soundfont-gm ffmpeg
```

On macOS `brew install ffmpeg fluid-synth` installs the programs, and
[`tools/prepare-offline.sh`](../CONTRIBUTING.md#working-offline) puts the soundfont into `~/Library/Audio/Sounds/Banks/`,
because nobody can write to `/usr/share` there. That is enough for every piece with a `MIX`; only a piece with
`INSTRUMENTS` (`metropolis-night`) needs Ardour, which Homebrew does not have.

The Python packages come with [uv](PYTHON.md#commands). Neither a display nor a sound card is needed. The soundfont is FluidR3 GM for all pieces (maintainer decision, chosen by
ear); its licence is in [`tools/music/SOURCES.md`](../tools/music/SOURCES.md).

## Commands

```bash
uv run python tools/music/render.py metropolis-night          # about 30 seconds, with a MIX about 40 seconds
uv run python tools/music/render.py village-day --tracks      # also keeps the sound of each part
uv run python tools/music/transition.py start metropolis-night
uv run python tools/music/effects.py                          # no stroke may sound like an effect of the game
uv run pytest                                                 # docs/PYTHON.md
```

`render.py` writes the MIDI file, a WAV file with 24 bits and the MP3 file (192 kbit/s, 48 kHz) to
`tools/music/out/<piece>/`, which git ignores. CI renders nothing, because it has neither Ardour nor the soundfont.

**Do not play a piece a second time to measure it**, because this doubles the time. The report of `render.py` already
names the level of each part and, for each section, the shares of the parts in the range of the melodies (350 to 2500 Hz):
a lead, or two that play together, with 61 % is 2 dB above the rest. For any other measurement render with `--tracks` and
read `out/<piece>/tracks/<part>.npy` with `np.load(file, mmap_mode="r")`: stereo at 48 kHz, as the part is in the mix, and
aligned with the MP3 file. The tracks of a piece take up to 2 GB; the next render replaces or removes them.

`transition.py` needs both pieces rendered and writes `out/transitions/<first>-to-<second>.mp3`: the last 40 seconds of
the first, and the second one fading in with equal power over its last 8 seconds, as the player of the game does it
([#157](https://github.com/dheid/micropolis/issues/157)). The first is not faded, so that its ending and its reverb ring
out in full. With `--at 60` a game begins after 60 seconds of the first piece, which is the start music then: it fades out
within 4 seconds while the second one fades in.

**192 kbit/s** is a maintainer decision (2026-12-24), because the music is most of the download: at 320 kbit/s it had 430 MB.
`test_music_sources.py` fails for a shipped file with another bit rate. To change it, change `BIT_RATE` in `render.py` and
render the pieces again; an MP3 file made from another one loses quality twice. A piece with a `MIX` comes out the same, but
Ardour plays `metropolis-night` differently each time, so encode the WAV file of the approved render instead, if it still
exists.

## The checks

`render.py` fails, and names why, unless:

- the piece lasts 4:00 to 5:00 minutes (a script can name other limits: `SECONDS = (150, 210)`);
- there is no silence longer than 2 seconds inside, and the last 0.2 seconds are silent, so that the reverb has rung out;
- no 8 bars are heard more than three times (the first time and two returns). This compares the notes of all parts as the
  script wrote them, so another instrument or one other note makes a variation;
- the loudness is −17 LUFS ± 1 and the true peak at most −1 dBTP;
- no more than 3 dB are lost in mono, in the whole mix and in the range below 200 Hz;
- no instrument is missing or wrong (pieces of Ardour only, see [What Ardour needs](#what-ardour-needs)).

It also reports, without failing: the loudness and the notes of the first and last 8 seconds, in which another piece is
heard too, the share of energy between 1 and 4 kHz (where the sound effects lie) and above 4 kHz of the mix and of each
section ([limits](MUSIC_DIRECTION.md#rules-for-game-music)), and for each part the share above 4 kHz and the level of its
loudest section. The parts of an Ardour piece are measured as FluidSynth alone plays them, without the mix, those of a
piece with a `MIX` after their effects but before the reverb and the compressor, so their levels are for comparing them
with each other.

**Short signals** set `SIGNAL = True` in their script: they are written as `out/<piece>/<piece>.wav` (48 kHz, 16 bit)
without the silence before the first note, and have no limits of length or repetition.

## The music in the game

Each file under `/music/` of the module `micropolis-music` ([why it has its own](BUILD.md#the-music-and-sounds-modules)) has a row in the `SOURCES.md` of that folder, with the file in the first
cell and the name of its script (such as `metropolis_night.py`) in another one. `test_music_sources.py` checks this, and that
the script is in `tools/music/pieces/`.

The game plays the files through `MusicOutput` of the foundation. On the desktop `StreamingMusicOutput` streams MP3 of
48 kHz with JLayer on a thread of its own, decodes 8 seconds ahead (so it knows when the end of a piece comes), mixes in
floating point and writes 24 bits where the device takes them. A piece ends as it was made; one that
starts before that fades in under it. Only a caller fades a piece out. `SoftKnee` bends what two pieces add up to above -0.9 dBFS, which one piece of
-1 dBTP never reaches, so their sum cannot clip.

### The tags of the files

A music player shows the title of the piece, its genre, key, tempo and place on the album, and in the subtitle and the
comment the scene it belongs to: the size of the city and the time of day, the season, the disaster or the mode ("Metropolis
at night"). The picture of the album is a square of a screenshot of the website. `tags.py` takes all of it from `SOURCES.md`,
the tables of [MUSIC_DIRECTION.md](MUSIC_DIRECTION.md#the-pieces) and the name of the file. `render.py` writes the tags of a
new render. After a change of these sources, or a new row in them, write them again, which takes a second and renders nothing;
`test_tags.py` fails until then:

```bash
uv run python tools/music/tags.py
```

### Which piece plays

`MusicSelection` of the client chooses the next piece and `MusicDirector` asks it when a piece ends. A file is named
`<class>-<phase>.mp3` (a second piece `<class>-<phase>-2.mp3`), with the classes `village`, `town`, `city`, `capital`,
`metropolis` and `megalopolis` and the phases `dawn`, `day`, `dusk` and `night`; a missing piece is left out.

The `season-…` pieces are there, but wait for [#276](https://github.com/dheid/micropolis/issues/276), which will play them.

A piece rings out, and after a pause of 8 seconds another one fades in (maintainer decision of 2026-12-24, because silences of 1
to 5 minutes sounded as if the music had ended, and no pause at all was not wanted either). Only when the program has
nothing but the piece that has just played does it come back after 3 to 5 minutes of silence, so that it does not sound
like a loop. Two pieces overlap only when a game begins during the start music, when the player changes the music or when
a [disaster](#the-music-of-the-disasters) strikes.

`classic-1.mp3`, `classic-2.mp3` and `classic-3.mp3` are the music of the classic mode. They play in turn in this order,
with the same transitions, and follow neither the class of the city nor the time of day. What plays
(`Soundtrack`) depends on three settings:

|            Setting             | At first |                                  Effect                                  |
|--------------------------------|----------|--------------------------------------------------------------------------|
| Music                          | on       | Off: no music at all, the start music included; the two below are locked |
| Music in the Classic Mode      | off      | Off: a classic city is silent; on: the classic pieces play there         |
| Music Style in the Modern Mode | Modern   | Classic: the classic pieces play in the modern mode instead of its own   |

The Options menu has the two switches under the same names and with the same meaning, whatever the mode of the city. A
change of a setting or of the mode of the running city fades out a piece that no longer belongs there and begins the
right music at once; another city lets the piece finish first. Without any of the three files, the music that needs them
is a silence without a timer.

`start.mp3` plays while the start dialog is open, whatever mode the player prefers, with a fade-in of only 3 seconds so
that its opening is heard, and again after 3 to 5 minutes of silence. When a game begins in the dialog, by founding,
continuing or loading a city, with a sample city, a scenario or a lesson, the start music fades out within 4 seconds and
the city's music fades in over 8 seconds at the same time; a city without fitting music is silent then. During the
silence the city's music begins at once too. Without the file the dialog is silent and the city's music begins with the
game, faded in over 20 seconds, as after a start that continues the last city without the dialog.

While the player has paused the game, the music plays at half its level. A city that was saved paused does not count
until it has run (`PlayerPause`), so that the music is heard in full when a game begins.

It goes down by 8 dB for a moment while a population milestone or the end of a scenario plays its
[musical signal](SOUND_DIRECTION.md#the-musical-signals), but never stops.

### The music of the disasters

A disaster is the only thing in the city that cuts off a piece (maintainer decision, [#1488](https://github.com/dheid/micropolis/issues/1488)),
because music that begins minutes later would mean nothing. `DisasterMusic` hears of it from the message that also tells
the player, and `CityDanger` reads from the city whether it goes on; the engine knows nothing about music.

|          Disaster          |          File          |                  It is over when                  |
|----------------------------|------------------------|---------------------------------------------------|
| Fire, meltdown             | `disaster-fire.mp3`    | no tile of the map burns                          |
| Earthquake                 | `disaster-nature.mp3`  | no tile burns, because the shaking takes a moment |
| Flood                      | `disaster-nature.mp3`  | the water stops rising (`Disasters.floodCnt`)     |
| Tornado                    | `disaster-nature.mp3`  | it has left the map                               |
| Monster                    | `disaster-monster.mp3` | it has left the map                               |
| Airplane crash, other ones | none                   |                                                   |

- **Beginning**: what plays fades out within 4 seconds, the start music too, while the piece fades in over the same 4
  seconds. In a silence between two pieces it begins at once.
- **End**: when the danger is over, but 45 seconds after the beginning at the earliest, the piece fades out within 8
  seconds. After the usual 8 seconds of silence the program goes on, with another piece than the one cut off if there is
  one.
- A disaster that outlasts its piece goes on in silence. One that strikes during another does not change the piece, but
  the danger is over only when both are.
- After a piece, no other one begins for 5 minutes, in another city neither, so that many small fires are no constant
  alarm. The music of the city plays on through a disaster in this time.
- **Only in the modern mode with the modern music style**, scenarios included. When the player changes one of the two or
  switches the music off, or when another city is shown, the piece fades out within 2 seconds and the right music
  begins at once. Without the file the program just goes on.
- **While the simulation is halted**, by a pause or because nobody watches, no danger ends: the 45 seconds stand still,
  and a piece that rings out in a pause is followed by silence until the game goes on and the danger is over.
- There is a timer only during a disaster while the game runs: one after 45 seconds, then one each second.

## The files

- [`score.py`](../tools/music/score.py): chords, melodies as text, swing, small deviations, motifs and the MIDI file.
- [`synth.py`](../tools/music/synth.py): the digital instruments, from the synthesizer tone to the hi-hat.
- [`fm.py`](../tools/music/fm.py): the FM voices of a sound card of the 1990s, for the pieces of the classic mode, which play
  them next to the soundfont.
- [`studio.py`](../tools/music/studio.py): plays and mixes a piece with a `MIX`: echoes, chorus, reverb, compressor.
- [`filters.py`](../tools/music/filters.py): filters long sounds in blocks.
- [`palette.py`](../tools/music/palette.py): the sounds that the pieces of the city share.
- [`arrange.py`](../tools/music/arrange.py): the players of these pieces: chords, gears, bass, drums, timpani,
  swells and motors, the figures that run through a disaster piece.
- [`bending.py`](../tools/music/bending.py): players of the soundfont who bend their notes, the saxophone and the fretless
  bass, for the pieces of the classic mode.
- [`tags.py`](../tools/music/tags.py): the [tags](#the-tags-of-the-files) of the MP3 files.
- [`effects.py`](../tools/music/effects.py): compares the strokes of the palette with the sound effects of the game
  ([rule](MUSIC_DIRECTION.md#machines)).
- [`programs.py`](../tools/music/programs.py): starts Ardour, FluidSynth and ffmpeg; the tests replace it.
- [`pieces/`](../tools/music/pieces): one script per piece with its form, melodies, parts and instruments. The name of the
  file is the name of the piece.
  - `metropolis_night.py`: approved by the maintainer, the reference for the big city.
  - `start.py`: *Skyline*, approved by the maintainer, the start music, with a `MIX` of digital and acoustic sounds.
  - `village_day.py`: *Blueprint*, approved by the maintainer, the reference for the sound of the city's pieces.
  - `village_day_2.py`: *Mast to Mast*, approved by the maintainer.
  - `village_dawn.py`: *Cold Start*, accepted unheard, an organ prelude without a beat.
  - `village_dusk.py`: *Off-Peak*, accepted unheard, dub played by the soundfont alone.
  - `village_night.py`: *Low Voltage*, approved by the maintainer, a nocturne played by the soundfont alone.
  - `village_night_2.py`: *Standing Order*, approved by the maintainer, calm mallet minimalism played by the soundfont alone.
  - `town_dawn.py`: *Shutters Up*, accepted unheard, choral minimalism played by the soundfont alone.
  - `town_day.py`: *Open for Business*, approved by the maintainer, soul jazz and funk played by the soundfont alone.
  - `town_dusk.py`: *Neon Permit*, accepted unheard, synthwave with digital sounds alone.
  - `town_night.py`: *Night Line*, approved by the maintainer, a late piano trio played by the soundfont alone.
  - `city_dawn.py`: *Passing Loop*, accepted unheard, two pianos and a contrabass without a beat.
  - `city_day.py`: *Green Wave*, approved by the maintainer, electro swing.
  - `city_dusk.py`: *Outbound*, accepted unheard, warm deep house over a bass that hardly ever stops.
  - `city_night.py`: *One Window Left*, approved by the maintainer, calm trip-hop.
  - `capital_dawn.py`: *Sight Lines*, accepted unheard, an impressionist orchestra played by the soundfont alone.
  - `capital_day.py`: *Ribbon Cutting*, accepted unheard, a brass band on parade that plays on top of a machine.
  - `capital_dusk.py`: *Quorum*, accepted unheard, warm big band swing whose sections answer the piano.
  - `capital_night.py`: *Alternate Side*, accepted unheard, a slow chamber tango without drums, with strings like brooms.
  - `metropolis_dawn.py`: *East Elevation*, accepted unheard, bell ambient without a beat, with digital sounds alone.
  - `metropolis_day.py`: *Forty Floors*, approved by the maintainer, a driving beat under horns.
  - `metropolis_dusk.py`: *Air Rights*, accepted unheard, boom bap whose melody leaves room for a fretless bass.
  - `megalopolis_dawn.py`: *Grid Reference*, accepted unheard, choir and orchestra without a beat, whose short notes are the lamps of a grid.
  - `megalopolis_day.py`: *Grade Separation*, accepted unheard, orchestral breakbeat over three gears of mallets that meet every few bars.
  - `megalopolis_dusk.py`: *Flywheel*, accepted unheard, afrobeat whose parts drop a gear one after the other.
  - `megalopolis_night.py`: *Last Mile*, approved by the maintainer, a quiet storm for alto saxophone and electric piano, whose lines begin high and sink.
  - `season_spring.py`: *Catch Basin*, accepted unheard, Latin jazz whose runs grow by one note each time.
  - `season_spring_night.py`: *Leak Detection*, accepted unheard, mallets and a choir without a beat, with the melodies of *Catch Basin*.
  - `season_summer.py`: *Cross Ventilation*, accepted unheard, Philadelphia soul, long lines over an electric piano that turns like a fan.
  - `season_summer_night.py`: *Heat Island*, accepted unheard, a slow bossa nova with the melodies of *Cross Ventilation*.
  - `season_autumn.py`: *Low Adhesion*, accepted unheard, gospel blues for a day in autumn, whose bass goes down a step in every bar.
  - `season_autumn_night.py`: *Runoff*, accepted unheard, cello and piano alone, with the melodies of the day in autumn under a rain that gets thinner.
  - `season_winter.py`: *Frost Heave*, accepted unheard, glitch electronica for a day in winter, two quick notes, a gap and a third one over a beat that stumbles on the ice.
  - `season_winter_night.py`: *Snow Load*, accepted unheard, a choir with a few strings over the hum of a transformer, which fills the gaps of the day in winter.
  - `disaster_fire.py`: *Response Time*, approved by the maintainer, an action thriller for a fire, over a figure of sixteenths that never stops.
  - `disaster_nature.py`: *Return Period*, approved by the maintainer, an orchestral storm for flood, tornado and earthquake, galloping triplets under a wind of semitones.
  - `disaster_monster.py`: *Nonconforming Use*, approved by the maintainer, a trampling march for a monster, one harsh chord with accents where nobody waits for them.
  - `classic_1.py`: *Floor Plan*, approved by the maintainer, smooth jazz and fusion for the classic mode.
  - `classic_2.py`: *Zoning Meeting*, approved by the maintainer, dry funk and synth pop for the classic mode.
  - `classic_3.py`: *Tracing Paper*, approved by the maintainer, lounge for the classic mode.
- [`leitmotif_sketches.py`](../tools/music/leitmotif_sketches.py): the disguises of the leitmotif as short phrases for
  piano, written to `out/leitmotif/` with FluidSynth alone.
- [`session.lua`](../tools/music/session.lua) and [`session.py`](../tools/music/session.py): build the Ardour session, with
  one track per part, a gentle equalizer and one reverb for all.
- [`checks.py`](../tools/music/checks.py): the measurements and their limits.
- [`render.py`](../tools/music/render.py): the whole way from the script to the checked file.
- [`measure.py`](../tools/music/measure.py): loudness, peak, mono loss and spectrum of a file, which the
  [sound effects](SOUNDS.md) measure too.
- [`transition.py`](../tools/music/transition.py): the preview of a transition.

## Motifs

A motif is a melody text in whole bars, so `Score.line()` plays what these functions of `score.py` return. A key is `"G"`
for G major or `"Em"` for E minor (natural).

```python
MOTIF = "G4 .5 A4 .5 B4 1 D5 2"
step(MOTIF, 1, "G")    # one step higher:  A4 B4 C5 E5
invert(MOTIF, "G")     # upside down:      G4 F#4 E4 C4
backwards(MOTIF)       # last note first:  D5 B4 A4 G4
stretch(MOTIF, 2)      # twice as long:    G4 1 A4 1 B4 2|D5 4
score.line("clarinet", bar, octaves(MOTIF, -1), 60)  # an octave lower, given to another voice
```

`stretch` refuses a factor that puts a note across a bar line, because the text has no ties.

## Writing a piece

- **Start from the newest piece with a `MIX`** and keep its structure: form and melodies at the top, patterns as data, the
  sounds of [`palette.py`](../tools/music/palette.py) and the players of [`arrange.py`](../tools/music/arrange.py).
- **Balance the instruments by measuring.** Those of the soundfont differ in loudness by up to 20 dB. Measure each part
  alone in its loudest section, then set the volumes in `INSTRUMENTS`; a `MIX` does this with the level of the track.
- **Measure single keys of an instrument, too**, because the samples of the soundfont are uneven: D#4 to F#4 of the piano and E4 to
  F#4 of the vibraphone are about 4 dB softer than their neighbors (`Score.strike_harder()` evens them out), the vibraphone
  loses 8 dB more from G5 on, and the contrabass is thin from C#3 on and silent above A3.
- **Let the accompaniment leave out a tone a semitone below a long melody note**, because the two would rub
  (`Harmony` in `score.py`).
- **Avoid piercing samples, and strike the others softly.** The energy of the muted trumpet above 4 kHz grows from 0.8 % at
  the velocity 64 to 20 % at 90. The measured instruments are in
  [MUSIC_DIRECTION.md](MUSIC_DIRECTION.md#instruments).
- **Written-out solos need rests, swing and approach notes**, or they sound like an exercise.
- **Look for clashes in the notes before the first render**: semitones and minor ninths held for 0.3 beats or more, between all
  parts. Most come from a ninth chord under a part that holds the root, or from notes that ring over a bar line. Two parts that hold
  the same chord need the same lowest note (`bottom`), or their voicings rub.
- **Compare the intervals of a new melody with the approved pieces** before the render, because solos fall into the same licks;
  more than five in a row are too close.
- **Look for strokes that sound alone in a rest**: there even a very soft xylophone or marimba is like a click of the game.
- **Take loudness from the arrangement**: when players enter and leave one after another, the 5 to 8 dB between sections come
  nearly by themselves, and `gains` only lifts or lowers the opening and the end. In an end of short single strokes look for
  near-silence, because the check allows holes of up to 2 seconds.
- **Run `test_variety.py` before you change a row** of the tables in [MUSIC_DIRECTION.md](MUSIC_DIRECTION.md), because few tempos
  are free between the neighbors, and the basses and the piano are close to their limits.

## Pieces with digital sounds

Ardour plays the soundfont, which has no modern synthesizer. A piece that needs one defines `MIX` instead of
`INSTRUMENTS`: one `Track` for each part with a sound of `synth.py` or an `Instrument` of the soundfont, which
FluidSynth then plays. `render.py` mixes it with numpy in `studio.py`; loudness, encoding, checks and `SOURCES.md` are
the same as for Ardour. Only the comparison with FluidSynth is missing, because there is no second program to compare.
A piece with digital sounds alone needs neither Ardour nor the soundfont, only ffmpeg.

```python
MIX = Mix(
    tracks={
        "kick": Track(Kick(), -20.5),
        "bass": Track(Timbre(cutoff=420, sweep=4, body=1.1), -21, duck=0.5, width=0.2),
        "piano": Track(Instrument("piano", 0, 100, 64), -26.5, room=0.12),
    },
    gains=((0, -1), (10, -2.5)),  # dB from a bar on, with straight lines between
)
```

- **The level of a track** is what `studio.loud()` measures where the part plays, weighted roughly as the ear does. So a
  changed sound keeps its place in the mix, and the volume of an `Instrument` does not matter, only its velocities do.
- **That level is an average over the bars where the part plays**, so a rare part is as loud as a constant one, and softer notes in one
  section make the same part louder in the others. An instrument that both leads and accompanies needs two tracks.
- **Measure a lead only while it has notes**, or rests and long notes distort the result.
- **The electric piano and the vibraphone of the soundfont have almost no overtones**, however hard they are struck below 65. A quiet FM
  partial ([`fm.py`](../tools/music/fm.py)) 5 to 12 dB below them makes them audible on small speakers.
- **`duck`** lets a track make way for the kick, **`opening`** moves the filter of a tone over the bars, **`gains`** moves
  the whole mix.
- **Everything is data**, so the fingerprint of an approved piece in
  [`approved_pieces.txt`](../tools/tests/approved_pieces.txt) covers the notes of all parts and every setting. The code of
  the sounds and effects is not in it: `test_synth.py` and `test_studio.py` compare their levels within 0.2 dB, so a
  change that keeps these levels passes. Listen to the pieces with a `MIX` again after changing that code.
- **Every noise has a fixed seed**, so a piece always sounds the same.
- **Long sounds are filtered in blocks** ([`filters.py`](../tools/music/filters.py)), because six tracks at once are four
  times as fast this way. The pieces with a `MIX` approved on 2026-12-23 were rendered without blocks: a new render differs from
  them by less than −180 dB, which nobody hears, but is not the same file.
- **Filter hats, claps and cymbals** (`highest` of a digital sound, `high` of the track of a sampled one) instead of turning them down, to stay below the limit above 4 kHz.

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
Ardour. Good renders differ by at most 2 dB, one with a silent part by more than 20 dB; more than
4 dB fails.
