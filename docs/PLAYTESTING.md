# Headless playtesting

A game session without a window that only advances when told to, so that a tester, human or AI, can play with few
words and replay what happened. It uses the same code paths as the game (`ToolStroke`, `ToolEffect`, `animate()`).

```bash
printf 'new 42\nstep 480\n' | java -cp target/micropolis-*.jar micropolisj.playtest.Playtest
```

One command per line on the standard input, one answer per command on the standard output (`map` answers with
several lines). Empty lines and lines starting with `#` are skipped. The same seed and commands give the same
answers, so a saved command file replays a finding.

## Options

|       Option       | Default |                Meaning                |
|--------------------|---------|---------------------------------------|
| `--max-steps N`    | 1000000 | Simulation steps of the whole session |
| `--max-commands N` | 10000   | Commands of the whole session         |

Reaching a limit ends the session cleanly with a final status. One week of the city takes 16 simulation steps,
a year 768; the budget is due once a year.

## Commands

|                      Command                      |                                                                                                         Meaning                                                                                                         |
|---------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `new <seed> [0-2]`                                | Found a city with the given map seed and difficulty level                                                                                                                                                               |
| `load <seed> <file>`                              | Load a city; the seed drives all later chance                                                                                                                                                                           |
| `save <file>`                                     | Save the city                                                                                                                                                                                                           |
| `step <n> [stops]`                                | Advance n simulation steps; stops is a comma list of `disaster`, `budget`, `warning`, `funds`, `milestone` or `none` (default: all but `milestone`)                                                                     |
| `tool <name> <x> <y> [<x2> <y2>]`                 | Apply a tool, optionally dragging to a second tile: `bulldozer`, `wire`, `roads`, `rail`, `park`, `residential`, `commercial`, `industrial`, `fire`, `police`, `stadium`, `seaport`, `powerplant`, `nuclear`, `airport` |
| `query <x> <y>`                                   | Facts about one tile                                                                                                                                                                                                    |
| `tax <0-20>`                                      | Set the tax rate                                                                                                                                                                                                        |
| `funding road\|fire\|police <0-100>`              | Set the funding of a department in percent                                                                                                                                                                              |
| `set autobudget\|autobulldoze\|disasters on\|off` | Switch an option                                                                                                                                                                                                        |
| `level <0-2>`                                     | Change the difficulty level                                                                                                                                                                                             |
| `disaster <name>`                                 | `monster`, `fire`, `flood`, `meltdown`, `tornado` or `earthquake`                                                                                                                                                       |
| `status`                                          | The city in one line                                                                                                                                                                                                    |
| `budget`                                          | The current budget numbers                                                                                                                                                                                              |
| `map [<x> <y> <width> <height>]`                  | The map or a region of it, one character per tile                                                                                                                                                                       |
| `quit`                                            | End the session                                                                                                                                                                                                         |

Map characters: `.` dirt, `~` water, `t` trees, `r` rubble, `f` flood, `!` radiation, `*` fire, `=` road, `-` power
line, `+` rail, `R` `C` `I` zones, `B` other buildings.

## Answers and exit codes

A command that cannot be carried out answers `error …` and the session goes on. The last line is always
`end reason=… commands=… rejected=… findings=…`, followed by the status of the city if nothing failed. The reason is
`eof`, `quit`, `max-steps`, `max-commands`, `crash` or `internal-error`.

| Exit code |                         Meaning                         |
|-----------|---------------------------------------------------------|
| 0         | No findings                                             |
| 1         | Finding: the game crashed; the session ends at once     |
| 2         | Internal error of the tester, including unknown options |

