# Berlin

Design of the milestone [Berlin](https://github.com/dheid/micropolis/milestone/28): inner Berlin as the scenario
"Berlin" (reunite two city halves within 10 years) and as the sample city "Berlin" (reunified, around 2000). Every
issue of the milestone takes frame, coordinates and values from here. Change them here first.

## Frame and scale

The map is the inner city, roughly inside the Ringbahn, north up, 120 × 100 tiles (`CityMap.DEFAULT_WIDTH` and
`DEFAULT_HEIGHT`) of about 84 m: 10.08 × 8.4 km.

| Edge  | Coordinate |
|-------|------------|
| West  | 13.3220 E  |
| East  | 13.4708 E  |
| North | 52.5490 N  |
| South | 52.4735 N  |

Tile of a place (tile 0/0 is the north-west corner, x grows to the east, y to the south):

```
x = floor((longitude − 13.3220) / 0.1488 × 120)
y = floor((52.5490 − latitude) / 0.0755 × 100)
```

A result outside the map is clamped to 0–119 and 0–99. Parts of the Ringbahn and Klingenberg lie outside and are
moved to the edge this way.

## Terrain sketch

100 lines of 120 characters, UTF-8, LF line endings, one character per tile, first line north:

| Character |    Tile    |
|-----------|------------|
| `~`       | water      |
| `T`       | woods/park |
| `.`       | land       |

`TerrainSketch` reads it and `MapGenerator.drawSketch` puts it on the map with the edge smoothing of generated maps, which
removes woods that are only one tile wide, so draw them at least two tiles wide.

No other characters. Buildings, roads, rail, power lines and zones are not part of the sketch; playtest scripts build
them.

## Landmarks

The tile is the one the tool is applied to. A building of 3 × 3 tiles or more covers `x − 1` to `x + size − 2`, and
the same for `y`. Tiles are approximate: an issue that builds them may move one by a few tiles to make room, and
updates this table. Buildings take precedence over the line of a railway, which bends around them.

|              Name               |  x  | y  |   Game building   | Half  |
|---------------------------------|-----|----|-------------------|-------|
| Tempelhof                       | 53  | 90 | airport           | West  |
| Westhafen                       | 15  | 17 | seaport           | West  |
| Osthafen                        | 110 | 64 | seaport           | East  |
| Heizkraftwerk Moabit            | 22  | 15 | coal power plant  | West  |
| Heizkraftwerk Charlottenburg    | 3   | 29 | coal power plant  | West  |
| Heizkraftwerk Wilmersdorf       | 3   | 84 | coal power plant  | West  |
| Heizkraftwerk Mitte             | 79  | 51 | coal power plant  | East  |
| Heizkraftwerk Klingenberg       | 117 | 78 | coal power plant  | East  |
| Poststadion                     | 30  | 25 | stadium           | West  |
| Friedrich-Ludwig-Jahn-Sportpark | 68  | 7  | stadium           | East  |
| Alexanderplatz                  | 73  | 35 | dense commercial  | East  |
| Friedrichstraße                 | 53  | 39 | dense commercial  | East  |
| Breitscheidplatz                | 10  | 58 | dense commercial  | West  |
| Kurfürstendamm                  | 5   | 63 | dense commercial  | West  |
| Potsdamer Platz                 | 43  | 51 | waste land (1990) | strip |
| Tiergarten                      | 26  | 47 | park              | West  |
| Volkspark Humboldthain          | 52  | 5  | park              | West  |
| Volkspark Hasenheide            | 76  | 85 | park              | West  |
| Volkspark Friedrichshain        | 88  | 28 | park              | East  |

A coal plant supplies 700 tiles, so West has three; Charlottenburg and Wilmersdorf stand on the western edge.

The two railways, as polylines of tiles (both halves; in 1990 they are interrupted by the Wall):

- **Ringbahn** (closed ring): (16,16) (35,8) (54,0) (75,0) (85,5) (93,11) (108,26) (119,46) (119,60) (112,73)
  (107,99) (96,99) (87,99) (51,99) (34,96) (24,92) (16,94) (0,92) (0,63) (0,25) (5,19) (16,16)
- **Stadtbahn** (west to east): (0,60) (0,58) (7,55) (11,46) (20,38) (38,32) (52,38) (73,36) (77,44) (90,51)
  (102,58) (119,60)

## The Wall in 1990

The border between the western districts (Tiergarten, Wedding, Kreuzberg, Neukölln, Schöneberg) and the eastern ones
(Mitte, Prenzlauer Berg, Friedrichshain, Treptow), from the north edge to the south edge:

(63,0) (65,6) (64,9) (58,15) (50,21) (43,12) (37,25) (41,33) (44,41) (44,52) (49,55) (62,54) (73,57) (77,60)
(85,52) (99,62) (103,71) (98,80) (110,91) (111,99)

On the map it is a strip of empty land 3 tiles wide, centred on this line (2 tiles where a landmark is in the way): the
tiles whose distance to the line is at most 1.5 tiles. No
road, rail or power line crosses it. Water under the strip stays water. Each half has its own power plants (see
[Landmarks](#landmarks)), so both are powered without a line across the strip. The scenario city
loses the Heizkraftwerk Mitte before it is saved (see [Scenario](#scenario)).

## Scenario

A new value `BERLIN` of the `Scenario` enum:

|   Value    |                        Setting                         |
|------------|--------------------------------------------------------|
| classic ID | 9 (3 stays free, it was Hamburg in the original)       |
| title      | "Berlin"                                               |
| start year | 1990                                                   |
| funds      | 20,000                                                 |
| event      | `ScenarioEvent.NONE`, event weeks 2                    |
| deadline   | 5 years                                                |
| goal       | `ScenarioGoal.GOOD_CITY_RATING` (city score above 500) |

The city starts with a score below 500, so the player has something to do. `1990-grow.jsonl` reaches it by
raising the tax to 13 % and cutting the funding to 30 % for three years; a started scenario has 7 % and full funding
again, like every scenario.

Before saving, `1990-grow.jsonl` also demolishes the Heizkraftwerk Mitte, so that part of East Berlin is without
power until the player joins the grids and builds a plant.

### Balance

`BerlinScenarioBalanceTest` plays `balance-idle.jsonl` (only time passes: lost) and `balance-reunite.jsonl` (rebuild
the plant in Mitte, join the grids, cross the strip with roads and rail, zone it, keep 7 % tax: won). Measured over 16
seeds with 10 years, doing nothing lost every time, but the plan won only 5 times, because the funds run out after
about 5 years and the score then falls. With 5 years the plan won 15 times and doing nothing never. Without the
demolished plant, doing nothing won at 5 years with a score around 700.

Briefing (`scenario.berlin` in `GuiStrings.properties`, translated into all shipped locales):

> The Wall has fallen, but Berlin is still two cities with broken streets, railways and power lines between them.<br><br>East Berlin's old power plant in Mitte is shut down. Close the gaps, build on the empty strip and make the reunited city a good place to live. You have 5 years.

Berlin is additional content and appears in the scenario list in both the classic and the modern mode, because it
changes no rule (AGENTS.md 6.9).

## Sample city

"Berlin" is the reunified city around 2000: the strip is built over, roads and the Ringbahn and Stadtbahn cross it,
both halves share one power grid, Potsdamer Platz is dense commercial and Tempelhof is still an airport (it closed in 2008).
`2000-reunified.jsonl` also rebuilds the plant in Mitte and adds two coal plants, at (10,70) and (112,10), which are
not landmarks: the grown city needs their power.

## Files and how to rebuild them

Sources in `micropolis-presentation-playtest/src/test/resources/berlin/`; paths inside the scripts are relative to the
folder `micropolis-presentation-playtest`:

|          File          |              Content              |
|------------------------|-----------------------------------|
| `terrain.txt`          | [terrain sketch](#terrain-sketch) |
| `1990-network.jsonl`   | roads, rail and power of 1990     |
| `1990-west.jsonl`      | zones and buildings, West         |
| `1990-east.jsonl`      | zones and buildings, East         |
| `1990-grow.jsonl`      | simulation steps to grow          |
| `2000-reunified.jsonl` | changes up to 2000                |

Results, generated and never edited by hand:

- `micropolis-presentation-client/src/main/resources/scenarios/berlin.cty`
- `micropolis-presentation-client/src/main/resources/cities/berlin.cty`

`1990-grow.jsonl` saves the scenario city as `build/berlin.cty`. To rebuild `scenarios/berlin.cty`, build the player
JAR in the root folder, then run the scripts in order from the folder `micropolis-presentation-playtest` and copy the
result:

```bash
./gradlew shadowJar
cd micropolis-presentation-playtest
mkdir -p build
cat src/test/resources/berlin/1990-{network,west,east,grow}.jsonl \
  | java -cp "$(ls -v ../build/libs/micropolis-*.jar | tail -n 1)" micropolisj.presentation.playtest.Playtest
cp build/berlin.cty ../micropolis-presentation-client/src/main/resources/scenarios/berlin.cty
```

`1990-grow.jsonl` sets the modern mode with every rule off before it saves, because a city that the script founds is
classic and would open in the classic look.

To rebuild `cities/berlin.cty`, add the fifth script (`2000-reunified.jsonl` saves as `build/berlin-2000.cty`):

```bash
cat src/test/resources/berlin/1990-{network,west,east,grow}.jsonl src/test/resources/berlin/2000-reunified.jsonl \
  | java -cp "$(ls -v ../build/libs/micropolis-*.jar | tail -n 1)" micropolisj.presentation.playtest.Playtest
cp build/berlin-2000.cty ../micropolis-presentation-client/src/main/resources/cities/berlin.cty
```

`BerlinShippedCitiesTest` fails when a shipped map and its scripts differ.

## Sources and licence

Coordinates are from [OpenStreetMap](https://www.openstreetmap.org), licensed under the
[ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/); the course of the Wall and the railway bends between the
stations are approximations. A map drawn from the data is a *Produced Work*: the `SOURCE.md` next to each shipped
`berlin.cty` carries the credit "© OpenStreetMap contributors". No map images, logos or trademarks are used (AGENTS.md
section 8).
