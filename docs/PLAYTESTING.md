# Headless playtesting

A game session without a window that only advances when told to, so that a tester, human or AI, can play with few
words and replay what happened. It uses the same code paths as the game (`ToolStroke`, `ToolEffect`, `animate()`).

```bash
printf '%s\n' '{"command":"new","seed":42}' '{"command":"step","steps":480}' \
  | java -cp target/micropolis-*.jar micropolisj.playtest.Playtest
```

## Data exchange

Both directions are [JSON Lines](https://jsonlines.org) in UTF-8: a program or model writes one command per line to
the standard input (or a script file) and reads one JSON object per line from the standard output. Member names are
camel case, dates are ISO 8601 (`1900-01`), errors use the member names of
[RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) (`title`, `detail`), and kinds of things are named like the enum
constants of the engine (`ROADS`, `EARTHQUAKE`, `NEED_RES`), never numbered. Only the options of the program itself
are command line arguments. There is no network access and no server: any agent or CI job can call the program
through a shell. The same seed and commands give the same answers, so a saved command file replays a finding.

A line holds one command object, or an array of them to carry out several in one call. After an error the rest of the
array is skipped and counted in `skipped`, so that a step never runs on a half-built city. If any command of a line
cannot be read, nothing of that line is carried out. Unknown members are rejected. Empty lines are skipped.

## Options

|       Option       | Default |                                  Meaning                                  |
|--------------------|---------|---------------------------------------------------------------------------|
| `--max-steps N`    | 1000000 | Simulation steps of the whole session                                     |
| `--max-commands N` | 10000   | Commands of the whole session                                             |
| `--script FILE`    |         | Read the commands from a file (script mode, no model needed)              |
| `--report FOLDER`  |         | Keep the commands (`commands.jsonl`) and the final answer (`result.json`) |

Reaching a limit ends the session cleanly with a final answer. One week of the city takes 16 simulation steps,
a year 768; the budget is due once a year.

## Commands

Each command is an object whose member `command` names it; `help` answers with an example of every one.

|  `command`   |          Other members           |                                                             Meaning                                                              |
|--------------|----------------------------------|----------------------------------------------------------------------------------------------------------------------------------|
| `help`       |                                  | The protocol version and an example of every command                                                                             |
| `new`        | `seed`, `difficulty`?            | Found a city with the given map seed; `EASY` (default), `MEDIUM` or `HARD`                                                       |
| `load`       | `seed`, `file`                   | Load a city; the seed drives all later chance                                                                                    |
| `save`       | `file`                           | Save the city                                                                                                                    |
| `step`       | `steps`, `stops`?                | Advance the city; `stops` lists `DISASTER`, `BUDGET`, `WARNING`, `FUNDS`, `MILESTONE` (default: all but `MILESTONE`, `[]`: none) |
| `tool`       | `tool`, `x`, `y`, `toX`?, `toY`? | Apply a tool, optionally dragging to a second tile                                                                               |
| `query`      | `x`, `y`                         | One tile: building, population density, land value, crime, pollution, growth, power                                              |
| `tax`        | `percent` (0-20)                 | Set the tax rate                                                                                                                 |
| `funding`    | `department`, `percent` (0-100)  | Set the funding of `ROAD`, `FIRE` or `POLICE`                                                                                    |
| `set`        | `option`, `enabled`              | Switch `AUTOBUDGET`, `AUTOBULLDOZE` or `DISASTERS`                                                                               |
| `difficulty` | `difficulty`                     | Change the difficulty                                                                                                            |
| `disaster`   | `disaster`                       | `MONSTER`, `FIRE`, `FLOOD`, `MELTDOWN`, `TORNADO` or `EARTHQUAKE`                                                                |
| `status`     | `full`?                          | What changed since the last answer; `full` gives everything, including a digest of the map                                       |
| `budget`     |                                  | The current budget                                                                                                               |
| `eval`       |                                  | Score, size class, approval, assessed value and the problems citizens voted for                                                  |
| `map`        | `x`?, `y`?, `width`?, `height`?  | Without them an overview, one character per 4 × 4 tiles; with all four a section of at most 1600 tiles                           |
| `quit`       |                                  | End the session                                                                                                                  |

Members with `?` may be left out. The tools are `BULLDOZER`, `WIRE`, `ROADS`, `RAIL`, `PARK`, `RESIDENTIAL`,
`COMMERCIAL`, `INDUSTRIAL`, `FIRE`, `POLICE`, `STADIUM`, `SEAPORT`, `POWERPLANT`, `NUCLEAR` and `AIRPORT`; `QUERY`
is the command `query` instead. Whole structures are built by dragging: `WIRE`, `ROADS` and `RAIL` draw a straight
line, `RESIDENTIAL`, `COMMERCIAL`, `INDUSTRIAL`, `PARK` and `BULLDOZER` fill a rectangle.

A map answers with `rows` of characters and a `legend` that explains them.

## Answers and exit codes

Each answer is `{"result":…}` or `{"error":{"title":…,"detail":…}}`, and the session goes on after an error. The
short status `changes` consists of `date`, `funds`, `population`, `demand`, `problems` (the citizens' complaints) and
`unpowered` (zones without power); `new`, `load`, `tool`, `disaster`, `step` and `status` report only the values that
changed since they were last reported. Members without a value are left out.

```json
{"result":{"outcome":"SUCCESS","changes":{"funds":19500}}}
```

The last line sums up the session:

```json
{"protocol":1,"end":"END_OF_INPUT","commands":2,"rejected":0,"steps":480,"findings":[],"status":{"date":"1900-11",…}}
```

`end` is `END_OF_INPUT`, `QUIT`, `STEP_LIMIT`, `COMMAND_LIMIT`, `CRASH` or `INTERNAL_ERROR`; `status` is left out
after a failure, `report` without a report folder.

| Exit code |                         Meaning                         |
|-----------|---------------------------------------------------------|
| 0         | No findings                                             |
| 1         | Finding: the game crashed; the session ends at once     |
| 2         | Internal error of the tester, including unknown options |

## Protocol version

The first answer of a session has the member `protocol`, and `help` and the last line name the version too. Raise
`Protocol.VERSION` with every change that stored commands or agent instructions could notice, so that they do not
silently misbehave.

## Token budget

The reference playtest (`micropolis-engine/src/test/resources/micropolisj/playtest/reference-playtest.jsonl`: 20 game
years of a small city with overview, map section, evaluation and budget) reads about 1700 characters of commands and
writes about 8500 characters of answers, roughly 2100 tokens at 4 characters per token (an estimate, not counted with
a model's tokenizer). A test keeps the answers below 10000 characters; this is the basis of the CI budget (#293).
