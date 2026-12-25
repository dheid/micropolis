# Headless playtesting

A game session without a window that only advances when told to, so that a tester, human or AI, can play with few
words and replay what happened. It uses the same code paths as the game (`ToolStroke`, `ToolEffect`, `animate()`).

```bash
printf '%s\n' '{"command":"new","seed":42}' '{"command":"step","steps":480}' \
  | java -cp build/libs/micropolis-*.jar micropolisj.presentation.playtest.Playtest
```

An AI agent that playtests follows [PLAYTEST_AGENT.md](PLAYTEST_AGENT.md). An AI agent that plays
through the [Model Context Protocol](MCP.md) uses the MCP server instead of piping JSON Lines by hand.

## Data exchange

Both directions are [JSON Lines](https://jsonlines.org) in UTF-8 and follow the data exchange rules of
[AGENTS.md section 5.8](../AGENTS.md#58-data-exchange): a program or model writes one command per line to the standard
input (or a script file) and reads one JSON object per line from the standard output. Dates look like `1900-01`, errors
have `title` and `detail`, and kinds of things are named like the enum constants of the engine (`ROADS`, `EARTHQUAKE`,
`NEED_RES`). There is no network access and no server: any agent or CI job can call the program
through a shell. The same seed and commands give the same answers, so a [report folder](#replaying-a-report) replays a
finding.

A line holds one command object, or an array of them to carry out several in one call. After an error the rest of the
array is skipped and counted in `skipped`, so that a step never runs on a half-built city. If any command of a line
cannot be read, nothing of that line is carried out. Unknown members are rejected. Empty lines are skipped.

## Options

|          Option          | Default |                                  Meaning                                   |
|--------------------------|---------|----------------------------------------------------------------------------|
| `--max-steps N`          | 1000000 | Simulation steps of the whole session                                      |
| `--max-commands N`       | 10000   | Commands of the whole session                                              |
| `--script FILE`          |         | Read the commands from a file (script mode, no model needed)               |
| `--map-check-interval N` | 1       | Simulation steps between two checks of the map (see [Findings](#findings)) |
| `--scenario NAME`        |         | Play a [scenario](#scenarios), then the commands of the input              |
| `--report FOLDER`        |         | Keep the commands, the final answer and the findings (see below)           |
| `--replay FOLDER`        |         | Play a report folder again and judge its findings                          |
| `--seeds FROM-TO`        |         | Play the script once for each seed (see [Sweeps](#sweeps))                 |
| `--summary`              |         | End a sweep with a [summary](#the-summary-of-a-sweep)                      |
| `--compare FILE`         |         | [Compare](#comparing-two-scripts) a second script in a sweep               |

Reaching a limit ends the session cleanly with a final answer. One week of the city takes 16 simulation steps,
a year 768; the budget is due once a year.

## Sweeps

The simulation draws random numbers, so one seed proves little about a change of the balance. With `--seeds FROM-TO`
(both inclusive, numbers from 0, at most 1000 seeds) the playtest plays the same script once for each seed, which
replaces the `seed` member of every command that founds a city (`new`, `load`, `terrain`, `scenario`), and prints one
line per seed instead of the answers:

```bash
printf '%s\n' '{"command":"new","seed":0}' '{"command":"tool","tool":"ROADS","x":5,"y":50,"toX":110,"toY":50}' \
    '{"command":"step","steps":100}' \
  | java -cp build/libs/micropolis-*.jar micropolisj.presentation.playtest.Playtest --seeds 1-3
```

A line is `{"seed":1,"outlook":{…}}` with the values of the city at the end of the script, those of a
[forecast](#forecasts), or `{"seed":1,"error":"…"}` with the first rejected command or crash of the run, or else its
first finding that is more than an anomaly. The other seeds are played either way. The runs share nothing and are played
side by side, one for each processor; the lines still come in the order of the seeds, each as soon as all earlier ones
are printed, so the output is the same on every computer.

The script comes from `--script` or the standard input, after the moves of `--scenario`. `--max-steps`,
`--max-commands` and `--map-check-interval` hold for each run. A sweep writes no files: `--report`, `--replay` and a
script with `save`, `screenshot` or `film` are refused. The exit code is the worst of its runs, as
[a single session](#answers-and-exit-codes) would end each of them, so a rejected command alone leaves it 0: read the
lines.

### The summary of a sweep

With `--summary` one more line follows, `{"summary":{"funds":{…},"population":{"min":…,"q1":…,"median":…,"q3":…,"max":…},…},"seeds":50}`:
the least, the quartiles and the most of each number of the outlook, `demand` per kind of zone, rounded to whole
numbers. Half of the seeds lie between `q1` and `q3`. `seeds` is the number of seeds counted: one with an `error` is
left out, so a number below that of `--seeds` means that runs failed. If all failed, the line is `{"seeds":0}`.

### Comparing two scripts

`--compare FILE` plays a second script, too, for every seed, after the moves of `--scenario` as the first one, and
prints the difference, **second minus first**, so that the luck of the seed cancels out: a line per seed
`{"seed":1,"difference":{…}}` and always the summary, here `{"difference":{…},"seeds":50}` instead of `summary`. A
negative `population` means that the second script leaves fewer people.

A seed counts only if both cities can be compared. If one of the runs fails, or if they end after a different number of
simulation steps (a stop of `step`, `quit` or a limit), the seed gets an `error` that names the script and is not in the
summary. So write `"stops":[]` in every `step`, or a warning ends one of the runs early. A tool that
cannot build answers `UH_OH`, which is no error, so play a new script once without `--seeds` and read the answers. `--summary` and `--compare`
without `--seeds` are refused.

**A change of the balance needs two comparisons**, because rules that are harmless alone can tip the balance together:

1. One rule on and off, beside all the others: what does this rule change?
2. All rules on and all off: do all rules together keep the modern mode as playable as before? The number to quote is
   the median population after 20 years.

Both use the same starter town, here for 20 years (15,360 steps) on a terrain sketch, so that no seed puts water in the
way. From the root of the repository, after `./gradlew shadowJar`:

```bash
mkdir -p build/sweep
cat > build/sweep/start.jsonl <<'END'
{"command":"terrain","seed":0,"file":"micropolis-presentation-playtest/src/test/resources/tutorial/terrain.txt"}
{"command":"set","option":"MODERN_MODE","enabled":true}
END
cat > build/sweep/town.jsonl <<'END'
{"command":"set","option":"AUTOBUDGET","enabled":true}
{"command":"set","option":"DISASTERS","enabled":false}
{"command":"funds","amount":50000}
{"command":"tool","tool":"ROADS","x":44,"y":45,"toX":66,"toY":45}
{"command":"tool","tool":"ROADS","x":44,"y":52,"toX":66,"toY":52}
{"command":"tool","tool":"ROADS","x":44,"y":46,"toX":44,"toY":51}
{"command":"tool","tool":"ROADS","x":66,"y":46,"toX":66,"toY":51}
{"command":"tool","tool":"RESIDENTIAL","x":46,"y":43,"toX":64,"toY":43}
{"command":"tool","tool":"RESIDENTIAL","x":46,"y":47,"toX":64,"toY":47}
{"command":"tool","tool":"COMMERCIAL","x":46,"y":50,"toX":64,"toY":50}
{"command":"tool","tool":"INDUSTRIAL","x":46,"y":54,"toX":64,"toY":54}
{"command":"tool","tool":"POWERPLANT","x":38,"y":49}
{"command":"tool","tool":"WIRE","x":40,"y":49,"toX":45,"toY":49}
{"command":"tool","tool":"WIRE","x":46,"y":44,"toX":46,"toY":46}
{"command":"tool","tool":"WIRE","x":46,"y":51,"toX":46,"toY":53}
{"command":"step","steps":15360,"stops":[]}
END
cat build/sweep/start.jsonl build/sweep/town.jsonl > build/sweep/all-rules.jsonl
```

The first comparison switches one rule off, here `STEADY_ZONES`:

```bash
{ cat build/sweep/start.jsonl; echo '{"command":"rule","rule":"STEADY_ZONES","enabled":false}'; cat build/sweep/town.jsonl; } \
  > build/sweep/one-rule-off.jsonl
java -cp build/libs/micropolis-*.jar micropolisj.presentation.playtest.Playtest \
  --script build/sweep/all-rules.jsonl --compare build/sweep/one-rule-off.jsonl --seeds 1-50
```

The second one switches all of them off:

```bash
{ cat build/sweep/start.jsonl; echo '{"command":"set","option":"MODERN_RULES","enabled":false}'; cat build/sweep/town.jsonl; } \
  > build/sweep/no-rules.jsonl
java -cp build/libs/micropolis-*.jar micropolisj.presentation.playtest.Playtest \
  --script build/sweep/all-rules.jsonl --compare build/sweep/no-rules.jsonl --seeds 1-50
```

A difference says nothing about the size of the town: for that, play each script alone with `--summary`.

**Choose a value on one range of seeds and confirm it on another**: try the candidates with `--seeds 1-50`, then play
the chosen one with seeds it has not seen, `--seeds 51-100`, and quote only the second result. The best of many tries
looks better than it is, because part of its lead is luck.

## Scenarios of the game

The command `scenario` starts a scenario as the Scenarios dialog does, with `name` as `DULLSVILLE`, `SAN_FRANCISCO`,
`BERN`, `TOKYO`, `DETROIT`, `BOSTON`, `RIO_DE_JANEIRO` or `BERLIN`, for example
`{"command":"scenario","seed":1,"name":"BERN"}`. While a scenario runs, `status` has a member `scenario` with `name`
and `weeksLeft` and, once the city is judged, `verdict` (`won` or `lost`). This is not the option `--scenario`, which
plays one of the playtest scenarios below.

## Scenarios

A scenario is a playtest with a goal. Its file `scenarios/NAME.json` (next to the program's resources in
`micropolis-presentation-playtest`) holds `goal`, `maxSteps`, `maxCommands`, `tokenBudget` (for a model that plays it) and `script`,
the lines of commands that start it; the first one founds the city with its seed. The scripted moves need no model,
and `--max-steps` and `--max-commands` override the limits. The commands of `--script` or of the standard input follow
them, so close the input to play only the script:

```bash
java -cp build/libs/micropolis-*.jar micropolisj.presentation.playtest.Playtest --scenario first-town --report report < /dev/null
```

|       Name       |                       Goal                        |
|------------------|---------------------------------------------------|
| `first-town`     | Grow a small town without running out of money    |
| `broke-city`     | Rescue a city that has spent nearly all its money |
| `disasters`      | Set off every disaster and repair the damage      |
| `map-borders`    | Build and query along the edges of the map        |
| `save-and-load`  | Save, play on, load and compare                   |
| `municipal-loan` | Borrow, settle a tax year with interest, repay    |

A new scenario is a new file; the tests play every one and fail on a rejected command, a finding or answers beyond its
token budget. Each runs in under a second, so all of them belong to the normal test suite; move a slow one to the CI
workflow of [#293](https://github.com/dheid/micropolis/issues/293) instead.

`PlaytestFlowTest` also plays the command files in
`micropolis-presentation-playtest/src/test/resources/micropolisj/presentation/playtest/flows`. Longer games check which messages the city
reports, such as population milestones or missing funding; the others check one part of the game each, such as
building rules, power supply, disasters, the budget or saving and loading, by the answers that follow the commands.
Add a file and its case in the test.

## Saving tokens

- Send several commands in one line, and large `step` counts with `stops` set to what you want to react to.
- Trust `changes`; ask for `status` with `full`, `eval`, `budget` or a map section only when you need them.
- Prefer `query` for one tile and a small `map` section over the whole map.
- Take a `screenshot` only for what text cannot show: a finding without an obvious cause, or whether something looks
  wrong or unclear. New findings get a picture by themselves.

## Reporting

Report the findings the program raised, with their fingerprints, and keep the report folder. Describe what the
program cannot judge, such as enjoyment and clarity, separately. For issues see [Replaying a report](#replaying-a-report).

## Commands

Each command is an object whose member `command` names it; `help` answers with an example of every one.

|  `command`   |          Other members           |                                                                                                                                                                    Meaning                                                                                                                                                                     |
|--------------|----------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `help`       |                                  | The protocol version and an example of every command                                                                                                                                                                                                                                                                                           |
| `new`        | `seed`, `difficulty`?            | Found a city with the given map seed; `EASY` (default), `MEDIUM` or `HARD`. The city begins its [run](#the-run-of-a-city) with this seed                                                                                                                                                                                                       |
| `load`       | `seed`, `file`                   | Load a city; the seed drives all later chance                                                                                                                                                                                                                                                                                                  |
| `terrain`    | `seed`, `file`                   | Found an empty `EASY` city on a [terrain sketch](BERLIN.md#terrain-sketch)                                                                                                                                                                                                                                                                     |
| `funds`      | `amount`                         | Set the funds; only in a city founded by `terrain`, so that a normal city cannot be cheated                                                                                                                                                                                                                                                    |
| `scenario`   | `seed`, `name`                   | Start a [scenario of the game](#scenarios-of-the-game), with its city, year, funds and deadline                                                                                                                                                                                                                                                |
| `save`       | `file`                           | Save the city                                                                                                                                                                                                                                                                                                                                  |
| `step`       | `steps`, `stops`?                | Advance the city; `stops` lists `DISASTER`, `BUDGET`, `WARNING`, `FUNDS`, `MILESTONE` (default: all but `MILESTONE`, `[]`: none)                                                                                                                                                                                                               |
| `tool`       | `tool`, `x`, `y`, `toX`?, `toY`? | Apply a tool, optionally dragging to a second tile                                                                                                                                                                                                                                                                                             |
| `forecast`   | as `tool`, plus `steps`          | What a tool would change: the city after `steps` (1-10000), once with and once without it; see [Forecasts](#forecasts)                                                                                                                                                                                                                         |
| `query`      | `x`, `y`                         | One tile: building, density, land value, crime, pollution, growth, power, `causes` and `strengths` if any, `traffic` (`NONE`, `LIGHT`, `HEAVY`, `JAMMED`) and its `trafficCourse` (`RISING`, `STEADY`, `EASING`) on a road in the modern mode, `routeLength` (tiles the zone's trips drive) on a zone in the modern mode                       |
| `tax`        | `percent` (0-20)                 | Set the tax rate                                                                                                                                                                                                                                                                                                                               |
| `funding`    | `department`, `percent` (0-100)  | Set the funding of `ROAD`, `FIRE` or `POLICE`                                                                                                                                                                                                                                                                                                  |
| `borrow`     | `amount`                         | Borrow from the loan of the [modern mode](GAME_DESIGN.md); answers the `amount` lent (at most the available credit) and the `debt`; an error while the rule `MUNICIPAL_LOAN` is off                                                                                                                                                            |
| `repay`      | `amount`                         | Repay the loan; answers the `amount` repaid (at most the debt and the funds) and the `debt`; works with the rule off, because a debt outlives it                                                                                                                                                                                               |
| `set`        | `option`, `enabled`              | Switch `AUTOBUDGET`, `AUTOBULLDOZE`, `DISASTERS`, `MODERN_MODE` or `MODERN_RULES` (all rules of the modern mode); `status` names the `mode`                                                                                                                                                                                                    |
| `rule`       | `rule`, `enabled`                | Switch one rule of the modern mode, named as in `CityRule` (for example `STEADY_ZONES`); answers the `rule` and `enabled`; an error in the classic mode and for an unknown rule                                                                                                                                                                |
| `difficulty` | `difficulty`                     | Change the difficulty                                                                                                                                                                                                                                                                                                                          |
| `disaster`   | `disaster`                       | `MONSTER`, `FIRE`, `FLOOD`, `MELTDOWN`, `TORNADO`, `EARTHQUAKE` or `AIR_CRASH`                                                                                                                                                                                                                                                                 |
| `status`     | `full`?                          | What changed since the last answer; `full` gives everything, including `powerUse` and `powerCapacity` (tiles of power in use and supplied by the plants) and a digest of the map, and the `run` member (see below)                                                                                                                             |
| `budget`     |                                  | The current budget; `loan` (`debt`, `availableCredit`, `interestDue`) only while the rule is on or the city owes money                                                                                                                                                                                                                         |
| `eval`       |                                  | Score, size class, approval, assessed value, the problems citizens voted for (with `votesChange`, the change of the share since the evaluation before, left out while there was none) and `tripsArrivedPercent`, the share of the trips of the last year that arrived (left out while that year had no trip), and the `run` member (see below) |
| `map`        | `x`?, `y`?, `width`?, `height`?  | Without them an overview, one character per 4 × 4 tiles; with all four a section of at most 1600 tiles                                                                                                                                                                                                                                         |
| `screenshot` | see [Pictures](#pictures)        | Write a PNG of the map or a panel and answer with its path                                                                                                                                                                                                                                                                                     |
| `film`       | see [Films](#films)              | Advance the city like `step` and write an MP4 of the map while it does                                                                                                                                                                                                                                                                         |
| `quit`       |                                  | End the session                                                                                                                                                                                                                                                                                                                                |

A city founded by `new` or `terrain` plays in the classic mode, unlike in the game, where the modern mode is the default,
because the scripts, the expected answers of the tests and the shipped Berlin files they build were made with the
classic rules; `set` with `MODERN_MODE` switches it and turns all its rules on. `MODERN_RULES` switches them all off or
on again, is on while any rule is on, and is refused in a classic city, which has none. `scenario` and `load` take the mode of the file, so a scenario, a
sample city or an older file, which stores none, plays modern with the classic rules, as in the game ([SAVE_FORMAT.md](SAVE_FORMAT.md#mode-the-mode-of-the-game)).
What `set`, `rule` and `difficulty` change in the first week of a city founded by `new` belongs to the start of its
`run` and is no aid; later it is one.

Members with `?` may be left out. The tools are `BULLDOZER`, `WIRE`, `ROADS`, `RAIL`, `PARK`, `RESIDENTIAL`,
`COMMERCIAL`, `INDUSTRIAL`, `FIRE`, `POLICE`, `STADIUM`, `SEAPORT`, `POWERPLANT`, `NUCLEAR` and `AIRPORT`; `QUERY`
is the command `query` instead. `WIND` (wind power plant), `SOLAR` (solar power plant), `MUSEUM`, `STAGE` (open-air stage), `LARGE_PARK`, `TRAIN_STATION`, `CITY_HALL`, `WIDE_ROADS` and `LANDMARK` (the next landmark the city has earned) work only with their rules in the modern mode. Whole structures are built by dragging: `WIRE`, `ROADS` and `RAIL` draw a straight
line, `RESIDENTIAL`, `COMMERCIAL`, `INDUSTRIAL`, `PARK` and `BULLDOZER` fill a rectangle.

`load`, `save` and `terrain` resolve a relative `file` against the working directory. Save the cities of a manual session under
`build/` (for example `{"command":"save","file":"build/town.cty"}`), so that they stay out of the sources, where one
was committed by mistake before (#386).

A map answers with `rows` of characters and a `legend` that explains them.

## The run of a city

A city founded by `new` begins a [run](GAME_DESIGN.md) with the seed of the command, so `eval` and `status` answer a
`run` member: `years` (the years closed so far, at most 100), `points` (the points of the last closed year, the
population times the rating out of 1000, rounded down; `0` while no year has closed) and `aids` (the names of the aids
the run used, such as `EASIER_LEVEL`). The member is left out for a city without a run, such as one from `terrain` or a
loaded file. The seed needs no planting: `new` seeds the generator of the map with it already. A year closes in the first
step of its week, so twelve closed years take 9,232 steps.

`new` plays in the classic mode, so a `set` of `MODERN_MODE` afterwards counts as a changed rule and adds the aid
`CHANGED_RULES`, which a city the game founds in the modern mode does not get. Scenarios of the playtest do not begin a
run yet.

## Forecasts

`forecast` asks what an action would change before it is taken. It takes the members of `tool` and `steps`, runs two
copies of the city on for that many steps, one that uses the tool first and one that does not, and answers with
`outcome` (what the tool did, as `tool` reports it), `steps`, `without`, `with` and `difference` (`with` minus
`without`). Each of these three holds `funds`, `population`, `demand`, `score` and `unpowered`, the values of the
status. The city of the session is not touched, the forecast does not count against `--max-steps`, and what the
session does next is what it would have done without the question.

```bash
printf '%s\n' '{"command":"new","seed":42}' '{"command":"step","steps":300}' \
  '{"command":"forecast","tool":"POLICE","x":63,"y":53,"steps":300}' \
  | java -cp build/libs/micropolis-*.jar micropolisj.presentation.playtest.Playtest
```

The forecast is exact, because the simulation is deterministic (AGENTS.md 6.1): the copies are made by playing the
commands of the session since `new`, `load`, `terrain` or `scenario` again, with the same seed, which also reproduces what a city file does not
hold (the cycles of the simulation, the density maps, the sprites). A city loaded from a file is copied from the
file as it was when it was loaded. A forecast therefore takes about as long as the session so far, twice, plus the
steps asked for, so ask for the long horizons (100, 1000 steps) when the question needs them.

## Pictures

`screenshot` shows what is odd: it writes a PNG into the report folder (`--report` is required) and answers only with
the file path, never with image data. It draws with the code of the game, in the pictures of the mode of the city (classic or modern), needs no
display and leaves the city as it is. All members may be left out:

|           Member            |           Default           |                                                                                  Meaning                                                                                  |
|-----------------------------|-----------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `view`                      | `MAP`                       | `MAP` (with sprites), `MINIMAP`, `BUDGET`, `EVALUATION`, `GRAPHS`, `ZONE` (the query card of a tile, beside the tile on its map) or `MESSAGES` (the last 30 of this city) |
| `x`, `y`, `width`, `height` | whole map                   | The section of a `MAP`, all four together; `ZONE` takes `x` and `y`                                                                                                       |
| `zoom`                      | at most 640 px wide or high | Pixels per tile of a `MAP`, 2 to 16; 16 is the full resolution                                                                                                            |
| `overlay`                   | `ALL`                       | Overlay of the `MINIMAP`, such as `POWER_OVERLAY` or `CRIME_OVERLAY`                                                                                                      |
| `finding`                   |                             | The id of a finding, such as `F1`: its tile is framed, and without a section the 20 × 20 tiles around it are shown                                                        |
| `locale`                    | `en-US`                     | Language tag of the texts and number formats of the panels, such as `de` or `fr-CH`; an unknown language gives English                                                    |

```json
{"command":"screenshot","x":20,"y":22,"width":30,"height":20,"zoom":16}
```

The file is named after seed, simulation time (week), finding, view and the number of the picture, such as
`seed42-week125-F1-map-3.png`. With a report folder, every new finding also gets a picture by itself, taken while the
city still shows the defect and named in the member `picture`. The same input gives the same picture on a machine, and nothing is scaled by its settings. Panels are written in
the default font of Skia (maintainer decision, [LIBRARIES.md](LIBRARIES.md)), so they can differ between machines and
need an installed font. Maps need none of that. Smoke, cars and other loops show the image they were placed with. Panels
show the state of the city, not of a window of the game, and are in English unless `locale` asks otherwise.

The painter (module `micropolis-presentation-painter`) draws with the composables of the game (`ImageComposeScene`, no display needed) and is found as a service (`CityPainter`), so
pictures need the game JAR.

## Films

`film` advances the city by `steps` like `step` and writes the map as it moves, with the map effects of the modern
mode, as `<name>.mp4` (H.264) into the report folder (`--report` is required, and `ffmpeg` must be on the `PATH`). It
answers with the path, the number of frames, the length in seconds and the steps taken:

```json
{"command":"film","steps":24,"name":"water","x":30,"y":30,"width":30,"height":20,"zoom":24,"effects":["WATER_SHIMMER","SURF"]}
```

|           Member            |        Default         |                                   Meaning                                   |
|-----------------------------|------------------------|-----------------------------------------------------------------------------|
| `name`                      | seed, week and number  | Letters, digits, `-` and `_`                                                |
| `x`, `y`, `width`, `height` | the whole map          | The tiles to show; all four together                                        |
| `zoom`                      | 16                     | Pixels per tile: 8, 12, 16, 24, 32, 48, 64 or 96                            |
| `effects`                   | those on in a new game | Names of the effects; they need the modern mode                             |
| `fps`                       | 30                     | 1 to 60 frames a second                                                     |
| `speed`                     | `NORMAL`               | Speed of the game; at `NORMAL` four steps are one second                    |
| `time`                      | `12:00`                | Time of day, which `DAY_LIGHT` follows                                      |
| `tool`                      | none                   | A `tool` command (with `"command":"tool"`) applied at the start of the film |

A film has at most 12,288,000 pixels, the whole map at a `zoom` of 32, because a frame takes four bytes a pixel in
several buffers. So 48 shows up to 5333 tiles, 64 up to 3000 and 96 up to 1333.

Disasters and other commands before `film` set the scene. The same input gives the same film on a machine. Skia draws
without a graphics card, so a frame takes a second or two and a few seconds of film take minutes; the shake of an
earthquake belongs to the window and is not filmed. `node website/scripts/generate-clips.mjs` films a clip of each kind
of effect into `build/clips`, several at once.

## Answers and exit codes

Each answer is `{"result":…}` or `{"error":{"title":…,"detail":…}}`, and the session goes on after an error. The
short status `changes` consists of `date`, `funds`, `population`, `demand`, `demandBrakes`, `problems` (the citizens'
complaints) and `unpowered` (zones without power). `demandBrakes` names per zone kind what holds a `demand` of 0 or
less back: `MISSING_STADIUM`, `MISSING_AIRPORT`, `MISSING_SEAPORT`, `FEW_JOBS`, `FEW_CUSTOMERS`, `FEW_WORKERS`,
`HIGH_TAXES`, `RECOVERING` (no brake: still low, but already rising) or `NONE`. `new`, `load`, `tool`, `disaster`, `step` and `status` report only the values that
changed since they were last reported. Commands that change the city also list in `events` what happened in it (at
most 10, the rest is counted in `moreEvents`). `step` also reports `steps`, `stoppedBy` (the stop of `stops` that ended
it, `DONE`, or `STEP_LIMIT` when the session ran out of steps) and, when it stopped for the yearly budget, `budget`.
Members without a value are left out.

```json
{"result":{"outcome":"SUCCESS","changes":{"funds":19500}}}
```

The last line sums up the session:

```json
{"protocol":4,"end":"END_OF_INPUT","commands":2,"rejected":0,"steps":480,"findings":[],"status":{"date":"1900-11",…}}
```

`end` is `END_OF_INPUT`, `QUIT`, `STEP_LIMIT`, `COMMAND_LIMIT`, `CRASH` or `INTERNAL_ERROR`; `status` is left out
after a failure. `report` is the name of the report folder, without where it is, and left out without one.

| Exit code |                                Meaning                                |
|-----------|-----------------------------------------------------------------------|
| 0         | No findings, or only anomalies                                        |
| 1         | Finding: the game crashed, which ends the session, or broke its rules |
| 2         | Internal error of the tester, including unknown options               |

## Findings

The program looks for suspicious states itself, so that a model only has to look when there is something to see. An
answer names the findings that are new since the last one in `findings` (at most 10, the rest is counted in
`moreFindings`), and the last line lists all of them. The city is checked after every step and every command; `--map-check-interval 16` checks the
map (`TILE_VALUES`, `BUILDINGS`, `POWER`), which takes much longer, only once a week of the city and after every
command, for scripted tests that have to be fast. A tester that looks for defects keeps the default.

```json
{"id":"F1","check":"FUNDS","kind":"NEGATIVE","severity":"BROKEN_INVARIANT","week":48,"count":1,"fingerprint":"…","detail":"funds -2"}
```

|      `check`      |     `severity`     |                                       Raised when                                       |
|-------------------|--------------------|-----------------------------------------------------------------------------------------|
| `EXCEPTION`       | `CRASH`            | The game throws, a failed assertion included                                            |
| `TILE_VALUES`     | `BROKEN_INVARIANT` | A tile does not exist                                                                   |
| `BUILDINGS`       | `BROKEN_INVARIANT` | A building sticks out of the map or overlaps another one                                |
| `POWER`           | `BROKEN_INVARIANT` | A zone without power shows an animation that needs power                                |
| `FUNDS`           | `BROKEN_INVARIANT` | The funds are negative                                                                  |
| `POPULATION`      | `BROKEN_INVARIANT` | A population is negative                                                                |
| `SAVE_AND_LOAD`   | `BROKEN_INVARIANT` | After a `step` command, the city saved and loaded again differs from the one played     |
| `FUNDS_JUMP`      | `ANOMALY`          | Within one step the funds change by 10000 or more and by more than half                 |
| `POPULATION_JUMP` | `ANOMALY`          | Within one step the population changes by 2000 or more and by more than half            |
| `SLOW_STEP`       | `ANOMALY`          | One step takes more than 500 ms; anomalies never fail a run, as runners differ in speed |

`week` is the simulation time, `x` and `y` are the tile where there is one. A defect seen again only raises `count`;
a session keeps at most 100 different findings. The `fingerprint` depends only on the check, the kind and the place (a
tile, the code that threw, or a log message), so that another run recognizes the same defect.

A report folder holds:

|       File       |                                             Content                                             |
|------------------|-------------------------------------------------------------------------------------------------|
| `report.md`      | Short description: game version, the replay command and the findings, with verdicts if replayed |
| `session.json`   | Protocol, version and commit of the game, limits of the session                                 |
| `commands.jsonl` | The commands, each written before it runs                                                       |
| `findings.json`  | All findings of the session, rewritten with each new one and at the end                         |
| `before-N.cty`   | The city before command N, which raised a finding; named in the member `city`                   |
| `cityN.cty`      | A copy of a city or terrain sketch the session loaded                                           |
| `crash.txt`      | The stack trace of a crash, named in the member `trace` of its finding                          |
| `result.json`    | The last line of the output                                                                     |
| `*.png`          | The pictures, of findings and of `screenshot` commands                                          |

The folder holds no paths of the computer: in `commands.jsonl` the files of `load`, `save` and `terrain` are renamed to
`cityN.cty`. Cities are small and a session keeps at most 100 findings, so the folder fits into a CI artifact.

## Replaying a report

Run from the folder that holds the report, with the game version that `report.md` names:

```bash
java -cp micropolis-2.3.0.jar micropolisj.presentation.playtest.Playtest --replay report
```

A replay needs no AI. It plays the commands again in `report/replay`, the only place it writes cities to, and judges
every recorded finding as `CONFIRMED` (same fingerprint again) or `NOT_REPRODUCED`. The answer is one line with the
recording and the replaying version and the findings, which are also written to `verdicts.json` and `report.md`:

```json
{"protocol":4,"recorded":{…},"replayed":{…},"findings":[{"id":"F1","check":"BUILDINGS","severity":"BROKEN_INVARIANT","fingerprint":"…","verdict":"CONFIRMED"}]}
```

Only confirmed findings that are no anomalies are defects: then the exit code is 1, otherwise 0, and 2 for a folder
that is no report.

Creating an issue is never part of a session. Before you create one for a confirmed finding, search for its
fingerprint (`gh issue list --state all --search FINGERPRINT`) and put it into the new issue. Unattended runs create
issues only through their CI workflow ([#293](https://github.com/dheid/micropolis/issues/293)).

## Protocol version

The first answer of a session has the member `protocol`, and `help` and the last line name the version too. Raise
`Protocol.VERSION` with every change that stored commands or agent instructions could notice, so that they do not
silently misbehave.

## Token budget

The reference playtest (`micropolis-presentation-playtest/src/test/resources/micropolisj/presentation/playtest/reference-playtest.jsonl`: 20 game
years of a small city with overview, map section, evaluation and budget) reads about 1700 characters of commands and
writes about 8500 characters of answers, roughly 2100 tokens at 4 characters per token (an estimate, not counted with
a model's tokenizer). A test keeps the answers below 10000 characters. The scripted moves of each scenario answer
about 2000 to 3000 characters; its `tokenBudget` covers instructions, answers and the model's own moves, and is the
basis of the CI budget (#293). Reading the instructions and this guide is not part of it.

### Trial run

On 2026-12-13 a fresh AI agent session played `first-town` with only [PLAYTEST_AGENT.md](PLAYTEST_AGENT.md): goal
reached (2,520 citizens) in 5 program runs, about 13,000 tokens with the files it had to read (its own estimate),
under a minute, no findings. It observed that the start was easy, that a later drop of the population from 1,760 to
1,060 was not explained by the game, and that residential demand stayed at its maximum. The first scripted run of
`disasters` found a crash of `MELTDOWN` (an assertion on powered tiles), fixed with these scenarios.
