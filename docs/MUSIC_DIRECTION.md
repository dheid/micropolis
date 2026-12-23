# Music direction of the modern mode

How the music of the modern mode sounds, so that all pieces belong to one game. Read it before composing or reviewing a
piece. How a piece is written, rendered and checked is in [MUSIC.md](MUSIC.md); the look it accompanies is in
[ART_DIRECTION.md](ART_DIRECTION.md).

**In one sentence**: warm, clever electronica with a melody one remembers and the quiet clockwork of a city that is being
planned and built, which accompanies for hours beside thinking.

**What was heard and what was not.** The maintainer approved *Metropolis by night*, the start music, the village by day, the
soundfont and the leitmotif with its disguises by ear, and on 2026-12-23 chose the sound of the city from three sketches. Keys, tempos,
players, ideas and limits below come from measuring and from reasoning; the approval of each piece and the playtest
([#1485](https://github.com/dheid/micropolis/issues/1485)) correct them.

## Character

- **The sound** (maintainer decision): downtempo electronica with bell, FM piano, vibraphone, warm pads and a soft broken
  beat is the base of all pieces. Marimba and pluck that interlock like gears, and soft relays, are the colour of the day.
- **No guitars and no country idyll** (maintainer decision), because they do not suit a city of coal power, nuclear power
  and zoning. This means every guitar, as player, sample or imitation, and pastoral tunes on flute or clarinet, pizzicato
  and folk. Even the village is the beginning of a city, with roads, power lines and a power plant.
- **The references** are [`metropolis_night.py`](../tools/music/pieces/metropolis_night.py) for the calm and
  [`start.py`](../tools/music/pieces/start.py) for the drive, whose muted guitar in the background is no precedent, and
  [`village_day.py`](../tools/music/pieces/village_day.py) for the sound of the city. All three are approved and stay as
  they are.
- **Calm does not mean sleepy.** An earlier draft was rejected as too slow and too boring. A day piece has a groove, a
  melody one can hum after the second time, and something new every 8 bars.
- The mood is that of a classic city simulation on a computer: curious, a bit technical, optimistic. Thoughtful chords
  are a colour, not the tone of a day piece. Never childish, hectic or grand.
- Models are for the mood, never for notes: no melody, chord sequence, arrangement or title is copied.
- Each piece is a composition of its own with a development, not a background pattern. Its **idea** in the
  [table](#the-pieces) is what distinguishes it; a listener should be able to guess it.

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
without the player being able to say why.

- It appears **two to four times** in a piece and **at most once in the foreground**; in a disaster piece once at most,
  and bright again in the last bars. It is not the melody: each piece has one of its own. Only [the start music](#the-start-music)
  states it openly, as its hook.
- Between two appearances lie at least 16 bars, and the same disguise is used at most twice in a piece.
- In D major it is D E F# A. In a minor key it takes the notes of the relative major, as in *Metropolis by night*: G A B D
  in E minor, C D E G in A minor. The disaster pieces alone use the steps 1, 2, 3 and 5 of the minor key.
- The docstring of each script names the bars and the disguise of every appearance.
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
- The last chord is the tonic (in E minor also G major, as in *Metropolis by night*), struck once and held.

The limits of the first and last 8 seconds are checked by measurement. No preview of the transitions is rendered for the
approval of a piece (maintainer decision of 2026-12-23); `transition.py` is there for a suspected problem.

## Form

All pieces are in 4/4 and last 4 to 5 minutes; the start music lasts 2:30 to 3:00 minutes (`SECONDS = (150, 180)`) and a
disaster piece 2 to 3 (`SECONDS = (120, 180)`).

|        Part        | Bars  |                                                        What happens                                                        |
|--------------------|-------|----------------------------------------------------------------------------------------------------------------------------|
| Beginning          | 4–8   | one to four soft sounds, no beat                                                                                           |
| Theme              | 16    | 8 bars and their varied repeat; beat and bass enter                                                                        |
| Gears              | 8     | the interlocking patterns come forward, a second melody                                                                    |
| Theme, second time | 16    | another lead and another bass; from the town on the solo stands here or after it, 16–24                                    |
| Middle part        | 8–16  | second key, new melody, another lead, another beat                                                                         |
| Quiet passage      | 8–16  | one to three players, no drums, no bass pattern                                                                            |
| Theme, last        | 16–20 | with a second voice, the fullest passage                                                                                   |
| Ending             | 8–12  | players leave one after the other, no drums in the last 4 bars, slower: the last bar has about three quarters of the tempo |

- Order and lengths may change with the idea of the piece, the bars of the table below by up to 8. A piece whose form is
  heard through at once needs a surprise.
- Dawn and night leave out the gears, or keep one slow gear.
- The start music has a form of its own ([the start music](#the-start-music)).
- A disaster piece has a beginning of 4 bars, a theme of 32, a middle part and a last theme, and at least 8 bars of relief
  in G major.

**Solos.** Each day and dusk piece from the town on has one, the village at most a short one, dawn and night none
(*Metropolis by night* excepted). A solo is written out for its piece and never reused: syncopation, approach notes, phrases
of different length, and a rest of at least one beat in every second phrase of two bars. Day and dusk of a class have
different solo instruments.

## From the village to the megalopolis

The city grows in the rhythm and in the harmony, not in the loudness:

|    Class    |                 Genre                  |                        Beat                        |                               Harmony                               |              Gears and machines by day               | Swing |
|-------------|----------------------------------------|----------------------------------------------------|---------------------------------------------------------------------|------------------------------------------------------|-------|
| Village     | light downtempo electronica            | soft broken beat with many rests                   | a chord a bar, mostly major sevenths and ninths, one borrowed chord | two gears that interlock, a few relays               | 0.07  |
| Town        | electronica with soul, led by an organ | broken beat with a clear backbeat                  | two chords a bar at the ends of phrases                             | two gears all through the theme, relays in every bar | 0.1   |
| City        | nu jazz with piano                     | soft kick on every beat, short chords off the beat | secondary dominants                                                 | three gears, relays and steam                        | 0.05  |
| Capital     | big band with electronics              | shuffle                                            | close brass chords, chromatic links                                 | low gears, relays and the press                      | 0.08  |
| Metropolis  | smooth jazz with electronica           | backbeat, busy bass                                | altered dominants, keys that shift by thirds                        | an arpeggio in sixteenths, relays answer the hat     | 0.035 |
| Megalopolis | orchestral electronica                 | straight sixteenths, several layers                | two chords a bar, bass notes that stay below changing chords        | four gears of different lengths, all machines        | 0     |

The swing is the number `Score` takes; other values are in the tables.

## Times of day

|       |                                               Players and rhythm                                                |            Sound            |                   Melody                   |
|-------|-----------------------------------------------------------------------------------------------------------------|-----------------------------|--------------------------------------------|
| Dawn  | 2 to 4 players who enter one by one; no drums, no bass, at most one slow gear                                   | filters open slowly         | short phrases with long rests, rising      |
| Day   | the whole band, beat, gears and relays                                                                          | open filters, bright leads  | the longest lines, the widest range        |
| Dusk  | without the brightest players; a soft beat from the town on, no steam or press                                  | filters half closed         | warm, in the middle register, phrases fall |
| Night | at most 5 players; no gears or only a slow one, no relays; from the city on a very soft kick, otherwise no beat | closed filters, long echoes | long notes, sparse, lower than by day      |

## The pieces

The key is followed by the key of the middle part. The players are described in [Instruments](#instruments); "kit" is kick,
rim and hat. The motif column names the disguises. Pieces that can follow each other (the next time of day, the next class,
the second piece, the next season) differ in key, first lead and at least 4 beats per minute; keep this when a row changes.

**First release.** The order is the order of composing:

|       Piece        |        Key         | BPM, bars |                                             Players                                             |               Leads                |         Solo         |  Motif   |                                   Idea                                    |
|--------------------|--------------------|-----------|-------------------------------------------------------------------------------------------------|------------------------------------|----------------------|----------|---------------------------------------------------------------------------|
| `village-day`      | G major → E♭ major | 92, 104   | bell, FM piano, vibraphone, digital lead, marimba, pluck, bass, pad, kit with a few relays      | bell, vibraphone, digital lead     | none                 | 8, 1, 2  | the first plan on the drawing board becomes streets                       |
| `metropolis-night` | E minor, G major   | 96, 104   | electric piano, finger bass, pad, pulse, soprano saxophone, vibraphone, brass, jazz kit         | soprano saxophone, vibraphone      | electric piano 1, 16 | approved | the reference for the calm                                                |
| `start`            | G major → E♭ major | 122, 84   | own rules, see [the start music](#the-start-music); swing 0.02                                  | digital lead with vibraphone, bell | none                 | open     | approved, the reference for the drive                                     |
| `village-day-2`    | E minor → C major  | 100, 112  | digital lead, marimba, FM piano, glass, bass, pad, kit with relays                              | digital lead, glass                | marimba, 8           | 5, 1, 6  | a power line is laid: a short call runs from mast to mast as its own echo |
| `village-night`    | A minor → F major  | 76, 84    | FM piano, voice, glass, pad, hum                                                                | FM piano, glass                    | none                 | 5, 2     | one lamp over the crossing, a transformer hums                            |
| `village-night-2`  | G major → C major  | 84, 96    | marimba, pad, bell, bass without a beat                                                         | marimba, bell                      | none                 | 8, 6     | the plant runs on alone: one slow gear and long echoes                    |
| `town-day`         | D major → F major  | 104, 116  | organ, piano, vibraphone, marimba, pluck, bass, pad, kit with relays                            | organ, piano                       | vibraphone, 16       | 1, 4, 2  | shops open one by one: each phrase brings a player who stays              |
| `town-night`       | E minor → G major  | 88, 100   | piano, voice, vibraphone, pad, bass in long notes                                               | piano, vibraphone                  | none                 | 2, 6     | the last bus: a slow line that comes by three times                       |
| `city-day`         | G major → B♭ major | 98, 108   | piano, bell, marimba, vibraphone, bass, strings, kit with relays and steam; swing 0.03          | piano, bell                        | marimba, 16          | 3, 1, 5  | rush hour that runs smoothly: short chords off the beat, three gears      |
| `city-night`       | D major → B minor  | 82, 92    | bell, electric piano, vibraphone, pad, bass, very soft kick and rim                             | bell, electric piano               | none                 | 8, 2, 6  | lit windows go out one after another                                      |
| `metropolis-day`   | A minor → F major  | 104, 116  | alto saxophone, electric piano, brass, vibraphone, arpeggio (pluck), bass, pad, kit with relays | alto saxophone, vibraphone         | electric piano, 16   | 3, 1, 2  | an elevator between high floors: the harmony climbs by thirds             |

**After the playtest**:

|         Piece         |             Key              | BPM, bars |                                           Players                                            |           Leads            |         Solo          |  Motif  |                                    Idea                                     |
|-----------------------|------------------------------|-----------|----------------------------------------------------------------------------------------------|----------------------------|-----------------------|---------|-----------------------------------------------------------------------------|
| `village-dawn`        | D major → G major            | 80, 88    | glass, voice, pad                                                                            | glass, voice               | none                  | 5, 2    | the machines are still cold; one light after the other                      |
| `village-dusk`        | D major → B minor            | 88, 96    | vibraphone, FM piano, bass, pad, one slow gear                                               | vibraphone, FM piano       | none                  | 2, 6    | the working day winds down like a clock                                     |
| `town-dawn`           | A minor → C major            | 84, 92    | voice, organ, glass, pad, hum                                                                | voice, organ               | none                  | 5, 4    | shutters go up; the organ plays only its low stops                          |
| `town-dusk`           | G major → E minor            | 94, 104   | digital lead, organ, marimba, bass, pad, soft kit                                            | digital lead, organ        | organ, 16             | 1, 6    | neon signs flicker on in thirds                                             |
| `city-dawn`           | E minor → C major            | 90, 100   | vibraphone, piano, pad, one slow gear                                                        | vibraphone, piano          | none                  | 8, 5    | the first train from far away: a pattern that comes nearer                  |
| `city-dusk`           | A minor → F major            | 88, 96    | electric piano, vibraphone, bass, strings, pad, soft kit                                     | electric piano, vibraphone | piano, 16             | 2, 4, 6 | headlights in a long row: a bass that never stops, chords that float        |
| `capital-dawn`        | G major → C major            | 86, 96    | French horn, strings, glass, pad                                                             | horn, glass                | none                  | 2, 5    | fog over the squares, a call and its late answer                            |
| `capital-day`         | D major → B♭ major           | 110, 124  | trumpet, trombone, brass, French horn, piano, strings, bass, kit with relays and press       | trumpet, brass             | trumpet, 16           | 1, 3, 2 | an opening ceremony with a wink: the brass band meets the machine hall      |
| `capital-dusk`        | G major → E♭ major           | 100, 112  | trombone, French horn, piano, strings, bass, soft kit                                        | trombone, horn             | tenor saxophone, 16   | 2, 6    | after the office: the parade walks home in a relaxed shuffle                |
| `capital-night`       | A minor → C major            | 90, 100   | piano, French horn, strings, vibraphone, bass, very soft kick                                | piano, vibraphone          | none                  | 8, 2    | empty avenues; a waltz figure over four beats                               |
| `metropolis-dawn`     | D major → G major            | 92, 104   | electric piano, pluck, vibraphone, pad                                                       | electric piano, vibraphone | none                  | 5, 8    | the towers catch the light from the top down: lines that fall               |
| `metropolis-dusk`     | D major → B minor            | 90, 100   | muted trumpet, electric piano, vibraphone, fretless bass, pad, kit                           | muted trumpet, vibraphone  | muted trumpet, 16     | 3, 6    | skyline in silhouette: the melody leaves room for the bass                  |
| `megalopolis-dawn`    | A minor → C major            | 98, 108   | choir, strings, pluck, French horn                                                           | choir, horn                | none                  | 5, 2    | a grid that wakes up: rows of notes that light up in turn                   |
| `megalopolis-day`     | G major → B♭ major           | 112, 128  | strings, digital lead, brass, FM piano, marimba, pluck, fretless bass, kit with all machines | strings, digital lead      | soprano saxophone, 24 | 5, 3, 4 | everything runs at once: gears of 3, 4 and 5 sixteenths meet every few bars |
| `megalopolis-dusk`    | E minor → C major            | 102, 116  | French horn, FM piano, choir, pluck, fretless bass, pad, kit                                 | horn, FM piano             | FM piano, 16          | 1, 6    | the great wheel slows down: each part drops a gear                          |
| `megalopolis-night`   | D major → B minor            | 88, 100   | bell, choir, pluck, pad, fretless bass                                                       | bell, choir                | none                  | 8, 6    | data lines under the streets: two patterns at different speeds              |
| `season-spring`       | G major → D major            | 100, 112  | marimba, bell, piano, pluck, bass, pad, kit; swing 0.06                                      | marimba, bell              | piano, 16             | 4, 5    | melt water in the pipes: runs that grow by one note each time               |
| `season-summer`       | D major → F major            | 108, 120  | digital lead, vibraphone, piano, marimba, bass, strings, kit with steam; swing 0             | digital lead, vibraphone   | vibraphone, 16        | 3, 1    | open windows, fans turning: long lines over a light groove in four          |
| `season-autumn`       | A minor → F major            | 90, 100   | cello, piano, pluck, bass, pad, soft kit with relays; swing 0.07                             | cello, piano               | piano, 16             | 2, 6    | leaves on the rails: a bass in falling steps                                |
| `season-winter`       | E minor → G major            | 84, 96    | glass, FM piano, strings, bell, hum, very soft kick; swing 0                                 | glass, FM piano            | none                  | 5, 8    | frost on the cables: high, dry notes with much air between                  |
| `season-spring-night` | as by day                    | 80, 88    | vibraphone, glass, voice, pad                                                                | vibraphone, glass          | none                  | 5, 6    | drops, now and then                                                         |
| `season-summer-night` | as by day                    | 86, 96    | FM piano, voice, pad, bass, one slow gear                                                    | FM piano, voice            | none                  | 8, 2    | a fan on the lowest speed                                                   |
| `season-autumn-night` | as by day                    | 78, 88    | piano, cello, pad                                                                            | piano, cello               | none                  | 6, 2    | rain that has almost stopped                                                |
| `season-winter-night` | as by day                    | 72, 80    | bell, voice, strings, hum                                                                    | bell, voice                | none                  | 8, 5    | snow makes the city quiet, only the hum is left                             |
| `disaster-fire`       | E minor → G major at the end | 120, 72   | strings, trombone, bass in sixteenths, piano, timpani, kit; swing 0                          | trombone, strings          | none                  | 7       | a sequence that catches from part to part                                   |
| `disaster-nature`     | A minor → G major at the end | 88, 52    | French horn, trombone, tuba, strings, piano, timpani; swing 0                                | horn, trombone             | none                  | 7       | weight without a beat: long low swells                                      |
| `disaster-monster`    | G minor → G major at the end | 112, 64   | tuba, trombone, brass, tenor saxophone, piano, bass, kit; swing 0.1                          | trombone, saxophone        | none                  | 7       | heavy steps with a grin: a march with one beat too many                     |

A night piece of a season uses the melodies, keys and swing of its day piece in a new arrangement. A disaster piece cuts into
a playing one, so it begins with the notes G and D or E and B alone. Its limits for 1 to 4 kHz are half as high, and it has
no relays, steam or bells, because warnings matter most then.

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

New pieces have a `MIX` ([MUSIC.md](MUSIC.md#pieces-with-digital-sounds)). Their digital sounds are in
[`palette.py`](../tools/music/palette.py), the players of chords, gears, bass and drums in
[`arrange.py`](../tools/music/arrange.py). A piece takes the sounds from there and may vary them, by night above all with a
lower `cutoff`. A new sound that a second piece needs moves to the palette.

|   Digital sound    |  Name   |   1–4 kHz   | Above 4 kHz |                                 Use                                 |
|--------------------|---------|-------------|-------------|---------------------------------------------------------------------|
| Bell               | `BELL`  | 14 %        | 0.3 %       | the lead of the village by day; melodies with rests, for its echoes |
| Glass              | `GLASS` | 46 %        | 2.7 %       | single high notes, softer than a lead                               |
| Digital lead       | `LEAD`  | 13 %        | 0.3 %       | long lines                                                          |
| Voice              | `VOICE` |             |             | the same behind a closed filter: second voice, night                |
| Pluck              | `PLUCK` | 24 %        | 0.9 %       | gear, arpeggio                                                      |
| Bass               | `BASS`  | 0 %         | 0.0 %       | up to the metropolis                                                |
| Pad                | `PAD`   | 3 %         | 0.0 %       | held chords; `opening` moves its filter                             |
| Hum                | `HUM`   |             |             | a transformer: G2, only where G belongs to the chord                |
| Kick, rim, hat     | `KIT`   | 0, 3, 2 %   | 0, 2, 98 %  | the soft beat                                                       |
| Relay, steam, thud | `KIT`   | 96, 63, 0 % | 3, 28, 0 %  | [machines](#machines)                                               |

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
| Fast strings       | 48      | E4–E5    | +4.8       | 28 %    | 0.3 %       | city, capital, megalopolis, seasons, disasters; chords below C5                         |
| Choir (oohs)       | 53      | E4–E5    | +5.6       | 5 %     | 0.1 %       | megalopolis                                                                             |
| Trumpet            | 56      | E3–E4    | +0.9       | 46 %    | 0.0 %       | capital; below E5                                                                       |
| Trombone           | 57      | E3–E4    | +8.1       | 10 %    | 0.0 %       | capital, disasters; the warm brass lead                                                 |
| Tuba               | 58      | E2–E3    | +6.9       | 0 %     | 0.0 %       | disasters                                                                               |
| Muted trumpet      | 59      | E4–E5    | +2.9       | 19 %    | 0.8 %       | metropolis at dusk; never above the velocity 64                                         |
| French horn        | 60      | E3–E4    | +5.8       | 1 %     | 0.0 %       | capital, megalopolis, disasters                                                         |
| Brass              | 61      | E4–E5    | +3.7       | 43 %    | 0.1 %       | short, soft answers                                                                     |
| Soprano saxophone  | 64      | E4–E5    | +5.5       | 47 %    | 0.0 %       | megalopolis, solo only                                                                  |
| Alto saxophone     | 65      | E4–E5    | +6.4       | 26 %    | 0.0 %       | metropolis                                                                              |
| Tenor saxophone    | 66      | E3–E4    | +5.5       | 24 %    | 0.0 %       | capital, disasters; an octave higher it has 61 % at 1–4 kHz                             |

- **The vibraphone, trumpets, brass and saxophones turn sharper when struck harder than 64**: the muted trumpet goes from
  0.8 % above 4 kHz at 64 to 3 % at 72 and 20 % at 90. Write their lines with a velocity of about 55, because `Score.line()`
  adds up to 10 to high and accented notes, and raise the track instead.
- **Hats and cymbals lie almost entirely above 4 kHz**, so they are filtered (`highest`) and stay at least 15 dB below the
  leads.
- Not in the palette: guitars, flute, clarinet, pizzicato, harp, accordion and harmonica (country idyll), glockenspiel,
  violin, oboe, tubular bells and the drum kits of the soundfont (too bright or too prominent).
- At most 8 players at once, 10 in the fullest passage, the kit counted as one, and at most 12 in a piece ([the start music](#the-start-music) has more).

### Machines

Relays, steam and the press (`thud`) make the city heard, but a player must never think that the game wants something:

- **Always in the rhythm** and part of the beat: never alone, never in the first or last 8 seconds or in a quiet passage, and
  no single stroke in a rest of everybody else.
- **Soft**: at least 10 dB below the leads, measured by `studio.loud()`, and with lower peaks than the kick. The average
  alone hides a tick: relays 12 dB below the leads had the highest peaks of all.
- **Unlike every effect**: [`effects.py`](../tools/music/effects.py) compares each stroke of the palette with every WAV file of
  the game and fails above a likeness of 0.5. Run it when a stroke or an effect changes. An electronic tom was dropped for
  this reason: it was too close to the sound that refuses a click.
- No beeps, alarms, sirens, car horns or engines, and no two equal high notes in a row that could be a signal.
- Few: in the village at most four relays in a bar, and half of the piece without any.

## Mix

- Bass and kick in the middle, leads within 0.15 of it (`pan` from −1 to 1), the two gears on opposite sides, up to 0.3.
- Levels that worked, by `studio.loud()`: leads −19 to −20.5 dB, FM piano and marimba −25 to −26.5, bass −23.5, kick −24, pluck
  −26 to −28, pad −27 to −29, rim −28.5, relays −37, hat −36.5.
- The lead stays at least 2 dB above everything else in its range (350 to 2500 Hz).
- While a melody lies above C5, no other part has long notes in the same octave. The accompaniment pauses or goes down.
- The sections get their dynamics from the arrangement first, then from `gains`.

## Licence

The soundfont is FluidR3 GM (MIT) for all pieces ([`tools/music/SOURCES.md`](../tools/music/SOURCES.md)). The pieces are
original works of this project under GPL-3.0. Each shipped file has a row with author, tools, soundfont, licence and script
in the `SOURCES.md` beside it ([MUSIC.md](MUSIC.md#the-music-in-the-game)).
