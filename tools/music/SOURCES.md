# Sources of the sounds

## The recorded instruments of the music

[`libraries.py`](libraries.py) fetches them and names the address and the version of each one, a commit or a SHA-256. They
are never committed; the game has only the music that was made with them.

|                Library (its folder)                |                  Used for                   |                          Author                           |                     Licence                     |
|----------------------------------------------------|---------------------------------------------|-----------------------------------------------------------|-------------------------------------------------|
| VCSL (Versilian Community Sample Library) (`vcsl`) | piano, clavinet, mallets, hand drums        | Versilian Studios and contributors                        | CC0 1.0                                         |
| VSCO 2 Community Edition (`vsco`)                  | strings, brass, bassoon, timpani, bass drum | Versilian Studios (Sam Gossner)                           | CC0 1.0                                         |
| Virtuosity Drums (`virtuosity-drums`)              | drum kits                                   | Versilian Studios, Austin McMahon (drums)                 | CC0 1.0                                         |
| Swirly Drums (`swirly-drums`)                      | brushes                                     | Karoryfer Samples                                         | CC0 1.0                                         |
| Black And Blue Basses (`electric-bass`)            | finger bass                                 | Karoryfer Samples                                         | CC0 1.0                                         |
| Growlybass (`growly-bass`)                         | slap bass                                   | Karoryfer Samples                                         | CC0 1.0                                         |
| flbass (`fretless-bass`)                           | fretless bass                               | cleary                                                    | CC0 1.0                                         |
| Meatbass (`meatbass`)                              | contrabass, plucked and bowed               | Karoryfer Samples (Drogomir Smolken)                      | CC0 1.0                                         |
| Karoryfer x bigcat cello (`cello`)                 | cello                                       | Karoryfer Samples, Kamila Borowiak (cello)                | CC0 1.0                                         |
| Black And Green Guitars (`guitars`)                | muted guitar of two older pieces            | Karoryfer Samples, Brian Wood (guitar)                    | CC0 1.0                                         |
| MTG Solo Saxophones (`solo-sax`)                   | saxophones                                  | MTG (Universitat Pompeu Fabra), kinwie (SFZ)              | CC BY 4.0                                       |
| jRhodes3d (`rhodes`)                               | electric piano                              | Jeff Learman                                              | samples CC BY 4.0, CC0 for music made with them |
| FM-Piano1 (`fm-piano`)                             | FM piano                                    | Roberto, FreePats                                         | CC0 1.0                                         |
| New age (`new-age`)                                | pad                                         | Roberto, FreePats                                         | CC0 1.0                                         |
| Synthesizer percussion (`drum-machine`)            | electronic drums                            | Roberto, FreePats                                         | CC0 1.0                                         |
| A Sampled Celesta (`celesta`)                      | celesta                                     | Neil Bickford, Digital Defiance (files)                   | CC0 1.0                                         |
| Drawbar organ emulation (`drawbar-organ`)          | organ                                       | Roberto, FreePats                                         | CC0 1.0                                         |
| Percussive organ emulation (`percussive-organ`)    | percussive organ                            | Strix SoundFont Team, FreePats                            | CC0 1.0                                         |
| epic-choir (`choir`)                               | choir                                       | thepok, from VocalSet (Wilkins, Seetharaman, Wahl, Pardo) | CC BY 4.0                                       |

**Attribution** that the licences ask for:

- Choir samples derived from VocalSet (Wilkins, Seetharaman, Wahl, Pardo 2018), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), <https://doi.org/10.5281/zenodo.1442513>,
  epic-choir by thepok.
- MTG Solo Saxophones: samples by the Music Technology Group of the Universitat Pompeu Fabra
  (<https://freesound.org/people/MTG/>), SFZ by kinwie, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
- jRhodes3d: samples by Jeff Learman, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).

All of them were changed: tuned, evened in level, looped and mixed.

## The soundfont of the sound effects

It plays the tones of the [sound effects](../../docs/SOUNDS.md) and the sketches of the leitmotif. It is installed with the
system and never committed.

|             Name              |                      Version                      |           Author           | Licence |                                        Source                                        |                              SHA-256                               |
|-------------------------------|---------------------------------------------------|----------------------------|---------|--------------------------------------------------------------------------------------|--------------------------------------------------------------------|
| FluidR3 GM (`FluidR3_GM.sf2`) | Ubuntu package `fluid-soundfont-gm` 3.1-5.3build1 | Frank Wen and contributors | MIT     | <http://www.musescore.org/download/fluid-soundfont.tar.gz> (upstream of the package) | `74594e8f4250680adf590507a306655a299935343583256f3b722c48a1bc1cb0` |

