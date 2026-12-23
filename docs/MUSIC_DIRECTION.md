# Music direction of the modern mode

How the music of the modern mode sounds, so that all pieces belong to one game. Read it before composing or reviewing a
piece. How a piece is written, rendered and checked is in [MUSIC.md](MUSIC.md); the look it accompanies is in
[ART_DIRECTION.md](ART_DIRECTION.md).

**In one sentence**: warm, melodic, grown-up jazz and folk for a cheerful toy city in the sun, which accompanies for hours
without asking for attention. The exception is [the start music](#the-start-music), which wakes the player up.

**What was heard and what was not.** The maintainer approved *Metropolis by night*, the start music, the soundfont and the
leitmotif with its disguises by ear. Keys, tempos, players and limits below come from measuring the first pieces and the
soundfont and from reasoning; the approval of each piece and the playtest
([#1485](https://github.com/dheid/micropolis/issues/1485)) correct them.

## Character

- **No guitars and no country idyll** (maintainer decision of 2026-12-23), because they do not suit a city of coal power,
  nuclear power and zoning; even the smallest place is the beginning of a city. The pieces may be more electronic, like the
  start music. A folk piece for the village by day was discarded for this reason. **The rows below that name a guitar, and the
  players of the small places, are out of date**: they are replaced once the maintainer has chosen the new sound from
  sketches.
- **The references** are [`metropolis_night.py`](../tools/music/pieces/metropolis_night.py) for the calm and
  [`start.py`](../tools/music/pieces/start.py) for the drive. Both are approved and stay as they are; the muted guitar in
  their background is no precedent.
- Models for the mood, never for notes: the warmth and simple melodies of Stardew Valley, and the optimistic jazz of
  classic city builders. No melody, chord sequence, arrangement or title is copied.
- Each piece is a composition of its own with a development, not a background pattern. Relaxed and hopeful; never
  childish, hectic or grand.
- **The larger pieces must sound urban**: from the city on by a lively bass and short, syncopated chords, from the
  metropolis on also by a backbeat, and not by wide layers alone.

## Rules for game music

1. **A beginning and an end, no loop.** A piece plays once in full. It begins quietly and ends calmly, and its reverb rings
   out.
2. **It does not tire.** A section has 32 to 64 bars including its varied repeat; a middle part or a quiet passage may be
   shorter. No 8 bars return unchanged more than twice: change the melody, an accompanying voice or the instrument. One
   passage of at least 8 bars breathes: few players and no rhythm. No hook that nags.
3. **It leaves room for sound effects** between 1 and 4 kHz: first by the arrangement, only then by an equalizer.
4. **It leaves headroom** and is never mastered for loudness.
5. **It holds in mono**: melody and bass do not vanish on a phone.
6. **It flows.** No urgency; the silence between two pieces belongs to the music.

`render.py` enforces the limits of [MUSIC.md](MUSIC.md#the-checks). These come on top; it reports the values, and the
composer compares them:

|                                 |      Limit       | Village by day | Metropolis by night |
|---------------------------------|------------------|----------------|---------------------|
| Energy 1–4 kHz, whole piece     | at most 20 %     | 16.9 %         | 14.9 %              |
| Energy 1–4 kHz, any section     | at most 36 %     | 35.2 %         | 31.9 %              |
| Energy above 4 kHz, whole piece | at most 1.5 %    | 1.0 %          | 0.5 %               |
| Energy above 4 kHz, any section | at most 2.5 %    | 2.4 %          | 0.7 %               |
| First 8 seconds                 | at most −20 LUFS | −20.9          | −22.2               |
| Last 8 seconds                  | at most −23 LUFS | −25.4          | −23.8               |
| Loudest above quietest section  | 5 to 8 dB        | 6.2 dB         | 6.0 dB              |
| Loss in mono, whole mix         | at most 1.5 dB   | 0.8 dB         | 0.2 dB              |

## Leitmotif

The motif is the four rising notes **G A B D**, the steps 1, 2, 3 and 5 of a major key. It lets the pieces belong together
without the player being able to say why.

- It appears **two to four times** in a piece and **at most once in the foreground**; in a disaster piece once at most,
  and bright again in the last bars. It is not the melody: each piece has one of its own. Only [the start music](#the-start-music)
  states it openly, as its hook.
- Between two appearances lie at least 16 bars, and the same disguise is used at most twice in a piece.
- In D major it is D E F# A. In a minor key it takes the notes of the relative major, as in *Metropolis by night*: G A B D
  in E minor, C D E G in A minor. The disaster pieces alone use the steps 1, 2, 3 and 5 of the minor key.
- The docstring of each script names the bars and the disguise of every appearance.
- The pilots open their themes with the plain motif more often than this. They are approved and no precedent.

The disguises, approved by the maintainer by ear on 2026-12-23.
[`leitmotif_sketches.py`](../tools/music/leitmotif_sketches.py) plays them on the piano, in this order after the plain motif:

| No. |                                       Disguise                                       |               Where it belongs                |
|-----|--------------------------------------------------------------------------------------|-----------------------------------------------|
| 1   | In the bass in even half notes, under another melody                                 | second time of a theme                        |
| 2   | In a middle voice, one note in each bar                                              | strings, horn or pad, under a theme or a solo |
| 3   | Syncopated over other chords, where it is their seventh, root, ninth and eleventh    | bossa nova, groove, first bars of a solo      |
| 4   | First notes of a longer line in quick eighths that does not rest on them             | solo, or the way into a new section           |
| 5   | Top notes of broken chords, one in each half bar                                     | guitar, harp, piano or arpeggio               |
| 6   | Backwards and slowly, D B A G                                                        | close of a section, coda                      |
| 7   | In minor, low and short, G major at the end                                          | disaster pieces only                          |
| 8   | Divided: two notes low, two as a bell two octaves higher, in the rests of the melody | quiet passage, night                          |

## Keys and transitions

A piece is not faded at its end, and the next one fades in over its last 8 seconds. Both are heard at once then, so all
pieces meet in one harmony:

- **The first 8 and the last 8 seconds use only the notes G A B D E.** No two of them are a semitone or a tritone apart, so
  any ending agrees with any beginning. (*Metropolis by night* adds the ninth F# of its first chord.)
- The start music begins when nothing else plays, so only its end follows these rules. When a game begins earlier, it fades
  out within 4 seconds wherever it is, while the city's piece fades in over 8.
- In these seconds there are no drums and no note below G2, so that two basses do not blur. In a disaster piece the drums
  may begin after 4 seconds, because the playing piece has faded out by then.
- **Home keys** are only G major, E minor, D major and A minor, because their tonic chord can be played with these notes:
  G as G B D, E minor as E G B D, D as D A B E without its third, A minor as A E G D without its third.
- Between the two ends a piece is free. Its middle part goes to the second key of the table, which gives it a colour of its
  own, and returns.
- The last chord is the tonic (in E minor also G major, as in the pilot), struck once and held.

Listen to `transition.py` in both directions with the pilot of the same size and with the piece before.

## Form

All pieces are in 4/4 and last 4 to 5 minutes; the start music lasts 2:30 to 3:00 minutes (`SECONDS = (150, 180)`) and a
disaster piece 2 to 3 (`SECONDS = (120, 180)`).

|     Part      | Bars  |                                                        What happens                                                        |
|---------------|-------|----------------------------------------------------------------------------------------------------------------------------|
| Beginning     | 4–8   | one or two players                                                                                                         |
| Theme         | 32    | 16 bars and their varied repeat with another leading instrument; the bass enters here at the earliest                      |
| Middle part   | 8–16  | second key, new melody, another leading instrument                                                                         |
| Solo          | 16–24 | over the harmony of the theme; instead of it, pieces without a solo have a longer quiet passage                            |
| Quiet passage | 8–16  | one to three players, no drums, no bass pattern                                                                            |
| Theme, last   | 16    | new variation with a second voice, the fullest passage                                                                     |
| Ending        | 8     | players leave one after the other, no drums in the last 4 bars, slower: the last bar has about three quarters of the tempo |

- The bars of the table below may change by up to 8, so that the form and the length work out.
- The start music has a form of its own ([the start music](#the-start-music)).
- A disaster piece has a beginning of 4 bars, a theme of 32, a middle part and a last theme, and at least 8 bars of relief
  in G major.

**Solos.** Each day and dusk piece from the town on has one, the village at most a short one, dawn and night none (the pilot
*Metropolis by night* excepted). A solo is written out for its piece and never reused: swing or syncopation, approach notes,
phrases of different length, and a rest of at least one beat in every second phrase of two bars. Day and dusk of a class
have different solo instruments.

## Times of day

|       |                                Players and rhythm                                |                   Melody                   |
|-------|----------------------------------------------------------------------------------|--------------------------------------------|
| Dawn  | 2 to 4 players who enter one by one; no drums, no bass                           | short phrases with long rests, rising      |
| Day   | the whole ensemble, drums, the most movement                                     | the longest lines, the widest range        |
| Dusk  | without the brightest players; soft drums from the town on                       | warm, in the middle register, phrases fall |
| Night | at most 5 players, no drums except in the city (very soft brushes) and the pilot | long notes, sparse, lower than by day      |

## The pieces

The key is followed by the key of the middle part. The players are listed with their program numbers in
[Instruments](#instruments). The swing is the number `Score` takes: village 0.09, town 0.15, capital 0.12, metropolis 0.035,
megalopolis 0; others as noted. The motif column names the disguises.

**First release.** The order is the order of composing:

|       Piece        |        Key         | BPM, bars |                                                     Players                                                      |               Leads                |         Solo         |  Motif   |
|--------------------|--------------------|-----------|------------------------------------------------------------------------------------------------------------------|------------------------------------|----------------------|----------|
| `village-day`      | open               | open      | open, see [Character](#character)                                                                                | open                               | open                 | open     |
| `metropolis-night` | E minor, G major   | 96, 104   | pilot                                                                                                            | soprano saxophone, vibraphone      | electric piano 1, 16 | approved |
| `start`            | G major → E♭ major | 122, 84   | own rules, see [the start music](#the-start-music); swing 0.02                                                   | digital lead with vibraphone, bell | none                 | open     |
| `village-day-2`    | D major → B minor  | 88, 96    | nylon guitar, piano, acoustic bass, clarinet, flute, pizzicato, glockenspiel, brush kit                          | clarinet, flute                    | nylon guitar, 8      | 1, 4, 6  |
| `village-night`    | G major → E minor  | 72, 76    | piano, slow strings, clarinet                                                                                    | piano, clarinet                    | none                 | 5, 2, 6  |
| `village-night-2`  | E minor → G major  | 74, 76    | nylon guitar, flute, slow strings, glockenspiel                                                                  | flute, guitar                      | none                 | 8, 2     |
| `town-day`         | D major → F major  | 94, 104   | clarinet, jazz guitar, piano, acoustic bass (walking), trombone, brush kit                                       | piano, trombone                    | clarinet, 16         | 1, 4, 2  |
| `town-night`       | A minor → C major  | 80, 80    | jazz guitar, clarinet, piano, acoustic bass, slow strings                                                        | jazz guitar, clarinet              | none                 | 2, 6     |
| `city-day`         | G major → E♭ major | 100, 108  | piano, nylon guitar (bossa nova), acoustic bass, vibraphone, flute, slow strings, brush kit with congas; swing 0 | flute, piano                       | vibraphone, 16       | 3, 1, 5  |
| `city-night`       | D major → B minor  | 88, 92    | piano, acoustic bass, vibraphone, slow strings, brush kit; swing 0.1                                             | piano, vibraphone                  | none                 | 8, 2, 6  |
| `metropolis-day`   | A minor → F major  | 104, 112  | electric piano 1, finger bass, muted guitar, brass, alto saxophone, vibraphone, pulse, jazz kit                  | electric piano, vibraphone         | alto saxophone, 16   | 3, 1, 2  |

**After the playtest**:

|             Piece              |             Key              | BPM, bars |                                                Players                                                |           Leads            |         Solo          |  Motif  |
|--------------------------------|------------------------------|-----------|-------------------------------------------------------------------------------------------------------|----------------------------|-----------------------|---------|
| `village-dawn`                 | D major → G major            | 74, 76    | nylon guitar, flute, slow strings                                                                     | flute                      | none                  | 5, 2    |
| `village-dusk`                 | A minor → C major            | 76, 80    | clarinet, nylon guitar, acoustic bass, slow strings                                                   | clarinet, guitar           | none                  | 2, 6    |
| `town-dawn`                    | G major → C major            | 80, 80    | clarinet, jazz guitar, piano                                                                          | clarinet                   | none                  | 5, 4    |
| `town-dusk`                    | E minor → G major            | 84, 88    | clarinet, jazz guitar, piano, acoustic bass, brush kit                                                | clarinet, piano            | jazz guitar, 16       | 1, 6    |
| `city-dawn`                    | E minor → G major            | 88, 88    | vibraphone, piano, slow strings; swing 0.1                                                            | vibraphone                 | none                  | 8, 5    |
| `city-dusk`                    | A minor → F major            | 92, 96    | piano, acoustic bass, vibraphone, slow strings, brush kit; swing 0.1                                  | vibraphone                 | piano, 16             | 2, 4, 6 |
| `capital-dawn`                 | G major → C major            | 84, 84    | French horn, fast strings, piano                                                                      | horn                       | none                  | 2, 5    |
| `capital-day`                  | D major → B♭ major           | 96, 104   | piano, acoustic bass, trumpet, trombone, French horn, brass, fast strings, jazz kit                   | horn, trombone             | trumpet, 16           | 1, 3, 2 |
| `capital-dusk`                 | G major → E♭ major           | 88, 92    | piano, acoustic bass, tenor saxophone, trombone, French horn, fast strings, brush kit                 | trombone, horn             | tenor saxophone, 16   | 2, 6    |
| `capital-night`                | E minor → C major            | 84, 88    | piano, acoustic bass, French horn, fast strings, vibraphone                                           | piano, horn                | none                  | 8, 2    |
| `metropolis-dawn`              | D major → G major            | 92, 96    | electric piano 1, warm pad, pulse, vibraphone                                                         | vibraphone                 | none                  | 5, 8    |
| `metropolis-dusk`              | G major → E minor            | 96, 104   | electric piano 1, fretless bass, muted trumpet, warm pad, vibraphone, muted guitar, jazz kit          | electric piano, vibraphone | muted trumpet, 16     | 3, 6    |
| `megalopolis-dawn`             | A minor → C major            | 90, 92    | slow strings, pulse, choir, French horn                                                               | horn                       | none                  | 5, 2    |
| `megalopolis-day`              | G major → B♭ major           | 108, 120  | fast strings, French horn, brass, electric piano 2, pulse, fretless bass, soprano saxophone, jazz kit | horn, strings              | soprano saxophone, 24 | 2, 3, 4 |
| `megalopolis-dusk`             | D major → B minor            | 96, 104   | electric piano 2, warm pad, choir, fretless bass, French horn, jazz kit                               | horn, choir                | electric piano 2, 16  | 1, 6    |
| `megalopolis-night`            | E minor → G major            | 90, 96    | electric piano 2, warm pad, choir, fretless bass, pulse                                               | electric piano             | none                  | 5, 8    |
| `season-spring`; swing 0.06    | G major → D major            | 100, 108  | flute, nylon guitar, pizzicato, piano, acoustic bass, congas                                          | piano, guitar              | flute, 16             | 4, 5    |
| `season-summer`; swing 0       | D major → F major            | 108, 116  | vibraphone, nylon guitar, piano, acoustic bass, slow strings, brush kit with congas                   | vibraphone, piano          | nylon guitar, 16      | 3, 1    |
| `season-autumn`; swing 0.09    | A minor → F major            | 90, 96    | clarinet, cello, piano, acoustic bass, brush kit                                                      | cello, piano               | clarinet, 16          | 2, 6    |
| `season-winter`; swing 0       | E minor → G major            | 80, 84    | piano, harp, slow strings, glockenspiel                                                               | harp, strings              | piano, 16             | 5, 8    |
| `season-spring-night`          | as by day                    | 80, 84    | nylon guitar, flute, slow strings                                                                     | guitar, flute              | none                  | 5, 6    |
| `season-summer-night`          | as by day                    | 84, 88    | vibraphone, nylon guitar, acoustic bass                                                               | guitar, vibraphone         | none                  | 8, 2    |
| `season-autumn-night`          | as by day                    | 76, 80    | piano, cello, clarinet                                                                                | piano, cello               | none                  | 6, 2    |
| `season-winter-night`          | as by day                    | 72, 76    | piano, harp, slow strings                                                                             | piano                      | none                  | 8, 5    |
| `disaster-fire`; swing 0       | E minor → G major at the end | 120, 72   | pizzicato, fast strings, acoustic bass, trombone, piano, timpani, jazz kit                            | trombone, strings          | none                  | 7       |
| `disaster-nature`; swing 0     | A minor → G major at the end | 88, 52    | French horn, trombone, tuba, fast strings, piano, timpani                                             | horn, trombone             | none                  | 7       |
| `disaster-monster`; swing 0.12 | G minor → G major at the end | 112, 64   | tuba, trombone, tenor saxophone, brass, piano, jazz kit                                               | trombone, saxophone        | none                  | 7       |

The genre follows the class: acoustic folk with a touch of jazz (village), acoustic swing (town), jazz trio and bossa nova
(city), big band with orchestral colours (capital), smooth jazz with electronica (metropolis), orchestra, new age and
electronica (megalopolis).

A night piece of a season uses the melodies, keys and swing of its day piece in a new arrangement. A disaster piece cuts into a playing
one, so it begins with the notes G and D or E and B alone. Its limits for 1 to 4 kHz are half as high, because warnings
matter most then.

## The start music

The start music (`start`) greets the player before the first road is built. It is electronic, unlike the pieces of the
villages and towns: the maintainer rejected a pastoral first draft on 2026-12-23 as too slow and too close to village
life, and chose a sketch in the style of nu-disco. It has to sound like a city: stimulating, with enthusiasm and
curiosity, an energetic beat, and a bit digital and modern.

- **G A B D is the hook**, openly and always in the same rhythm (three eighths and a long note that comes early), on the
  first beat of the piece and at the start of every chorus. The rules above on how often and how hidden the motif is do
  not hold here.
- **122 beats per minute, four kicks in a bar**, a bass between the kicks and an arpeggio in sixteenths.
- **The players**: a detuned synthesizer lead with a vibraphone, a digital bell (verses), a soft lead (middle part),
  synthesizer bass, arpeggio and pad, an electronic drum kit, and from the soundfont piano, electric piano 1, muted
  guitar, fast strings, French horn and brass. The limit of 9 parts does not hold, because the sections need contrast;
  the lead stays at least 2 dB above the rest in its range.
- **The form**: hook at once 2, hook 8, verse 8, lift 4, chorus 8, break 2, second verse 8, second lift 4, second chorus 8,
  middle part in E♭ major with half the beat 12, build-up 4, last chorus 10, way out 6. Every return changes drums, bass,
  arpeggio or harmony, and each 8 bars bring something new.
- **It begins loud**: the limit for the first 8 seconds and their notes do not hold, because nothing else plays then and
  the dialog fades it in within 3 seconds. The end keeps all rules of
  [Keys and transitions](#keys-and-transitions), because a game may begin in its last seconds.
- All other limits hold, also those above 4 kHz: hats and claps are filtered instead of left out.

## Instruments

All are programs of FluidR3 GM, counted from 0. Measured with FluidSynth alone at the velocity 64 and the volume 100, with
one phrase in the register named. The level is relative to the grand piano; it says how to begin with the volumes in
`INSTRUMENTS`, and the report of `render.py` corrects them.

|    Instrument     |  Program   | Register | Level (LU) | 1–4 kHz | Above 4 kHz |                                                  Use                                                  |
|-------------------|------------|----------|------------|---------|-------------|-------------------------------------------------------------------------------------------------------|
| Grand piano       | 0          | E4–E5    | 0          | 14 %    | 1.5 %       | theme, chords, solo                                                                                   |
| Electric piano 1  | 4          | E4–E5    | +6.8       | 2 %     | 0.0 %       | metropolis                                                                                            |
| Electric piano 2  | 5          | E4–E5    | +1.6       | 16 %    | 0.0 %       | megalopolis                                                                                           |
| Glockenspiel      | 9          | E5–E6    | −3.2       | 51 %    | 39 %        | at most three notes in a bar, in rests, never a melody                                                |
| Vibraphone        | 11         | E4–E5    | −2.8       | 0 %     | 0.0 %       | theme and solo; the easiest lead beside sound effects                                                 |
| Nylon guitar      | 24         | E3–E4    | +4.5       | 4 %     | 0.0 %       | broken chords, bossa nova                                                                             |
| Jazz guitar       | 26         | E3–E4    | −2.3       | 9 %     | 0.0 %       | town                                                                                                  |
| Muted guitar      | 28         | E4–E5    | −5.2       | 36 %    | 0.1 %       | short chords off the beat                                                                             |
| Acoustic bass     | 32         | E2–E3    | +3.1       | 0 %     | 0.0 %       | up to the capital                                                                                     |
| Finger bass       | 33         | E2–E3    | +4.1       | 0 %     | 0.0 %       | metropolis                                                                                            |
| Fretless bass     | 35         | E2–E3    | +7.5       | 0 %     | 0.0 %       | metropolis at dusk, megalopolis                                                                       |
| Cello             | 42         | E3–E4    | +4.1       | 16 %    | 0.2 %       | autumn                                                                                                |
| Pizzicato         | 45         | E4–E5    | +1.8       | 6 %     | 0.0 %       | light movement                                                                                        |
| Harp              | 46         | E4–E5    | +1.8       | 1 %     | 0.0 %       | winter                                                                                                |
| Timpani           | 47         | E2–E3    | −3.6       | 1 %     | 0.0 %       | disasters                                                                                             |
| Fast strings      | 48         | E4–E5    | +4.8       | 28 %    | 0.3 %       | capital, megalopolis, disasters; chords below C5                                                      |
| Slow strings      | 49         | E4–E5    | +7.6       | 31 %    | 0.3 %       | soft layers; chords below C5                                                                          |
| Choir (oohs)      | 53         | E4–E5    | +5.6       | 5 %     | 0.1 %       | megalopolis                                                                                           |
| Trumpet           | 56         | E3–E4    | +0.9       | 46 %    | 0.0 %       | capital; solo below E5                                                                                |
| Trombone          | 57         | E3–E4    | +8.1       | 10 %    | 0.0 %       | the warm brass lead                                                                                   |
| Tuba              | 58         | E2–E3    | +6.9       | 0 %     | 0.0 %       | disasters                                                                                             |
| Muted trumpet     | 59         | E4–E5    | +2.9       | 19 %    | 0.8 %       | metropolis at dusk; never above the velocity 64                                                       |
| French horn       | 60         | E3–E4    | +5.8       | 1 %     | 0.0 %       | capital, megalopolis                                                                                  |
| Brass             | 61         | E4–E5    | +3.7       | 43 %    | 0.1 %       | short, soft answers only                                                                              |
| Soprano saxophone | 64         | E4–E5    | +5.5       | 47 %    | 0.0 %       | metropolis at night, megalopolis                                                                      |
| Alto saxophone    | 65         | E4–E5    | +6.4       | 26 %    | 0.0 %       | metropolis                                                                                            |
| Tenor saxophone   | 66         | E3–E4    | +5.5       | 24 %    | 0.0 %       | capital; an octave higher it has 61 % at 1–4 kHz                                                      |
| Clarinet          | 71         | E3–E4    | +7.3       | 71 %    | 0.1 %       | village, town; 2 dB softer than the flute, because the section it leads in the pilot already has 35 % |
| Flute             | 73         | E4–E5    | +6.6       | 29 %    | 0.0 %       | village; above A5 only in passing                                                                     |
| Pulse             | 88         | E4–E5    | +1.5       | 12 %    | 0.7 %       | soft arpeggio with written echoes                                                                     |
| Warm pad          | 89         | E4–E5    | −0.6       | 2 %     | 0.0 %       | layers of the large cities                                                                            |
| Jazz kit          | 32 (drums) |          |            |         |             | capital, metropolis, megalopolis, disasters; congas in spring                                         |
| Brush kit         | 40 (drums) |          |            |         |             | village, town, city                                                                                   |

- **The jazz guitar, vibraphone, trumpets, brass and saxophones turn sharper when struck harder than 64**: the muted trumpet
  goes from 0.8 % above 4 kHz at 64 to 3 % at 72 and 20 % at 90. Write their lines with a velocity of about 55, because
  `Score.line()` adds up to 10 to high and accented notes, and raise the volume instead. The pilots, which go higher, stay as they are.
- **Hats and cymbals have 65 to 90 % above 4 kHz**, so they stay at a velocity of about 40 or less. Tambourine, maracas, shaker and
  cabasa (98 % and more) are not used; hand percussion is the congas, notes 62 to 64 (about 1 %).
- Not in the palette, because they are too bright or too prominent: harmonica, bandoneon, violin, oboe, tubular bells, saw
  lead, clean guitar and the TR-808 kit.
- At most 9 parts in a piece ([the start music](#the-start-music) has more).

## Mix

- Bass and drums near the middle (pan 58 to 64), leading melodies between 46 and 74, everything else between 36 and 96.
- Levels as the report of `render.py` shows them for the pilots, each part in its loudest section: the leads within 2 dB of
  each other, the bass 2 to 3 dB below the loudest of them, the jazz kit 4 dB, the brushes up to 19 dB, short chords and
  strings 9 to 15 dB. Only a warm pad may be as loud as a lead, because it lies below it.
- While a melody lies above C5, no other part has long notes in the same octave. The accompaniment pauses or goes down.
- Room, equalizer and loudness are the same for all pieces and set in the tool chain, not in a piece. Only a piece with
  a `MIX` ([MUSIC.md](MUSIC.md#pieces-with-digital-sounds)) sets its own room and levels.

## Licence

The soundfont is FluidR3 GM (MIT) for all pieces ([`tools/music/SOURCES.md`](../tools/music/SOURCES.md)). The pieces are
original works of this project under GPL-3.0. Each shipped file has a row with author, tools, soundfont, licence and script
in the `SOURCES.md` beside it ([MUSIC.md](MUSIC.md#the-music-in-the-game)).
