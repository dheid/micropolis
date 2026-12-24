# Music direction

How the music of the modern mode sounds, so that all pieces belong to one game; the three pieces of the classic mode have
[a section of their own](#the-classic-mode). Read it before composing or reviewing a
piece. How a piece is written, rendered and checked is in [MUSIC.md](MUSIC.md); the look it accompanies is in
[ART_DIRECTION.md](ART_DIRECTION.md).

**In one sentence**: every piece has a genre and an ensemble of its own, and all of them belong to one city: optimistic,
clever, with a wink, a melody one remembers and nothing that disturbs hours of thinking.

**What was heard and what was not.** The maintainer approved every piece that the tables call approved, the soundfont and the
leitmotif with its disguises by ear, and chose the genres of these pieces from sketches, after three pieces in a row had the same
genre and nearly the same instruments. The pieces marked `accepted unheard` were accepted by the maintainer on 2026-12-24
before hearing them, and nobody has judged them by ear: their notes were reviewed and their sound was only measured.
Four of them were rejected when the maintainer heard them on the same day and were composed anew. The new ones are approved by ear.
Keys, tempos, players, ideas and limits come from measuring and from reasoning too. The playtest
([#1485](https://github.com/dheid/micropolis/issues/1485)) decides about these pieces and corrects the rest.

## Character

- **Variety** (maintainer decision): a listener can tell two pieces apart after five seconds. What holds the music together
  is the [leitmotif](#leitmotif), the [harmony at both ends](#keys-and-transitions), the loudness, the optimistic mood of
  the city and its humour, not a shared set of instruments. The numbers are in [Variety](#variety).
- **No guitars and no country idyll** (maintainer decision), because they do not suit a city of coal power, nuclear power
  and zoning. This means every guitar, as player, sample or imitation, and pastoral tunes on flute or clarinet, pizzicato
  and folk. Where a genre usually has a guitar, clavinet, organ or percussion takes its part. Even the village is the beginning of a city, with roads, power lines and a power plant.
- **The references** are [`metropolis_night.py`](../tools/music/pieces/metropolis_night.py) for the calm and
  [`start.py`](../tools/music/pieces/start.py) for the drive, whose muted guitar in the background is no precedent, and
  [`village_day.py`](../tools/music/pieces/village_day.py) for downtempo electronica. The approved pieces stay as
  they are and are no model for the instruments of another piece.
- **Nights are calm** (maintainer decision of 2026-12-23, for the pieces after *Night Line*): a night piece may be a little
  calmer than the ones before it. Fewer notes and players, longer rests, softer strokes and a beat that stays in the background, if
  there is one; loudness changes slowly, and the highest point is a warmer sound rather than a louder one.
- **Calm does not mean sleepy.** An earlier draft was rejected as too slow and too boring. A day piece has a groove, a
  melody one can hum after the second time, and something new every 8 bars.
- The mood is that of a classic city simulation on a computer: curious, a bit technical, optimistic. Thoughtful chords
  are a colour, not the tone of a day piece. Never childish, hectic or grand, except when [disaster](#the-music-of-the-disasters) strikes.
- Models are for the mood, never for notes: no melody, chord sequence, arrangement or title is copied.
- Each piece is a composition of its own with a development, not a background pattern. Its **idea** in the
  [table](#the-pieces) is what distinguishes it; a listener should be able to guess it.

## The classic mode

The three pieces of the classic mode ([#1482](https://github.com/dheid/micropolis/issues/1482)) have a style of their own,
which holds only there (maintainer decision of 2026-12-23). Three sketches in the style of a home computer, a march, a swing
and a dreamy lilt, were rejected as too funny and too playful.

- **In one sentence**: an eclectic, urban soundtrack for the office and the drawing board, focused and optimistic, with
  a dry wink.
- **The three pieces**, chosen by ear from sketches on 2026-12-23: `classic-1` is smooth jazz and fusion (D major, 100 BPM,
  the alto saxophone in front, answered by the electric piano), `classic-2` dry funk that opens into synth pop (A minor to C
  major, 108 BPM, an FM lead answered by the saxophone, slap bass) and `classic-3` lounge with a minimal side (G major, 88 BPM, a
  vibraphone over a piano figure that grows note by note, the saxophone as a guest).
- **Genres**: above all smooth jazz and fusion, light funk, synth pop as from a MIDI file, and lounge or elevator music; now
  and then an ambient or minimal moment, an excursion to electronic music or to an orchestral arrangement.
- **Mood**: progress, planning, something grows. Jazzy chords and dry grooves keep it sober and relaxed: never solemn as for
  a war or a fantasy, never funny, cute or childish. It has the flavor of a PC of the 1990s and still suits hours of work.
- **Instruments**: winds, above all the saxophone, smooth or with a cheeky accent; electric piano, FM keys, synthesizer pads,
  now and then a piano; a fretless bass or one close to slap; tight MIDI drum kits, hi-hats and light percussion,
  dry rather than massive. No guitars here either.
- **The saxophone of the soundfont** is the alto between A♭3 and C♯5, measured as the most even one; the tenor jumps from dark to
  bright between neighboring notes. Up to velocity 64 only its level changes, not its tone. Every struck note has the same attack, so
  neighboring notes are slurred by pitch bend.
- **Mix**: tidy, with the weight in the middle, little below 60 Hz and little in the highest range, so that clicks and
  messages stay clear.
- **Groove**: mostly a medium tempo, an even, rolling motion with a slight pull forward that suits zoning and drawing roads,
  never hectic.
- **Melody and harmony**: short motifs one recognizes, call and response instead of long dramatic arcs; sevenths, ninths and small
  syncopations; small turns and changes of instrument, so that a theme does not sink into the background.
- **It stands being heard often**: nothing in it tires when the three pieces come round for hours. They still play from their
  beginning to their end, without a loop.

The rules for game music, those for the first and last 8 seconds, the home keys, the limits and the [leitmotif](#leitmotif) hold here too; the genres, the tables and the variety rules of
the modern mode do not. The pieces are original: the style is a mood, and no melody, progression, arrangement or sound of the
soundtrack of a commercial city simulation is taken over or imitated closely.

## Rules for game music

1. **A beginning and an end, no loop.** A piece plays once in full. It begins quietly and ends calmly, and its reverb rings
   out.
2. **It does not tire.** No 8 bars return unchanged more than twice: change the melody, an accompanying voice or the
   instrument. One passage of at least 8 bars breathes: few players and no beat. No hook that nags.
3. **It leaves room for sound effects** between 1 and 4 kHz: first by the arrangement, only then by a filter.
4. **It is heard on small speakers**: leads and chords need overtones, because those speakers play little below 200 Hz.
5. **It leaves headroom** and is never mastered for loudness.
6. **It holds in mono**: melody and bass do not vanish on a phone.
7. **It is never mistaken for the game** ([machines](#machines)).

`render.py` enforces the limits of [MUSIC.md](MUSIC.md#the-checks). These come on top; it reports the values, and the
composer compares them:

|                                    |      Limit       | Metropolis by night | Start music |
|------------------------------------|------------------|---------------------|-------------|
| Energy 1–4 kHz, whole piece        | at most 20 %     | 14.9 %              | 8.8 %       |
| Energy 1–4 kHz, whole piece by day | at least 6 %     |                     |             |
| Energy 1–4 kHz, any section        | at most 36 %     | 31.9 %              | 12.0 %      |
| Energy above 4 kHz, whole piece    | at most 1.5 %    | 0.5 %               | 1.5 %       |
| Energy above 4 kHz, any section    | at most 2.5 %    | 0.7 %               | 1.8 %       |
| First 8 seconds                    | at most −20 LUFS | −22.2               | exempt      |
| Last 8 seconds                     | at most −23 LUFS | −23.8               | −28.7       |
| Loudest above quietest section     | 5 to 8 dB        | 6.0 dB              | 5.8 dB      |
| Loss in mono, whole mix            | at most 1.5 dB   | 0.2 dB              | 0.6 dB      |

## Leitmotif

The motif is the four rising notes **G A B D**, the steps 1, 2, 3 and 5 of a major key. It lets the pieces belong together
without the player being able to say why. **It runs through every piece of the game** (maintainer decision of 2026-12-23), so
these rules hold for the three pieces of the classic mode too, although
[#1482](https://github.com/dheid/micropolis/issues/1482) left it out there.

- It appears **two to four times** in a piece and **at most once in the foreground**; in a disaster piece once at most,
  and bright again in the last bars. It is not the melody: each piece has one of its own. Only [the start music](#the-start-music)
  states it openly, as its hook.
- Between two appearances lie at least 16 bars, and the same disguise is used at most twice in a piece.
- In D major it is D E F# A. In a minor key it takes the notes of the relative major, as in *Metropolis by night*: G A B D
  in E minor, C D E G in A minor. The disaster pieces alone use the steps 1, 2, 3 and 5 of the minor key.
- The docstring of each script names the bars and the disguise of every appearance.
- The sound effects tell it too: the news and the [musical signals](SOUND_DIRECTION.md#the-musical-signals), over whatever piece
  is playing.
- *Metropolis by night* opens its theme with the plain motif more often than this. It is approved and no precedent.

The disguises, approved by the maintainer by ear on 2026-12-23.
[`leitmotif_sketches.py`](../tools/music/leitmotif_sketches.py) plays them on the piano, in this order after the plain motif:

| No. |                                       Disguise                                       |               Where it belongs                |
|-----|--------------------------------------------------------------------------------------|-----------------------------------------------|
| 1   | In the bass in even half notes, under another melody                                 | second time of a theme                        |
| 2   | In a middle voice, one note in each bar                                              | strings, horn or pad, under a theme or a solo |
| 3   | Syncopated over other chords, where it is their seventh, root, ninth and eleventh    | groove, first bars of a solo                  |
| 4   | First notes of a longer line in quick eighths that does not rest on them             | solo, or the way into a new section           |
| 5   | Top notes of broken chords, one in each half bar                                     | piano, gears or arpeggio                      |
| 6   | Backwards and slowly, D B A G                                                        | close of a section, coda                      |
| 7   | In minor, low and short, G major at the end                                          | disaster pieces only                          |
| 8   | Divided: two notes low, two as a bell two octaves higher, in the rests of the melody | quiet passage, night                          |

## Keys and transitions

A piece is not faded at its end. The next one follows after a short pause ([MUSIC.md](MUSIC.md)), but both are heard at
once when a game begins during the start music, the player changes the music or a disaster strikes, so all pieces meet in
one harmony:

- **The first 8 and the last 8 seconds use only the notes G A B D E.** No two of them are a semitone or a tritone apart, so
  any ending agrees with any beginning. (*Metropolis by night* adds the ninth F# of its first chord.)
- The start music begins when nothing else plays, so only its end follows these rules. When a game begins earlier, it fades
  out within 4 seconds wherever it is, while the city's piece fades in over 8.
- In these seconds there are no drums and no note below G2, so that two basses do not blur. The disaster pieces
  have [another beginning](#the-music-of-the-disasters).
- **Home keys** are only G major, E minor, D major and A minor, because their tonic chord can be played with these notes:
  G as G B D, E minor as E G B D, D as D A B E without its third, A minor as A E G D without its third.
- Between the two ends a piece is free. Its middle part goes to the second key of the table, which gives it a colour of its
  own, and returns.
- The last chord is the tonic (in E minor also G major, as in *Metropolis by night*), struck once and held.

The limits of the first and last 8 seconds are checked by measurement. No preview of the transitions is rendered for the
approval of a piece (maintainer decision of 2026-12-23); `transition.py` is there for a suspected problem.

## Variety

These rules hold for the [table of the pieces](#the-pieces). Neighbours are pieces that can follow each other: the next time
of day, the next class, two pieces of the same class and time, the next season and its night. The approved pieces count,
but are not changed for a rule. The limits of the players (from strings and piano down) do not count the disaster pieces, which
take what has a hard attack.

|                                            Rule                                             | Limit |
|---------------------------------------------------------------------------------------------|-------|
| Pieces with the same genre                                                                  | 1     |
| Pieces of the same style (the word before the colon), never two neighbours                  | 4     |
| Pieces with the same first lead, never two neighbours                                       | 3     |
| Players that two neighbours share                                                           | 2     |
| Neighbours with the same bass and the same drums                                            | 0     |
| Pieces with strings or piano, each                                                          | 10    |
| Pieces with the same bass (synthesizer, acoustic, finger, slap, fretless, contrabass, tuba) | 7     |
| Pieces with the same drums (one of the kits, brushes, percussion, drum machine, timpani)    | 5     |
| Pieces with vibraphone                                                                      | 6     |
| Pieces with pad                                                                             | 5     |
| Pieces with FM piano                                                                        | 3     |
| Pieces with glass, and with bell, each                                                      | 2     |

- **Nothing is there by default.** Pad, FM piano, glass, bell and vibraphone play only where the table names them.
- **Bass and drums belong to the genre** and change with it, or are left out.
- **The first five seconds** already have an instrument that belongs to the genre, though the beat enters later.
- [`palette.py`](../tools/music/palette.py) is for the electronic pieces only.
- [`test_variety.py`](../tools/tests/test_variety.py) checks the limits, the keys and the tempos in the tables of this file.

## Form

All pieces are in 4/4 and last 4 to 5 minutes; the start music lasts 2:30 to 3:00 minutes (`SECONDS = (150, 180)`) and a
disaster piece 2 to 3 (`SECONDS = (120, 180)`).

|        Part        | Bars  |                                                        What happens                                                        |
|--------------------|-------|----------------------------------------------------------------------------------------------------------------------------|
| Beginning          | 4–8   | one to four soft sounds, no beat                                                                                           |
| Theme              | 16    | 8 bars and their varied repeat; beat and bass enter                                                                        |
| Contrast           | 8     | what the genre offers: gears, a riff, a break, a walk                                                                      |
| Theme, second time | 16    | another lead and another bass; from the town on the solo stands here or after it, 16–24                                    |
| Middle part        | 8–16  | second key, new melody, another lead, another beat                                                                         |
| Quiet passage      | 8–16  | one to three players, no drums, no bass pattern                                                                            |
| Theme, last        | 16–20 | with a second voice, the fullest passage                                                                                   |
| Ending             | 8–12  | players leave one after the other, no drums in the last 4 bars, slower: the last bar has about three quarters of the tempo |

- Order and lengths may change with the idea of the piece, the bars of the table below by up to 8. A piece whose form is
  heard through at once needs a surprise.
- A genre may bring a form of its own, such as rounds of a loop or a riff with answers.
- The start music has a form of its own ([the start music](#the-start-music)).
- A disaster piece follows [its own form](#the-music-of-the-disasters).

**Solos.** The table names them; dawn and night have none (*Metropolis by night* excepted). A solo is written out for its piece and never reused: syncopation, approach notes, phrases
of different length, and a rest of at least one beat in every second phrase of two bars. Day and dusk of a class have
different solo instruments.

## From the village to the megalopolis

The city grows in the ensemble, the rhythm and the harmony, not in the loudness. The genre does not follow the class:

|    Class    | Players of a new piece |               Rhythm                |                               Harmony                               |
|-------------|------------------------|-------------------------------------|---------------------------------------------------------------------|
| Village     | 3 to 4                 | many rests                          | a chord a bar, mostly major sevenths and ninths, one borrowed chord |
| Town        | 3 to 5                 | a clear groove, one main pattern    | two chords a bar at the ends of phrases                             |
| City        | 3 to 5                 | patterns against each other         | secondary dominants                                                 |
| Capital     | 4 to 5                 | sections that answer each other     | close chords, chromatic links                                       |
| Metropolis  | 3 to 6                 | busy bass, syncopation              | altered dominants, keys that shift by thirds                        |
| Megalopolis | 4 to 7                 | several layers of different lengths | two chords a bar, bass notes that stay below changing chords        |

The swing in the table of the pieces is the number `Score` takes; 0.16 is nearly a triplet.

## Times of day

|       |                           Players and rhythm                           |            Sound            |                   Melody                   |
|-------|------------------------------------------------------------------------|-----------------------------|--------------------------------------------|
| Dawn  | 2 to 4 players who enter one by one; no beat                           | opens slowly                | short phrases with long rests, rising      |
| Day   | the whole band and its beat                                            | bright leads                | the longest lines, the widest range        |
| Dusk  | without the brightest players; a groove, but no drum in the foreground | half closed                 | warm, in the middle register, phrases fall |
| Night | at most 5 players; brushes, a slow and dark beat or none, no relays    | dark, long reverb or echoes | long notes, sparse, lower than by day      |

## The pieces

The key is followed by the key of the middle part. The players are described in [Instruments](#instruments); the
electronic kit is kick, rim, hat and relays of the palette. The motif column names the disguises. Neighbours differ in key and
by at least 4 beats per minute (day and night of a class, which follow each other until dawn and dusk exist, may share the
key), and keep the rules of [Variety](#variety); check this when a row changes.

**First release.** The order is the order of composing:

|       Piece        |             Genre              |        Key         | BPM, bars |                                          Players                                          |               Leads                |        Solo        |  Motif   |                                                             Idea                                                              |
|--------------------|--------------------------------|--------------------|-----------|-------------------------------------------------------------------------------------------|------------------------------------|--------------------|----------|-------------------------------------------------------------------------------------------------------------------------------|
| `village-day`      | electronica: downtempo         | G major → E♭ major | 92, 104   | bell, FM piano, vibraphone, digital lead, marimba, pluck, pad, synth bass, electronic kit | bell, vibraphone, digital lead     | none               | 8, 1, 2  | approved: the first plan on the drawing board becomes streets                                                                 |
| `metropolis-night` | jazz: smooth jazz              | E minor, G major   | 96, 104   | soprano saxophone, electric piano, vibraphone, pulse, pad, brass, finger bass, jazz kit   | soprano saxophone, vibraphone      | electric piano, 16 | approved | approved, the reference for the calm                                                                                          |
| `start`            | dance: nu-disco                | G major → E♭ major | 122, 84   | own rules, see [the start music](#the-start-music); swing 0.02                            | digital lead with vibraphone, bell | none               | open     | approved, the reference for the drive                                                                                         |
| `village-day-2`    | electronica: pulse electronica | E minor → C major  | 100, 112  | digital lead, glass, marimba, FM piano, pad, synth bass, electronic kit; swing 0.03       | digital lead, glass                | marimba, 8         | 5, 1, 6  | approved: a power line is laid, a short call runs from mast to mast as its own echo                                           |
| `village-night`    | chamber: nocturne              | A minor → F major  | 76, 84    | bassoon, celesta, cello, contrabass, choir                                                | bassoon, celesta                   | none               | 5, 2     | approved: one lamp over the crossing: the celesta is the lamp, the bassoon walks past, the contrabass hums like a transformer |
| `village-night-2`  | minimal: mallet minimalism     | G major → C major  | 84, 96    | marimba, xylophone, slow strings                                                          | marimba, strings                   | none               | 8, 6     | approved: the plant runs on alone: soft patterns that slowly shift against each other                                         |
| `town-day`         | soul: soul jazz and funk       | D major → F major  | 104, 116  | percussive organ, clavinet, brass, finger bass, drum kit; swing 0.02                      | percussive organ, brass            | organ, 16          | 1, 4, 2  | approved: shops open one by one: each phrase brings a player who stays                                                        |
| `town-night`       | jazz: late piano trio          | E minor → G major  | 68, 76    | piano, muted trumpet, acoustic bass, brushes; swing 0.16                                  | piano, muted trumpet               | none               | 2, 6     | approved: the last bus: the trumpet comes by three times                                                                      |
| `city-day`         | swing: electro swing           | G major → B♭ major | 112, 124  | muted trumpet, trombone, piano, acoustic bass, drum machine; swing 0.14                   | muted trumpet, piano               | piano, 16          | 3, 1, 5  | approved: rush hour that runs smoothly: old riffs over a modern beat                                                          |
| `city-night`       | hip-hop: trip-hop              | D major → B minor  | 78, 88    | electric piano, cello, choir, synth bass, dusty kit; swing 0.1                            | electric piano, cello              | none               | 8, 2, 6  | approved: lit windows go out one after another: each round loses a sound                                                      |
| `metropolis-day`   | motorik: orchestral motorik    | A minor → F major  | 116, 128  | horn, digital lead, brass, piano, finger bass, electronic kit; swing 0                    | horn, digital lead                 | digital lead, 16   | 3, 1, 2  | approved: an elevator between high floors: one phrase returns a third higher on every floor, over a beat that never stops     |

**After the first release**, composed before the playtest that decides about them:

|         Piece         |                Genre                |             Key              | BPM, bars |                                                 Players                                                  |               Leads               |        Solo        |  Motif  |                                    Idea                                     |
|-----------------------|-------------------------------------|------------------------------|-----------|----------------------------------------------------------------------------------------------------------|-----------------------------------|--------------------|---------|-----------------------------------------------------------------------------|
| `village-dawn`        | ambient: organ prelude              | D major → G major            | 80, 88    | drawbar organ, horn, hum                                                                                 | drawbar organ, horn               | none               | 5, 2    | accepted unheard: the machines are cold, the organ opens stop by stop       |
| `village-dusk`        | dub                                 | D major → B minor            | 72, 80    | trombone, percussive organ, finger bass, drum kit; swing 0.08                                            | trombone, percussive organ        | none               | 2, 6    | accepted unheard: the day winds down, every sound leaves an echo            |
| `town-dawn`           | minimal: choral minimalism          | A minor → C major            | 84, 92    | choir, marimba, cello                                                                                    | choir, cello                      | none               | 5, 4    | accepted unheard: shutters go up: short syllables that become a chord       |
| `town-dusk`           | synthwave                           | G major → E minor            | 94, 104   | digital lead, pluck, pad, synth bass, electronic kit; swing 0                                            | digital lead, pluck               | digital lead, 16   | 1, 6    | accepted unheard: neon signs flicker on in thirds                           |
| `city-dawn`           | chamber: two pianos                 | E minor → C major            | 90, 100   | piano, second piano, contrabass                                                                          | piano, second piano               | none               | 8, 5    | accepted unheard: the first train: a pattern that comes nearer              |
| `city-dusk`           | dance: deep house                   | A minor → F major            | 116, 132  | vibraphone, percussive organ, strings, synth bass, drum machine; swing 0.05                              | vibraphone, percussive organ      | vibraphone, 16     | 2, 4, 6 | accepted unheard: headlights in a row: a bass that never stops              |
| `capital-dawn`        | orchestral: impressionist orchestra | G major → C major            | 86, 96    | horn, slow strings, celesta, bassoon                                                                     | horn, celesta                     | none               | 2, 5    | accepted unheard: fog on the squares, a call and its late answer            |
| `capital-day`         | brass band: street parade           | D major → B♭ major           | 100, 112  | trombone, brass, baritone saxophone, tuba, marching drums; swing 0.08                                    | trombone, brass                   | trombone, 16       | 1, 3, 2 | accepted unheard: a brass band opens a machine hall with a wink             |
| `capital-dusk`        | swing: big band swing               | G major → E♭ major           | 120, 132  | piano, brass, tenor saxophone, acoustic bass, jazz kit; swing 0.14                                       | piano, brass                      | piano, 16          | 2, 6    | accepted unheard: the office is over and nobody goes home                   |
| `capital-night`       | tango: chamber tango                | A minor → C major            | 64, 72    | cello, piano, strings, contrabass                                                                        | cello, piano                      | none               | 8, 2    | accepted unheard: a slow tango of two street sweepers                       |
| `metropolis-dawn`     | ambient: bell ambient               | D major → G major            | 92, 104   | bell, pluck, pad                                                                                         | bell, pluck                       | none               | 5, 8    | accepted unheard: the towers catch the light from the top: falling lines    |
| `metropolis-dusk`     | hip-hop: boom bap                   | D major → B minor            | 84, 96    | muted trumpet, vibraphone, fretless bass, dusty kit; swing 0.12                                          | muted trumpet, vibraphone         | vibraphone, 16     | 3, 6    | accepted unheard: skyline in silhouette: the melody leaves the bass room    |
| `megalopolis-dawn`    | orchestral: choir and orchestra     | A minor → C major            | 98, 108   | choir, slow strings, horn, timpani                                                                       | choir, horn                       | none               | 5, 2    | accepted unheard: a grid that wakes up: lamps that light up in turn         |
| `megalopolis-day`     | breakbeat: orchestral breakbeat     | G major → B♭ major           | 112, 128  | strings, digital lead, trombone, marimba, xylophone, synth bass, drum kit; swing 0                       | strings, digital lead             | marimba, 16        | 5, 3, 4 | accepted unheard: everything runs at once: gears with 3, 4 and 5 sixteenths |
| `megalopolis-dusk`    | afrobeat                            | E minor → C major            | 102, 116  | baritone saxophone, drawbar organ, brass, finger bass, hand percussion; swing 0.03                       | baritone saxophone, drawbar organ | organ, 16          | 1, 6    | accepted unheard: the great wheel slows down gear by gear                   |
| `megalopolis-night`   | soul: quiet storm                   | D major → F major            | 76, 84    | alto saxophone, electric piano, strings, fretless bass, brushes; swing 0.06                              | alto saxophone, electric piano    | none               | 8, 2, 6 | approved: the last way home: lines that begin high and sink                 |
| `season-spring`       | latin: Latin jazz                   | G major → D major            | 100, 112  | marimba, piano, acoustic bass, hand percussion; swing 0                                                  | marimba, piano                    | piano, 16          | 4, 5    | accepted unheard: melt water in the pipes: runs that grow by one note       |
| `season-summer`       | soul: Philadelphia soul             | D major → F major            | 108, 120  | vibraphone, strings, electric piano, finger bass, drum kit; swing 0.02                                   | vibraphone, strings               | electric piano, 16 | 3, 1    | accepted unheard: open windows, fans turning: long lines in four            |
| `season-autumn`       | gospel: gospel blues                | A minor → F major            | 90, 100   | drawbar organ, piano, tenor saxophone, acoustic bass, brushes; swing 0.16                                | drawbar organ, tenor saxophone    | piano, 16          | 2, 6    | accepted unheard: leaves on the rails: a bass in falling steps              |
| `season-winter`       | electronica: glitch                 | E minor → G major            | 84, 96    | celesta, FM piano, hum, drum machine; swing 0                                                            | celesta, FM piano                 | none               | 5, 8    | accepted unheard: frost on the cables: high, dry notes with much air        |
| `season-spring-night` | minimal: mallets and voices         | as by day                    | 80, 88    | xylophone, vibraphone, choir                                                                             | vibraphone, choir                 | none               | 5, 6    | accepted unheard: drops, now and then, the leak comes nearer                |
| `season-summer-night` | latin: slow bossa nova              | as by day                    | 86, 96    | electric piano, muted trumpet, fretless bass, hand percussion; swing 0                                   | electric piano, muted trumpet     | none               | 8, 2    | accepted unheard: a fan on the lowest speed, six sixteenths a step          |
| `season-autumn-night` | chamber: cello and piano            | as by day                    | 78, 88    | cello, piano                                                                                             | cello, piano                      | none               | 6, 2    | accepted unheard: rain that has almost stopped                              |
| `season-winter-night` | ambient: choir alone                | as by day                    | 72, 80    | choir, slow strings, hum                                                                                 | choir, slow strings               | none               | 8, 5    | accepted unheard: snow makes the city quiet, only the hum is left           |
| `disaster-fire`       | thriller: action thriller           | E minor → G major at the end | 156, 84   | brass, trombone, tremolo strings, synth strings, piano, synth bass, taiko drums, electronic kit; swing 0 | brass, trombone                   | none               | 7       | approved: a burning fuse: sixteenths that never stop and never resolve      |
| `disaster-nature`     | tone poem: orchestral storm         | A minor → G major at the end | 144, 84   | trombone, horn, tuba, brass, synth strings, piano, timpani, taiko drums; swing 0                         | trombone, horn                    | none               | 7       | approved: a storm at full gallop: triplets under a wind of semitones        |
| `disaster-monster`    | monster march: trampling            | G minor → G major at the end | 150, 76   | baritone saxophone, trombone, brass, tuba, synth strings, piano, taiko drums; swing 0                    | baritone saxophone, brass         | none               | 7       | approved: one harsh chord whose accents never fall where one waits for them |

A night piece of a season uses the melodies, keys and swing of its day piece in a new arrangement.

The disaster pieces have [rules of their own](#the-music-of-the-disasters).

## The music of the disasters

**A disaster piece puts the player under tension** (maintainer decision of 2026-12-24). The first three, a string thriller, a
slow tone poem and a mambo with a wink, were rejected because they sounded neither like a catastrophe nor alarming, and were
much too slow. So these rules replace those for calm and cheerful pieces:

- **At once**: most disasters are heard for less than a minute, so the full force is there after about 6 seconds and stays.
  The first 3 seconds have only the notes G and D, E and B or A and E, already in quick notes, because the playing piece fades
  out under them; the limit for the first 8 seconds does not hold.
- **Quick**: 140 beats per minute or more, with a figure in sixteenths or triplets that runs through the piece, even through its
  quiet passage. About 8 attacks a second were measured, the rejected pieces had 0.4 to 7.
- **Unresolved**: semitones and tritones above a low root, tunes that never arrive, whole passages that climb by a semitone in
  each bar, and accents that do not fall on the beat (`Motor` in [`arrange.py`](../tools/music/arrange.py)).
- **With bite**: brass struck at a velocity of 100 or more, sounds with a hard attack (taiko, low piano, `Timbre` instead of
  the bowed strings, which need 0.1 seconds to speak), filters open to 6 kHz and above. For 1 to 4 kHz the same limits hold as
  for the other pieces. The loudness stays at −17 LUFS, so that warnings and sound effects are heard above it.
- **One passage of 8 bars holds its breath**, with a heartbeat and strings that creep closer, and the return is the hardest
  stroke of the piece.
- **Relief is short**: 4 bars at the end in G major, because the piece usually fades out when the danger is over.
- **Still no siren, scream or alarm sound**, relay, steam or bell, because the player could take it for a warning of the game.
- Each of the three frightens in its own way: the fire hurries, the storm gallops and whirls, the monster stamps.

## The start music

The start music (`start`) greets the player before the first road is built. The maintainer rejected a pastoral first
draft on 2026-12-23 as too slow and too close to village life, and chose a sketch in the style of nu-disco. It drives more
than any piece of the city. It has to sound like a city: stimulating, with enthusiasm and
curiosity, an energetic beat, and a bit digital and modern.

- **G A B D is the hook**, openly and always in the same rhythm (three eighths and a long note that comes early), on the
  first beat of the piece and at the start of every chorus. The rules above on how often and how hidden the motif is do
  not hold here.
- **122 beats per minute, four kicks in a bar**, a bass between the kicks and an arpeggio in sixteenths.
- **The players**: a detuned synthesizer lead with a vibraphone, a digital bell (verses), a soft lead (middle part),
  synthesizer bass, arpeggio and pad, an electronic drum kit, and from the soundfont piano, electric piano 1, muted
  guitar (before the decision against guitars), fast strings, French horn and brass. The limits of the number of players do not hold, because the sections need contrast;
  the lead stays at least 2 dB above the rest in its range.
- **The form**: hook at once 2, hook 8, verse 8, lift 4, chorus 8, break 2, second verse 8, second lift 4, second chorus 8,
  middle part in E♭ major with half the beat 12, build-up 4, last chorus 10, way out 6. Every return changes drums, bass,
  arpeggio or harmony, and each 8 bars bring something new.
- **It begins loud**: the limit for the first 8 seconds and their notes do not hold, because nothing else plays then and
  the dialog fades it in within 3 seconds. The end keeps all rules of
  [Keys and transitions](#keys-and-transitions), because a game may begin in its last seconds.
- All other limits hold, also those above 4 kHz: hats and claps are filtered instead of left out.

## Instruments

New pieces have a `MIX` ([MUSIC.md](MUSIC.md#pieces-with-digital-sounds)). The digital sounds for the electronic pieces are in
[`palette.py`](../tools/music/palette.py), the players of chords, gears, bass and drums for all pieces in
[`arrange.py`](../tools/music/arrange.py). A new sound that a second piece needs moves to the palette.

|   Digital sound    |  Name   |   1–4 kHz   | Above 4 kHz |                         Use                          |
|--------------------|---------|-------------|-------------|------------------------------------------------------|
| Bell               | `BELL`  | 14 %        | 0.3 %       | melodies with rests, for its echoes                  |
| Glass              | `GLASS` | 46 %        | 2.7 %       | single high notes, softer than a lead                |
| Digital lead       | `LEAD`  | 13 %        | 0.3 %       | long lines                                           |
| Voice              | `VOICE` |             |             | the same behind a closed filter: second voice, night |
| Pluck              | `PLUCK` | 24 %        | 0.9 %       | gear, arpeggio                                       |
| Bass               | `BASS`  | 0 %         | 0.0 %       | electronic pieces, hip-hop                           |
| Pad                | `PAD`   | 3 %         | 0.0 %       | held chords; `opening` moves its filter              |
| Hum                | `HUM`   |             |             | a transformer: G2, only where G belongs to the chord |
| Kick, rim, hat     | `KIT`   | 0, 3, 2 %   | 0, 2, 98 %  | the soft beat                                        |
| Relay, steam, thud | `KIT`   | 96, 63, 0 % | 3, 28, 0 %  | [machines](#machines)                                |

The instruments of the soundfont are programs of FluidR3 GM, counted from 0. The table was measured with FluidSynth alone
at the velocity 64 and the volume 100, the digital one with the same phrase. The level is relative to the grand piano; in a
`MIX` the track sets it.

|     Instrument     | Program | Register | Level (LU) | 1–4 kHz | Above 4 kHz |                                           Use                                           |
|--------------------|---------|----------|------------|---------|-------------|-----------------------------------------------------------------------------------------|
| Grand piano        | 0       | E4–E5    | 0          | 14 %    | 1.5 %       | town, city, capital; chords and leads                                                   |
| Electric piano 1   | 4       | E4–E5    | +6.8       | 2 %     | 0.0 %       | city, metropolis; called electric piano                                                 |
| Electric piano 2   | 5       | E4–E5    | +1.6       | 16 %    | 0.0 %       | village, megalopolis, seasons; called FM piano, the most digital sound of the soundfont |
| Vibraphone         | 11      | E4–E5    | −2.8       | 0 %     | 0.0 %       | the easiest lead beside sound effects; everywhere                                       |
| Marimba            | 12      | E4–E5    | +2.2       | 2 %     | 0.0 %       | gears; lead of some pieces                                                              |
| Organ (percussive) | 17      | E4–E5    | +7.9       | 40 %    | 0.1 %       | town; 1–4 kHz is high, so 3 dB softer than another lead                                 |
| Fretless bass      | 35      | E2–E3    | +7.5       | 0 %     | 0.0 %       | metropolis at dusk, megalopolis                                                         |
| Cello              | 42      | E3–E4    | +4.1       | 16 %    | 0.2 %       | autumn                                                                                  |
| Timpani            | 47      | E2–E3    | −3.6       | 1 %     | 0.0 %       | disasters                                                                               |
| Fast strings       | 48      | E4–E5    | +4.8       | 28 %    | 0.3 %       | city, capital, megalopolis, seasons; chords below C5                                    |
| Choir (oohs)       | 53      | E4–E5    | +5.6       | 5 %     | 0.1 %       | megalopolis                                                                             |
| Trumpet            | 56      | E3–E4    | +0.9       | 46 %    | 0.0 %       | capital; below E5                                                                       |
| Trombone           | 57      | E3–E4    | +8.1       | 10 %    | 0.0 %       | capital, disasters; the warm brass lead                                                 |
| Tuba               | 58      | E2–E3    | +6.9       | 0 %     | 0.0 %       | capital, disasters                                                                      |
| Muted trumpet      | 59      | E4–E5    | +2.9       | 19 %    | 0.8 %       | metropolis at dusk; never above the velocity 64                                         |
| French horn        | 60      | E3–E4    | +5.8       | 1 %     | 0.0 %       | capital, megalopolis, disasters                                                         |
| Brass              | 61      | E4–E5    | +3.7       | 43 %    | 0.1 %       | short, soft answers                                                                     |
| Soprano saxophone  | 64      | E4–E5    | +5.5       | 47 %    | 0.0 %       | megalopolis, solo only                                                                  |
| Alto saxophone     | 65      | E4–E5    | +6.4       | 26 %    | 0.0 %       | metropolis                                                                              |
| Tenor saxophone    | 66      | E3–E4    | +5.5       | 24 %    | 0.0 %       | capital, autumn; an octave higher it has 61 % at 1–4 kHz                                |

- **The vibraphone, trumpets, brass and saxophones turn sharper when struck harder than 64**: the muted trumpet goes from
  0.8 % above 4 kHz at 64 to 3 % at 72 and 20 % at 90. Write their lines with a velocity of about 55, because `Score.line()`
  adds up to 10 to high and accented notes, and raise the track instead.
- **Hats and cymbals lie almost entirely above 4 kHz**, so they are filtered (`highest`) and stay at least 15 dB below the
  leads.
- Measured for the genres in the same way (1–4 kHz, above 4 kHz): clavinet, program 7, 11 % and 1.7 %; celesta, 8, 4 %
  and 0.2 %; xylophone, 13, 18 % and 0.3 %; drawbar organ, 16, 0 %; choir (aahs), 52, 14 %; bassoon, 70, 2 %; baritone
  saxophone, 67, 16 %; tremolo strings, 44, 28 % and 0.4 %. The basses (acoustic 32, finger 33, fretless 35, slap 36,
  contrabass 43, tuba 58) have next to nothing above 1 kHz, so the melody or the chords must carry a small speaker.
- **Cello, horn, trombone and strings speak late**: they reach their full level after 0.3 to 0.5 seconds, so write long
  notes and start them earlier (`Touch.late` below 0).
- **Weak in this soundfont**: long solos of trumpet and saxophone, whose every note begins alike. Use them for riffs, in
  sections, muted, or doubled by another lead.
- **The drum kits of the soundfont** (standard 0, room 8, 808 25, jazz 32, brushes 40) are split into one track for each
  drum, because their hats and cymbals lie almost entirely above 4 kHz: hats at about −36 dB, everything but the kick cut
  above 6 to 9 kHz.
- Never: guitars, flute, clarinet, pizzicato, harp, accordion and harmonica (country idyll). Not used so far: glockenspiel,
  violin, oboe and tubular bells (too bright or too prominent).
- At most 8 players at once, 10 in the fullest passage, the kit counted as one, and at most 12 in a piece ([the start music](#the-start-music) has more).

### Machines

Relays, steam and the press (`thud`) make the city heard in the electronic pieces, but a player must never think that the game wants something:

- **Always in the rhythm** and part of the beat: never alone, never in the first or last 8 seconds or in a quiet passage, and
  no single stroke in a rest of everybody else.
- **Soft**: at least 10 dB below the leads, measured by `studio.loud()`, and with lower peaks than the kick. The average
  alone hides a tick: relays 12 dB below the leads had the highest peaks of all.
- **Unlike every effect**: [`effects.py`](../tools/music/effects.py) compares each stroke of the palette with every WAV file of
  the game and fails above a likeness of 0.5. Run it when a stroke or an effect changes. An electronic tom was dropped for
  this reason: it was too close to the sound that refuses a click.
- **Accepted by ear** (maintainer decision of 2026-12-23): the acoustic drums, the clavinet and the short brass chords of the
  sketches, though alone they are more like a short knock of the game (`layzone`) or the refused click (`bop`) than 0.5: rim
  0.67, brushes 0.63, clavinet 0.62, kick of the room kit 0.59, brass 0.59. They play inside a beat, never alone. The
  soft marimba (0.72) and xylophone (0.73) of *Standing Order* were accepted on 2026-12-24, where the marimba also plays alone. A new
  sound is still measured, and one above the limit needs the same decision.
- No beeps, alarms, sirens, car horns or engines, and no two equal high notes in a row that could be a signal.
- Few: in the village at most four relays in a bar, and half of the piece without any.

## Mix

- Bass and kick in the middle, leads within 0.15 of it (`pan` from −1 to 1), two interlocking patterns on opposite sides, up to 0.3.
- Levels that worked, by `studio.loud()`: leads −19 to −20.5 dB, FM piano and marimba −25 to −26.5, bass −23.5, kick −24, pluck
  −26 to −28, pad −27 to −29, rim −28.5, relays −37, hat −36.5.
- The lead stays at least 2 dB above everything else in its range (350 to 2500 Hz).
- While a melody lies above C5, no other part has long notes in the same octave. The accompaniment pauses or goes down.
- The sections get their dynamics from the arrangement first, then from `gains`.

## Licence

The soundfont is FluidR3 GM (MIT) for all pieces ([`tools/music/SOURCES.md`](../tools/music/SOURCES.md)). The pieces are
original works of this project under GPL-3.0. Each shipped file has a row with author, tools, soundfont, licence and script
in the `SOURCES.md` beside it ([MUSIC.md](MUSIC.md#the-music-in-the-game)).
