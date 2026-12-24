# Sound direction of the modern mode

How the sound effects of the modern mode sound, so that all of them belong to one game. Read it before making or reviewing
a sound. The classic mode keeps the sounds of the original. How a sound is made and checked is in [SOUNDS.md](SOUNDS.md),
the music in [MUSIC_DIRECTION.md](MUSIC_DIRECTION.md), the pictures in [ART_DIRECTION.md](ART_DIRECTION.md).

**In one sentence**: a cheerful toy city of wood, tin and small motors that answers the hand at once, tells news with one
melody, and is otherwise quiet enough to live in for an evening.

Status: decided by the maintainer in **listening rounds 1 and 1b**
([#1260](https://github.com/dheid/micropolis/issues/1260), 2026-12-24). The click, the signature, the crossing, the road
(a paving stone set into sand), the bulldozer (one short push), the reward (a wooden brick that rings) and the tornado stay
as heard; building plays at −20 LUFS and the ambience at −32 LUFS. Every further sound is heard by the maintainer too, except
the three [musical signals](#the-musical-signals), which are accepted unheard (2026-12-24): nobody has judged them by ear,
they were only measured.

## The rules

From the maintainer (1 to 10 of 2026-12-23, 11 to 16 after listening round 1); everything below follows from them.

1. **Made by scripts** that are in the repository. No recordings and no sound libraries.
2. **Stylized, not almost real.** Wood, tin and small motors fit the music and the pictures. If a listener asks "is that a
   recording?", the sound is on the wrong way.
3. **Touch at once.** What answers the hand is heard within 10 ms, without a soft start.
4. **A living city** instead of the silence of a menu.
5. **Clear signals.** The player hears that something gets worse without opening a table. Every signal is also visible.
6. **Drama with a wink.** Disasters are larger than life and hold one joke; no screams, nothing cruel.
7. **The ambience follows the view.**
8. **Near traffic is single, far traffic is one hum.**
9. **Recognizable** signals and building sounds.
10. **Flow without hurry.** What repeats often is still pleasant the hundredth time. Nothing nags.
11. **Character before correctness.** Horns, reports from the helicopter, cheers, boos and explosions are a little larger
    than life and known at once, like a living model in the living room. A clean sound without character is not finished.
12. **Disasters tell a story**: a rumble, a siren, a collapse. They break the calm so that the loss is felt, but are never
    merely creepy.
13. **The ambience tells the state of the city.** Its layers tip over with zoom and density, from birds at the edge to a
    carpet of traffic in the centre, and differ by district and weather. A click on citizens or animals answers with a
    small sound of their mood.
14. **Effects and music are one picture.** Effects may borrow the synthesizer of the music (`instruments.synthetic`).
    What is left out leaves room for the imagination.
15. **Growth is rewarded**: a bright ding when a building rises a step says that the planning works. It is our own
    invention and imitates no other game.
16. **One sound, one event.** A sound that is heard at work is a single gesture, not a small scene: several events in it
    make noise instead of a thing, and in a row the scenes collide. This is why the first road (pouring, two pats, a
    pebble) and the first bulldozer (engine, rubble, lid) were turned down.

## Families

|    Family     | Loudness of the file |   Heard    | Longest |  Ears  |                      What tells it apart                      |
|---------------|----------------------|------------|---------|--------|---------------------------------------------------------------|
| **building**  | −20 LUFS             | −21.9 LUFS | 1.5 s   | mono   | the material that is built with; dry, begins at full strength |
| **tick**      | −34 LUFS             | −35.9 LUFS | 0.06 s  | mono   | a tiny wooden peg for each tile of a drag; the quietest       |
| **reward**    | −20 LUFS             | −21.9 LUFS | 0.8 s   | mono   | one bright note of the leitmotif: a building rises a step     |
| **interface** | −28 LUFS             | −29.9 LUFS | 0.15 s  | mono   | a small wooden key with a little tin; no room                 |
| **news**      | −18 LUFS             | −19.9 LUFS | 3 s     | stereo | the signature, rising: the melody of the clockwork            |
| **warning**   | −18 LUFS             | −19.9 LUFS | 1.5 s   | stereo | the signature, falling, lower and slower                      |
| **musical**   | −17 LUFS             | −18.9 LUFS | 5.5 s   | stereo | a band plays the leitmotif while the music makes way          |
| **disaster**  | −14 LUFS             | −15.9 LUFS | 4 s     | stereo | an arc: calm, collapse, a hole, a wide tail                   |
| **crowd**     | −20 LUFS             | −21.9 LUFS | 3 s     | stereo | many small toy voices without words                           |
| **voices**    | −20 LUFS             | −21.9 LUFS | 2 s     | mono   | one building answers, in the voice of what happens inside     |
| **ambience**  | −32 LUFS             | −33.9 LUFS | 40 s    | stereo | loops of 20 s and more, without an event to recognize         |
| **scenery**   | −32 LUFS             | −33.9 LUFS | 6 s     | mono   | single sounds of the ambience: a car, a gull, a horn          |

- **Loudness** is that of the loudest 400 ms and lies in the file, never in the code. The table is
  [`families.py`](../tools/sounds/families.py) in words; `test_sounds_families.py` compares the two.
- **Heard** is what the player gets with the volumes the game starts with: effects at 80 play with a gain of 0.8 (−1.9 dB),
  music at 60 with 0.6² = 0.36 (−8.9 dB). So the music, −17 LUFS in the file, is heard at **−25.9 LUFS**.
- **Mono** means that a sound comes from one place, so that the game can put it there
  ([#1270](https://github.com/dheid/micropolis/issues/1270)). A passing car holds its approach and its change of pitch,
  but not its way from left to right. News and warnings come from no place and are never moved.
- **A longer or louder sound is a decision**, not a detail: change the table and the script together.
- A signal of the clockwork is at most 1.5 s long; only the reached goal may use the 3 s of its family.
- **Musical** is 1 dB above the news and 3 dB above the crowd that cheers or grumbles below it, because it is a rare moment
  and its melody has to stay in front, and 3 dB below a disaster, because good news must not startle.

### Why building −20 and the ambience −32

The rule of thumb for games is 3 dB above the music for the sounds of the player and 6 dB below it for the ambience. It
holds for what is heard, not for the files, and the music plays much quieter than its file:

|              File               | Heard beside the music |                        Verdict                         |
|---------------------------------|------------------------|--------------------------------------------------------|
| building at −20 LUFS            | 4 dB above             | decided 2026-12-24                                     |
| building at −14 LUFS            | 10 dB above            | twice as loud as the music                             |
| ambience at −32 LUFS, all of it | 8 dB below             | decided: heard in the gaps of the music, hides nothing |
| ambience at −24 LUFS, all of it | as loud as the music   | covers the bass and the middle of the music            |

## Priority and room

- **Order**: musical signal, disaster, warning, news and crowd, building and voices, interface, ambience (`SoundFamily`).
  In the game the crowd belongs to `NEWS`; the voices, the jokes, the reward and the new map belong to `BUILDING`. When too
  many play, the least important one goes; musical signals, disasters and warnings are never dropped. The musical signals
  (`SIGNAL`) come first, so that nothing cuts one off while the music is down for it, and take only one place, because
  they play one at a time.
- **Ducking**: the ambience gives way to what matters more. It goes down by 8 dB under a warning, a disaster or a
  musical signal and by 4 dB while a dialog is open, within 0.2 s, and comes back within 1.5 s. Building, interface and news duck nothing, or every click would pump.
- **The music gives way only to a [musical signal](#the-musical-signals)**, because two melodies at once are none: it goes
  down by 8 dB within 0.5 s, stays there for the musical part and comes back within 0.5 s, beneath the reverb of the signal.
  It never stops. For everything else it stays as it is, because the music of a disaster takes over by itself.
- **The ambience shares one budget**: all loops and single sounds together keep to the −32 LUFS. Close up the
  loops of the traffic play 6 dB lower behind the single cars, of which at most three are heard, so more roads are fuller and
  not louder.
- **The effects leave the music its room.** Music and effects play on lines of their own, so nothing limits their sum. A
  piece peaks at −1 dBTP, which is 0.32 at the starting volume. So the sum of all effects is bent above **0.5** and never
  passes **0.66** of full scale. A single building sound stays below 0.5 and is not touched; only crowded moments are.
  With these limits the busiest moment of the audition files stays at −2.1 dBTP or less. Above a music volume of about 60
  a piece at full level leaves less room, so there the rarest peaks can still clip; only one common line would rule it out.

## Materials

|     Material     |                      Use                       |                        How it behaves                        |
|------------------|------------------------------------------------|--------------------------------------------------------------|
| Wood             | keys, boards, doors, the tock of the signature | a short knock; the high modes are gone at once               |
| Tin              | lids, pails, bells, horns, toy boxes           | many modes in pairs that beat, rings for a moment            |
| Steel            | rails, nails                                   | few modes that ring long; damp it, or it becomes a bell      |
| Stone and gravel | roads, rubble                                  | every stone has its own voice; never filtered noise alone    |
| Small motors     | bulldozer, cars, bus                           | unequal cylinders, a small exhaust, light load; never a roar |
| Air              | storm, tyres, steam                            | noise whose colour moves                                     |

A sound uses at most three of them. A real recording is no model: what counts is that the thing is recognized with closed
eyes and makes one smile.

**Gravel and rubble**: under pressure (`debris.grinding`) thousands of stones touch in a second, and what is heard is the push
of each touch, whose pitch follows from the size of the stone almost alone ([Thorne 2014](https://esurf.copernicus.org/articles/2/531/2014/),
on the noise of moving gravel under water). So the size of the stones makes the colour, and coarse rubble is darker than gravel. Single falling
stones are `debris.tumbling`.

## Drama of a disaster

Learned from the first tornado, which was loudest in its first 100 ms and then level, so nothing happened in it.

1. **An arc**: calm, build-up, climax, a hole, a wide tail. The loudest moment comes after the first third and is at least
   15 dB above the first half second. The contrast makes it large, not the level, which the family limits.
2. **A first hint at once**: a small, quiet hit within 10 ms (a shutter), so that the sound still answers the event.
3. **Something large gives way** in the climax, and its parts follow it: beams one after the other, then what flies past.
4. **The hole**: for about 0.1 s after the climax nearly nothing is left, as if the air were gone. The tail after it feels
   wide because of it.
5. **The weight lies between 150 and 500 Hz**, which small speakers still play; at least 40 % of the energy of the climax.
   A boom below only supports it.
6. **Wide, but whole in mono**: the two ears get grains of their own, and the middle stays stronger than the sides.
7. **The wink comes after the climax, small and far away.** A joke in the climax takes the drama away.
8. **An entrance that names it**: the first half second says which disaster it is, by its material and its rhythm, even
   though it is quiet.

`test_sounds_tornado.py` and `test_sounds_drama.py` measure the arc, the hole, the weight, the width and how much the
entrances differ in colour. What the disasters share is in [`drama.py`](../tools/sounds/drama.py):

|  Disaster  |                 Entrance                 |         Climax          |                     Wink                      |
|------------|------------------------------------------|-------------------------|-----------------------------------------------|
| tornado    | a shutter bangs, the wind rises          | a hall collapses        | a cow moos and lands                          |
| fire       | the hand bell of the fire engine, sparks | the roof bursts         | a kettle boils that nobody took off the stove |
| flood      | drops and a rush that grows              | a wall of water         | a bath duck squeaks as it bobs by             |
| earthquake | the ground growls, china rattles         | the street tears open   | a cuckoo clock calls at the wrong time        |
| meltdown   | the hooter of the plant, a counter       | the lid flies off       | an egg timer rings                            |
| crash      | brakes squeal, tin rattles               | the bodywork is crushed | the spring of the clockwork jumps out         |
| riot       | pots in one rhythm, a crowd              | a fence falls           | one pot goes on alone, and stops              |

An **explosion** has no calm before it: it is the climax itself, so it begins with it (a crack, a round boom), and the rubble
comes down after it. The small one is also heard when a building is bulldozed, so it lasts at most 1.5 s. The wink is what
comes down last, far away: a brick, a pail or the lid of a pot that spins until it lies.

## The crowd

The citizens cheer, grumble or boo ([#1496](https://github.com/dheid/micropolis/issues/1496)). Voices are eerie when they are nearly real, so these are toy figures: small mouths with low voices, hoarse, and
never a word.

|  Mood   |                     What tells it apart                      |               The end                |
|---------|--------------------------------------------------------------|--------------------------------------|
| cheer   | the pitch leaps up and the mouth opens, then hands clap      | one is late, and the voice tips over |
| grumble | low syllables behind lips that hardly open, up and down      | a sigh or a "hmph"                   |
| boo     | one long "ooh" that begins hard and falls, without syllables | a wink: "oh?", or lips that flutter  |

- **A village is four persons**, each with a pitch, a pace and a hoarseness of its own, who begin one after the other. **A
  metropolis is a mass** that the gesture runs through from left to right, darker, thrown back by the houses, with one or two
  who stand near. It is another scene, not the same one louder.
- **No unison and no copies**, and no even glide with a slow vibrato, because that is a ghost.
- **No scream**: nobody near speaks above 380 Hz, nobody in a mass above 320 Hz; only the leap of a cheer goes higher.

`test_sounds_crowd.py` measures the moods, the persons and the late one.

## Layers

Every sound has an attack, a body, a tail and **one** small detail that gives it character.

|    Family     |          Attack           |         Body         |      Tail      |         Detail of the samples          |
|---------------|---------------------------|----------------------|----------------|----------------------------------------|
| building      | up to 20 ms               | up to 1 s            | up to 0.3 s    | no second event (rule 16)              |
| interface     | up to 5 ms                | up to 60 ms          | none           | the key comes back                     |
| news, warning | up to 10 ms for each note | up to 0.6 s          | up to 0.9 s    | the wooden tock before the last note   |
| disaster      | up to 0.3 s               | up to 3 s            | 0.5 s and more | far away, after it all, a cow moos     |
| crowd, voices | up to 50 ms               | up to 2 s            | up to 0.5 s    | one voice that is late                 |
| scenery       | swells                    | as long as it passes | goes away      | the joint of the road under both axles |

## Voices of the buildings

A queried place answers with one short gesture of what happens there, at most 1.5 s long, in two variants. About one answer
in twenty is a joke of at most 2 s, which needs no variant. Many places have a bell, so each has a register, a material and a
rhythm of its own (`test_sounds_bells.py`), and `test_sounds_answers.py` measures that no two voices are alike:

|     Bell      |                   Notes                   |                          Material and rhythm                          |
|---------------|-------------------------------------------|-----------------------------------------------------------------------|
| church        | G4 or D4 with its hum an octave below     | bronze, one slow stroke that rings longest, or a second one behind it |
| airport       | G4 D5 or A4 E5, upwards                   | two soft electric tones in a wide hall                                |
| train station | A4 E5 D5 or D5 A4 E5                      | three plates through a tinny loudspeaker                              |
| fire station  | D5, deeper than the hand bell of the fire | a gong, always in pairs                                               |
| home          | B5 G5, downwards                          | two bars over a wooden box                                            |
| hospital      | B5 or A5                                  | two or three soft beeps, nearly pure                                  |
| town hall     | B6                                        | the bell on the desk, one stroke; its other variant is a rubber stamp |
| shop          | E7 or D7                                  | a tiny bell on a spring, uneven                                       |

**A joke lives from its timing**: it begins as the place always sounds or with a short expectation, and then turns, most of
them after a held breath (`test_sounds_jokes.py`). One turn is enough. The toy trumpet of the town hall climbs the notes of the
leitmotif and misses the last one; it has neither the tock nor the players of the signature, so that it is no news.

## Tonal language and signature

- **Notes**: G A B D, the [leitmotif](MUSIC_DIRECTION.md#leitmotif) of the music, and E below it. These five fit every home
  key of the pieces. Nothing else of the game has a pitch that stays in the ear; motors and horns may hum G and B.
- **Players**: tongues of a music box over the vibraphone and the marimba of the pieces.
- **Rising is good, falling is trouble.**
- **The signature** is the clockwork of the town hall: *three short notes, a wooden tock where the fourth would come, and the
  long note after it.* The gap with the tock is what makes it ours, so its rhythm never changes.

|       Message        |                                  Notes                                  |       Below the last note       |            Pace            |
|----------------------|-------------------------------------------------------------------------|---------------------------------|----------------------------|
| good news            | G5 A5 B5 – tock – D6                                                    | G and B: G major                | 0.105 s a step             |
| warning              | D5 B4 A4 – tock – G4                                                    | E: the same notes turn to minor | 0.14 s a step              |
| wish (#1267)         | B4, tock, D5, soft                                                      | none, it is a question          | 0.14 s a step              |
| emergency (#1267)    | the warning twice, the second time an octave lower, on wood and bassoon | E                               | 0.105 s a step, not shrill |
| reached goal (#1267) | good news, then its last note as a chord that opens                     | G B D                           | up to 3 s                  |

The file of the reached goal is called `news-milestone`. It tells of a goal that the player set in free play; a milestone of
the population has a [musical signal](#the-musical-signals) instead.

**The yearly budget** (#1269) counts in the same notes and is no melody of the clockwork: the till of the town hall opens, and
coins fall in, rising G A B D, or are taken out, falling B A G, before the drawer shuts. Only the good year has the bell of
the till. It is quieter at its end than at its start, because a fanfare every year would nag.

**The reward** (`zone-grown`) has the notes D5 G5 B5 D6 as its variants 1 to 4. The game should not let them take turns by
chance: a building that rises within 2 s of the last reward takes the next higher note and stays on the highest one; after
2 s of rest it starts at D5 again. So several buildings climb one chord instead of repeating a note. At most one sounds in
150 ms and six in 10 s, and the further ones are dropped, because a crowd of them is no reward any more. A building is rewarded
only when it rises higher than it has been since the city was opened, because the buildings of a settled city go up and down
between the same steps all the time.

The first half of the signature may go, the tock before the last note may not: the wish is only its end. An emergency is low,
so its overtones are brought forward (`news.urgent`), because small speakers play little of notes around 200 Hz.

A signal has **no variants**, because it is recognized by being the same. The interface borrows G and D for its keys: a
dialog opens with the step up and closes with the step down.

## The musical signals

A milestone of the population and the end of a scenario are little moments of music
([#1483](https://github.com/dheid/micropolis/issues/1483), [`signals.py`](../tools/sounds/effects/signals.py)). All three
are accepted unheard.

|      File       |       Tells        | Musical part, whole file |                                                    What happens                                                     |                 The first half second                 |
|-----------------|--------------------|--------------------------|---------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------|
| `milestone`     | a population class | 2.5 s, at most 4 s       | the city takes a bow: G A B D, a long note while the bass steps down to G, and one last stroke behind it            | three even strokes of the whole band, from the middle |
| `scenario-won`  | a scenario is won  | 4 s, at most 5.5 s       | a rush upwards, then G A B D climbs on over B D E to the high G; the last chord opens and steps back for the cheers | eight quick notes up, with toms                       |
| `scenario-lost` | a scenario is lost | 3.5 s, at most 5 s       | D B A sinks below the motif to E; after a breath G A B begins anew over G major and leaves the D to the next try    | one soft chord in E minor                             |

- **They are not the clockwork.** The band of the [start music](MUSIC_DIRECTION.md#the-start-music) plays: its digital lead with
  the vibraphone, a toy brass of saw waves, synthesizer bass and kick; for the defeat a darker lead, electric piano and pad.
  No music box, no tock, and a step of the melody takes 0.23 s or more, twice as long as in the news.
- **Notes**: only G A B D E, in the bass and the toms too, so that they fit every home key. The long note
  of a milestone comes early, off the beat, as in the start music, so that it is no march.
- **The lengths are a contract with the game**, which holds the music down for the musical part. Then the players let go
  within 0.15 s, and only the reverb is left. This is that of the music (1.2 s), not the small room of the other sounds.
- **Room for the crowd**: the victory strikes nothing new in its last 1.2 s and gets quieter; its cymbal is only a breath.
- **One at a time** (`MusicalSignals`): while one is heard, in real time and to the end of its reverb, a second one and the
  sound of a reached goal are left out, because two melodies at once are none, and the goal of a big city takes the same
  population as a milestone. What is left out does not count as heard, and its text appears all the same. All other
  sounds go on.
- The family **musical** is `SIGNAL` of `SoundFamily` in the game. The real lengths of the files are in `MessageSignal`;
  change them there with a clip, or the next signal is held back too long or meets the reverb.
- One alone stays below the knee of the effects, with the crowd too.

`test_sounds_signals.py` checks the notes, the lengths, the first half second and the end.

## Colour, room and variants

- **Full, but not sharp**: at most 35 % of the energy above 8 kHz, and something above 11.5 kHz, where the classic sounds end.
- **Heard on small speakers**: these play little below 200 Hz. A sound must be recognized without it; a thud alone is no
  building sound.
- **The ambience stays out of the way** between 1 and 4 kHz (about 10 % of its energy), and holds nothing tonal in a loop;
  only birds and crickets are tones by nature, so the birds rest between their talks and each cricket is a narrow noise.
- **One small room** (`finish.ROOM`, 0.3 s) for all sounds but the musical signals; much of it for disasters, a little for building and news, none for
  the interface.
- **Variants**: 3 to 5 of what is heard often, 2 of explosions, 1 of signals. They differ in the body and the gesture (size of
  the stone, course of the push), not only in the grains and not in loudness, or a row still sounds like one repeated file.
- **Distance**: near is full. Farther away the highs go first, then the level. Far away only a muffled hint is left, and
  beyond the view what carries no news is silent.
- **Silence is a means.** Not every event has a sound. Between two cars there may be nothing, a refused click stays with its
  one answer, and after a disaster half a second belongs to nobody.

## The ambience by distance

|       Place       |                                                                                                What makes it                                                                                                 |
|-------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| far away          | one motorway behind the hill: tyres without highs, lorries that melt into each other                                                                                                                         |
| side street       | a small car now and then, and the far streets in the gaps                                                                                                                                                    |
| centre            | so many vehicles that the ear follows none                                                                                                                                                                   |
| single animals    | known at once, but softer and duller than the voices with which a building answers                                                                                                                           |
| children          | toy figures like a kazoo: no word, in major, dry, because a room makes them eerie                                                                                                                            |
| horns at sea      | dull, with a long answer of the land, and overtones above 200 Hz for small speakers                                                                                                                          |
| works             | many small machines, none in step with another, so that no beat stumbles over the music                                                                                                                      |
| power plant       | the only loop with a note: a G with its overtones, which fits the G and the B of the music                                                                                                                   |
| shops and stadium | talk without a word; the stadium calls long vowels behind its wall                                                                                                                                           |
| building site     | few blows with pauses like a hand, on wood, and the note of the nail rises as it goes in                                                                                                                     |
| trains and jets   | they come and go; the highs come last and go first                                                                                                                                                           |
| sirens            | two tin horns of toy cars, far away: the fire engine a long G and a short B, the police hops D, A, D and holds the A. A third and a fifth, because the German horn has a fourth and the American siren wails |

A gust or a wave moves the highs far more than the lows; a noise that only gets louder sounds like a tap.

## Files

48 kHz; up to 2 s WAV with 16 bit, longer sounds and loops stereo MP3 with 192 kbit/s without a Xing header. Both play
without a further library; OGG Vorbis would need one. The start has a fade of 1 ms and no silence before it, the end one of
5 ms, and what lies 70 dB below the peak at the end is cut off. The whole set stays below 30 MB
([details](SOUNDS.md#files)).

## Review of a sound

1. With closed eyes: what is it? If the answer takes a second, simplify.
2. At work, over *village by day*, at the volumes of the game (`render.py --audition`). The game builds a stroke once, when
   the button is released, so a drag is heard as ticks and then one sound; single clicks follow each other at 0.4 to 0.7 s.
3. On small speakers and with headphones, and in mono.
4. Beside the other sounds of its family: does it belong to the same toy box?
5. Would it still be welcome after an hour?

