# 💾 Save file format (`.cty`)

For the curious and for tool builders. A city is a binary file in the classic layout of 27,120 bytes with **big-endian
16-bit integers**, followed by versioned [sections](#sections) since format version 1. Some editions of the original game prepend a 128-byte header; the loader skips it in files of 27,248 to 27,264 bytes (the
upper limit allows padding to a multiple of 128 bytes). A city loaded from such a file is saved with the same header
bytes, so that its edition can read it again: the header followed by the 27,120 bytes of the classic layout, without
padding and without [sections](#sections). Such a city therefore loses the bookings of the running tax year
(section `BDGT`). The game does not interpret the header; a new city has none.

The C++ engine of the GPL release (`MicropolisEngine`, also used by micropolisweb.com) saves files of 51,120 bytes:
the classic layout followed by a map overlay of 24,000 bytes. The overlay is scratch data, so the loader ignores it and
saving writes the format described here. A file of that length that has the signature of the [sections](#sections) after
the classic layout is read as a sectioned file.

The lines that the player draws with chalk are not part of a city file: they last as long as the city is shown, as in
the original, so that the format stays as it is and notes never change a shared city.

| Offset |                         Content                          |
|--------|----------------------------------------------------------|
| 0x0000 | History of residential levels (240 values)               |
| 0x01E0 | History of commercial levels                             |
| 0x03C0 | History of industrial levels                             |
| 0x05A0 | History of crime levels                                  |
| 0x0780 | History of pollution levels                              |
| 0x0960 | History of cash flow                                     |
| 0x0B40 | Miscellaneous values, see [below](#miscellaneous-values) |
| 0x0C30 | Map data, 120 × 100 tiles, stored by columns west → east |
| 0x69F0 | Sections (format version 1 and later)                    |

### Tile numbers

In memory a map cell is 16 bits: the tile number in bits 0 to 14 (`TileConstants.NUMBER_MASK`) and the power flag in bit
15 (`PWRBIT`). In the file the classic layout has room for the numbers up to 1023 (`LOMASK`) only, because bits 10 to 14
hold the flags of the classic game. For a cell with a higher number the classic layout holds a classic stand-in with the
power of the cell, and the section [`XTIL`](#xtil-tile-numbers-above-1023) holds the number. The stand-in is the
attribute `standin` of the tile in `tiles.rc`, and dirt without it; a wide road (1120 to 1132) stands for the normal
road of the same shape (66 to 78, the last two under a power line), so that a classic reader sees a road. With cars
(1184 to 1308, 16 numbers for each of the four images of light and then of heavy traffic) it stands for the normal road
with the same traffic. Version 3.9.0 knows the wide road but not those tiles, so it loads the busy parts of a wide road
as normal roads. A landmark (1152 to 1156) stands for the fountain of a park (840); which landmarks a city has earned is
not stored on its own, because its chronicle holds the city classes it reached.

The numbers of the modern mode start at 1024; 960 to 1023 stay free. 1025 is the tower of the wind plant without blades, which the map only draws and no city holds. The ends of woods (`drawn_tiles.rc`) are not even tiles of the simulation: a file that holds such a number loads dirt there, as for every unknown number. Reserved, so that parallel work does not collide:

|       Numbers        |               For                |                          Issue                           |
|----------------------|----------------------------------|----------------------------------------------------------|
| 1024–1027            | wind power plant (#1231)         | [#398](https://github.com/dheid/micropolis/issues/398)   |
| 1028–1036            | solar power plant                | [#1143](https://github.com/dheid/micropolis/issues/1143) |
| 1040–1048            | school                           | [#1136](https://github.com/dheid/micropolis/issues/1136) |
| 1050–1058, 1060–1068 | the two universities             | [#1138](https://github.com/dheid/micropolis/issues/1138) |
| 1070–1078            | museum                           | [#396](https://github.com/dheid/micropolis/issues/396)   |
| 1080–1088, 1090–1098 | open-air stage, large park       | [#1141](https://github.com/dheid/micropolis/issues/1141) |
| 1100–1108            | city hall                        | [#397](https://github.com/dheid/micropolis/issues/397)   |
| 1110–1118            | train station                    | [#1145](https://github.com/dheid/micropolis/issues/1145) |
| 1120–1151            | wide road                        | [#1144](https://github.com/dheid/micropolis/issues/1144) |
| 1152–1156            | landmarks                        | [#265](https://github.com/dheid/micropolis/issues/265)   |
| 1160–1173            | narrow ends of woods, only drawn | –                                                        |
| 1184–1311            | wide road with cars              | [#1144](https://github.com/dheid/micropolis/issues/1144) |

### Animated tiles

A tile that repeats its images without an end (fire, cars, smoke, radar, fountain, football game, nuclear plant) is
stored as the simulation placed it: as the first image of its loop, except for fire, which starts at a random image.
Which image a map shows at the moment is not part of the city (`TileLoops`, `AnimatedTiles`). Files written by version
3.0.0 and earlier, and by the classic game, hold the image that was shown when the city was saved; they load as before,
and the loop goes on from that image. The explosion after bulldozing ends in rubble and is therefore no loop: the
simulation advances it, and the file holds how far it is.

## Miscellaneous values

The block at 0x0B40 holds 120 big-endian 16-bit values; value `i` lies at offset 0x0B40 + 2 × `i`. Values marked
32 bit take two consecutive values, high word first. Numbers are read from `CityFileCodec.readRecord`; the loader
replaces the values listed in the last column as described in [loading](#loading-and-saving).

| Index  | Width |                      Content                      |                 Loading                  |
|--------|-------|---------------------------------------------------|------------------------------------------|
| 0      | 16    | Unused, written as 0                              | Ignored                                  |
| 1      | 16    | External market, not kept by this edition         | Ignored, written as 0                    |
| 2–4    | 16    | Residential, commercial and industrial population | As stored                                |
| 5–7    | 16    | Residential, commercial and industrial valve      | As stored                                |
| 8–9    | 32    | City time in weeks                                | Negative values set to 0                 |
| 10     | 16    | Crime ramp                                        | Negative values set to 0                 |
| 11     | 16    | Pollution ramp                                    | Negative values set to 0                 |
| 12     | 16    | Land value average                                | Negative values set to 0                 |
| 13     | 16    | Crime average                                     | Negative values set to 0                 |
| 14     | 16    | Pollution average                                 | Negative values set to 0                 |
| 15     | 16    | Game level                                        | As stored                                |
| 16     | 16    | City class, 0 (village) to 5                      | Other values set to 0 (village)          |
| 17     | 16    | City score, 1 to 999                              | Other values set to 500                  |
| 18–49  | 16    | Unused, written as 0                              | Ignored                                  |
| 50–51  | 32    | Funds                                             | Clamped to 0 to 1,000,000,000            |
| 52     | 16    | Auto-bulldoze flag, 0 or 1                        | Non-zero means on                        |
| 53     | 16    | Auto-budget flag, 0 or 1                          | Non-zero means on                        |
| 54     | 16    | Auto-goto flag, 0 or 1                            | Non-zero means on                        |
| 55     | 16    | Sound flag, written as 1                          | Ignored, sound is not stored in the file |
| 56     | 16    | Tax rate in percent, 0 to 20                      | Other values set to 7                    |
| 57     | 16    | Simulation speed, the ordinal of `Speed`          | Unknown values set to normal speed       |
| 58–59  | 32    | Police funding, fixed-point (value / 65,536)      | Clamped to 0 to 1 (0 to 100 %)           |
| 60–61  | 32    | Fire funding, fixed-point (value / 65,536)        | Clamped to 0 to 1 (0 to 100 %)           |
| 62–63  | 32    | Road funding, fixed-point (value / 65,536)        | Clamped to 0 to 1 (0 to 100 %)           |
| 64–119 | 16    | Unused, written as 0                              | Ignored                                  |

The tax year that is booked every week is stored in the section `BDGT` (see below), not here.

## Sections

The classic layout has no room for new data, so it is followed by sections:

|  Size   |                            Content                             |
|---------|----------------------------------------------------------------|
| 8 bytes | Signature, the ASCII text `SECTIONS`                           |
| 2 bytes | Format version, unsigned                                       |
| …       | Sections, each a 4-byte ASCII tag, a 32-bit length and content |

| Version |                          Content                           |
|---------|------------------------------------------------------------|
| 0       | Classic layout only: files of the original game and before |
| 1       | Signature and version, followed by the sections below      |

The game reads every version up to its own and rejects newer ones with a message that asks the player to update.
It skips sections whose tag it does not know, so a new section that older games may ignore keeps the version; a
change that they must not ignore raises it. The sections may take at most 64 KiB. Releases before version 1
reject files with sections, because they only accept the classic sizes; sections must therefore never make a file
27,248 to 27,264 bytes long, which those releases would take for a classic file with a header.

### `BDGT`: the running tax year

The budget books taxes and expenses every week and settles them once a year. The classic layout keeps only the
funds, so a city saved in the middle of a year would lose the bookings of that year. The section holds nine 32-bit
integers:

|            Value             |                              Content                               |
|------------------------------|--------------------------------------------------------------------|
| Tax fund                     | Taxes collected so far, 48 times the yearly amount at most         |
| Road, fire and police escrow | Maintenance booked so far, three negative values in this order     |
| Cash flow                    | Net change of the funds in the last year                           |
| Tax effect                   | Tax rate the demand reacts to, 0 to 20                             |
| Road effect                  | Condition of the roads after the latest funding, 0 to 32           |
| Police and fire effect       | Strength of the stations after the latest funding, 0 to 1,000 each |

A file without the section starts with nothing booked, full effects and the tax effect of the tax rate, as the
classic game loads a city. The numbers the budget expects for the running year (population, road and rail tiles,
stations) are never stored: the loader counts them from the map and the history. The loader clamps values out of range and ignores values that a newer game appends to the
section.

### `XTIL`: tile numbers above 1023

Releases without this section skip it and load the stand-ins.

|     Size     |                            Content                             |
|--------------|----------------------------------------------------------------|
| 4 bytes      | Number of entries, at most 12,000                              |
| 4 bytes each | Entry: index of the cell (`x * 100 + y`), then its tile number |

The entries are sorted by index; a city without such cells has no section, and it comes before the chronicle. The loader
takes an entry only if its index lies on the map and its number is above 1023 and of a tile the game knows; otherwise the
cell keeps its stand-in. A section whose length does not fit its count is damaged. A city that is saved with the 128-byte
header of a classic edition has no sections and therefore keeps only the stand-ins.

### `CHRN`: the chronicle

The important moments of the city, which the side panel lists (town, city and the like, first
buildings, disasters, solved problems, a budget back in surplus, raised and lowered taxes):

|        Value        |                                            Content                                             |
|---------------------|------------------------------------------------------------------------------------------------|
| Flags, 32 bits      | Bit _n_: the unique moment with code _n_ happened before, without an entry; bit 31: in deficit |
| Number of entries   | 16 bits, 200 at most                                                                           |
| Entry, 5 bytes each | Code of the kind (8 bits) and city time in weeks (32 bits), oldest first                       |

The codes are those of `ChronicleEvent`: 1 founding, 2 to 6 town to megalopolis, 7 to 9 first seaport, airport and
stadium, 16 to 21 tornado, earthquake, flood, monster, meltdown and fire, 24 budget surplus, 32 to 38 solved crime,
pollution, housing, taxes, traffic, unemployment and fires, 40 and 41 taxes raised and lowered (modern mode). A code is never used again for another kind.

A file without the section loads with an empty chronicle, and what the city has already (its size and its first
buildings) counts as past. The loader rejects a section that is too short or claims more than 200 entries, leaves out
entries with unknown codes, sets negative times to 0 and ignores what follows the entries. The writer puts the section
last and appends zero bytes where the file would otherwise be 27,248 to 27,264 bytes long (see above).

### `TRAF`: the traffic history

The series of the traffic graph has 240 values, the newest first, as the other series of the history. The classic
layout has no room for it, so the section holds 240 unsigned bytes, 0 to 255 each.

The writer writes the section only when one value is not 0, so that a classic city and a new city keep the bytes they
always had. It comes before the chronicle, which stays last. A file without the section loads with an empty series.
The loader rejects a section shorter than 240 bytes as damaged and ignores what follows the 240 values. Releases before
the section skip it (a new section keeps the format version), so they load the city without its curve.

### `POWR`: the power history of the modern mode

The history keeps the share of the power capacity in use at every census, 240 percentages with the newest first, as the
other series. The section holds 240 unsigned bytes, 0 to 100 each.

The writer writes the section only for a city of the modern mode and only when one value is not 0, so that a classic
city keeps the bytes it always had. It comes before the chronicle. A file without the section loads with an empty series.
The loader rejects a section shorter than 240 bytes as damaged, reads values above 100 as 100 and ignores what follows
the 240 values. Releases before the section skip it.

### `LOAN`: the loan of the modern mode

A city of the modern mode with the rule `MUNICIPAL_LOAN` may borrow money. The section keeps what it owes, so that
saving and loading cannot cancel a debt. It holds two 32-bit integers:

|      Value       |                                         Content                                         |
|------------------|-----------------------------------------------------------------------------------------|
| Debt             | The money to repay, 0 to 1,000,000                                                      |
| Accrued interest | The sum of the debts of the weeks of the running tax year, which the settlement charges |

The writer writes the section only when one of the two values is not 0, so that a city without a loan, a classic one
included, keeps the bytes it always had. A file without the section loads with no debt. A debt is loaded whatever the
mode and the rules of the file say, because it outlives the rule: switching the rule off cancels nothing. The loader
rejects a section shorter than 8 bytes, sets negative values to 0, limits the debt to 1,000,000 and the accrued interest
to 1,000,000 times the 48 weeks of a year, and ignores what follows the two integers. Releases before the section skip
it (a new section keeps the format version), so they load the city without its debt.

### `GOAL`: the goals of free play

In the modern mode the player may choose goals for the city, which the yearly evaluation judges. The section holds the
version of its layout, 1, as a 32-bit integer and then five 32-bit integers for each chosen goal:

|      Value      |                                          Content                                           |
|-----------------|--------------------------------------------------------------------------------------------|
| Goal            | The number of the goal (`CityGoal.getNumber()`)                                            |
| Years met       | The years in a row in which its condition held                                             |
| Reached         | 1 once the city has reached the goal, otherwise 0                                          |
| Peak population | The most people who lived in the city before it fell, 0 to 2,000,000, 0 below 2,000 people |
| Fallen          | 1 while the population is recovering from a fall of 20 % or more below the peak            |

The numbers are 1 `RELIABLE_POWER`, 2 `BIG_CITY`, 3 `BALANCED_BUDGET`, 4 `FULL_TREASURY` and 5 `RECOVERY`; they never
change. The writer writes the section only when a goal is chosen, whatever the mode, because the goals rest in the
classic mode; every other city keeps the bytes it always had. A file without the section loads without goals. The loader
rejects a section that breaks off, drops goals it does not know and goals listed again, sets negative values to 0 and
limits too large ones. It ignores a section of a newer version. Releases before the section skip it.

### `RUNS`: the run of a city

A city that the player founded, or a started scenario, has a run, which the highscores count
([HIGHSCORES.md](HIGHSCORES.md)). The section keeps it, so that a run may take many evenings. It holds:

|   Value    |  Size  |                                            Content                                             |
|------------|--------|------------------------------------------------------------------------------------------------|
| Version    | 32 bit | The version of this layout, 1                                                                  |
| Id         | 64 bit | Tells two runs apart                                                                           |
| Start      | 32 bit | The number of the start (`RunStart.getNumber()`): 0 new map, 1 scenario, 2 weekly, 3 challenge |
| Seed       | 64 bit | The seed the city started with                                                                 |
| Start week | 32 bit | The city time at the start                                                                     |
| Level      | 32 bit | The difficulty at the start, 0 to 2                                                            |
| Mode       | 32 bit | The code of the mode at the start, as in `MODE`                                                |
| Rules      | 64 bit | The rules that were on at the start, with the bits of `MODE`                                   |
| Aids       | 64 bit | Bit *n* set when the run used the aid with number *n* (`RunAid.getNumber()`)                   |
| Years      | 32 bit | The number of years that follow                                                                |
| Per year   | 2 × 32 | The population and the rating of the yearly evaluation, the oldest year first                  |

The aids are 0 `FUNDS_KEYWORD`, 1 `WENT_BACK`, 2 `EASIER_LEVEL`, 3 `CHANGED_RULES` and 4 `MODS`. The writer writes the
section only for a city with a run, before `CHRN`; every other city keeps the bytes it always had. A file without the
section loads without a run. The loader keeps the bits of aids it does not know and writes them again, and such a run
counts as one with aids. It drops rules it does not know, sets a negative start week, population or rating and a
negative number of years to 0, limits the level to 2 and the rating to 1,000, keeps the first 100 years and ignores
what follows the years. It drops the run if the start or the mode is unknown or a newer game wrote it in another layout,
and rejects a section that is shorter than what it says it holds. Releases before the section skip it, so a city saved
by one has no run any more. The file proves nothing, because anyone can edit it; a published score is checked by
playing its moves again.

A checkpoint keeps the run among the values of the city. Bringing the played city back to a moment takes the start and
the years of the moment, or those of the played run if the moment keeps none, and drops years that had not been closed
by then. The aids of the run played until then stay, and going back is added to them. A city that plays without a run
gets none from a moment.

### `SCEN`: the running scenario

A city that plays one of the [scenarios](../README.md#scenarios) has to remember which one, when its disaster
strikes and when it is judged, because a player may save in the middle of it and continue later. The section holds
four 32-bit integers:

|      Value       |                              Content                               |
|------------------|--------------------------------------------------------------------|
| Scenario         | Number of the scenario, 1 to 9                                     |
| Disaster running | 1 while the disaster of the scenario can still strike, otherwise 0 |
| Disaster weeks   | Weeks until it strikes, 0 to 96                                    |
| Deadline weeks   | Weeks until the city is judged, 0 to 1,440                         |

A file without the section plays no scenario, which is what every city built by the player does. The loader drops a
scenario number it does not know (the numbers up to 8 are those of the original game; 9 is
Berlin, which the original does not have and older versions of this game drop), so such a city keeps playing without a verdict instead of being refused, and
clamps both counters into the ranges above.

### `MODE`: the mode of the game

A city is played as the original game or in the modern mode. The section holds a 32-bit and a 64-bit integer. Every city
writes it, a classic one too, because a file without it plays in the modern mode; releases up to 3.4 wrote it only for
a modern city.

| Value |                                     Content                                     |
|-------|---------------------------------------------------------------------------------|
| Mode  | Code of the mode, 0 classic, 1 modern                                           |
| Rules | 64-bit integer, bit *n* set when the rule of the modern mode with bit *n* is on |

The bits are those of `CityRule.getBit()`, one line per bit, so that rules added at the same time do not conflict:

- 0: `DECAYING_POWER_CROSSINGS`
- 1: `EXACT_QUERY_NAMES`
- 2: `EARTHQUAKE_NOTICE`
- 3: `GAUSSIAN_POLLUTION`
- 4: `ROAD_BOUND_COVERAGE`
- 5: `CHEAPEST_ROUTES`
- 6: `CONGESTION_COSTS`
- 7: `VISITS_DRIVE_GROWTH`
- 8: `RAILS_COUNT_AS_ROADS`
- 9: `MUNICIPAL_LOAN`
- 10: `RAIL_CAPACITY`
- 11: `FULL_DESTINATIONS`
- 12: `RAIL_NOISE`
- 13: `WORKING_LANDMARKS`
- 14: `STEADY_ZONES`
- 15: `PORT_TRADE`
- 16: `HOUSES_GROW_INTO_BLOCKS`
- 17: `SEPARATE_SERVICE_PLOTS`
- 18: `HOUSING_FROM_DEMAND`
- 19: `EXACT_SURVEYS`
- 20: `FIRE_CONTAINMENT`
- 21: `SHARED_SHORTAGE`
- 22: `PROTECTED_REACTORS`
- 23: `VALUED_PUBLIC_BUILDINGS`
- 24: `RADIATION_CLEANUP`
- 25: `NEAREST_POWER_FIRST`
- 26: `SLOW_CITY_CENTER`
- 27: `UNEMPLOYMENT_CRIME`
- 28: `POWER_FLOWS_AT_ONCE`
- 29: `TRIPS_USE_ALL_ROADS`
- 30: `DEMAND_TURNS_QUICKLY`
- 31: `REACHABLE_DESTINATIONS`
- 32: `LANDMARKS_LIFT_AT_ONCE`
- 33: `ZONES_NEED_ROADS`
- 34: `SERVICES_ATTRACT`
- 35: `BUILDINGS_FOLLOW_NEIGHBORHOOD`
- 36: `SEA_TRADE_NEEDS_WATER`
- 37: `INDUSTRIAL_CLUSTERS`
- 38: `FAIR_TAXES_ACCEPTED`
- 39: `RUINED_ZONES_REGROW`
- 40: `LOSSES_COUNT_BY_SHARE`
- 41: `STEADY_SERVICES`
- 42: `POLLUTION_AT_HOMES`
- 43: `CAREFUL_PILOTS`
- 44: `FOUNTAINS_ARE_GREEN`
- 45: `SEPARATE_POWER_GRIDS`
- 46: `DISTRICT_CENTERS`
- 47: `DISASTER_RESPITE`
- 48: `FIRE_PREVENTION`
- 49: `GREEN_FILTERS_POLLUTION`
- 50: `PURPOSEFUL_MONSTER`
- 51: `TORNADO_TRACK`
- 52: `STEADY_COURSES`
- 53: `WIND_POWER`
- 54: `SOLAR_POWER`
- 55: `CULTURE`
- 56: `CITY_HALLS`
- 57: `TRAIN_STATIONS`
- 58: `WIDE_ROADS`
- 59: `WALK_TO_STATIONS`
- 60: `LANDMARK_REWARDS`
- 61: `WIND_DRIFTS_POLLUTION`
- 62: `WIND_SPREADS_FIRE`

Bit 63 is the only one still free; a further rule after it needs a wider field.

Only the rules that are on are stored, so a rule that a later release adds is off in a city saved before: a saved city
never changes its rules by an update. A section of 4 bytes, without the rules, loads with none on, and bits of
unknown rules are dropped.

A file without the section plays in the modern mode with every rule off (`GameMode.DEFAULT`, maintainer decisions of
2026-12-21): it gets the modern look, while its simulation stays that of the original, so that it develops as before.
These are the scenarios, the sample cities, the files of the classic editions and the classic cities of earlier
releases; a scenario takes the mode of its file whatever the player chose for new cities. Only the code 0 is the
classic mode; a code this game does not know plays modern too. A city that was loaded from a file with the 128-byte
header of a classic edition is saved without sections and therefore loses the mode, as it loses the section `BDGT`, so
it opens in the modern mode again.

## Timeline file

The earlier moments of a city and their branches (`TimelineFile`) do not fit into the city file: compressed, they can
take 2 MB, while its sections may take 64 KiB and older games reject a longer file. They belong into a file of their
own next to the city file, which may be deleted at any time. The game names it like the city file, with the ending
`.history` instead (`PlayedHistory`), writes it on every save and deletes it when there is no moment to keep.
Every autosave has one too, which moves along as newer autosaves push it back and is read when the autosave is opened.

|   Size   |                                  Content                                   |
|----------|----------------------------------------------------------------------------|
| 4 bytes  | Signature, the ASCII text `MPHS`                                           |
| 2 bytes  | Format version, unsigned, 2; 1 in the games that did not number layouts    |
| 32 bytes | SHA-256 of the city file the timeline belongs to; another city ignores it  |
| …        | The rest, compressed with DEFLATE (zlib format): the moments, the branches |

The moments are a 32-bit count, 78 at most, and for each its kind (`MomentKind`, as `DataOutput.writeUTF`), the city
time, the population and the checkpoint (`CheckpointCodec`): the number of the layout of its state (32 bits), the
64-bit seed of the generator, the values of the city (length, then the block of miscellaneous values and the sections)
and the state (count, then 32-bit integers), which `Checkpointed.sync` of the parts of the city defines in the order of
the layout. A moment keeps the layout it was taken in, so a file may hold several.

| Layout |    `StateLayout`     |                                   Adds                                    |
|--------|----------------------|---------------------------------------------------------------------------|
| 1      | `TIMELINES`          | The state of the first timeline files (#1151)                             |
| 2      | `STATION_LISTS`      | The stations each fire and police coverage spreads (#1185)                |
| 3      | `VISITS`             | The visits of the trips (#1242)                                           |
| 4      | `LOAN`               | The debt and the accrued interest of the loan (#1186)                     |
| 5      | `TRAFFIC_TREND`      | The averages that tell whether the traffic rises (#1273)                  |
| 6      | `TRIP_CENSUS`        | The counts of how the trips of the zones ended (#1274)                    |
| 7      | `TRAFFIC_HISTORY`    | The series of the traffic average in the history (#1280)                  |
| 8      | `TRIP_HISTORY`       | The share of the trips that arrived the year before (#1275)               |
| 9      | `WORKING_COUNTERS`   | The counts of the stadiums, seaports and airports with power (#1306)      |
| 10     | `CITY_CENTER`        | Whether the center of the city was computed from zones (#1312)            |
| 11     | `COASTAL_SEAPORTS`   | The count of the seaports that touch water (#1399)                        |
| 12     | `RAIL_TRAFFIC`       | The traffic of the rails, which shared the cells of the roads before      |
| 13     | `POWER_SUPPLY`       | The capacity of the power plants and its use (#1286)                      |
| 14     | `DEMAND_BRAKES`      | What holds the demand of each zone kind back (#1292)                      |
| 15     | `POWER_HISTORY`      | The series of the power use in the history (#1288)                        |
| 16     | `EARLIER_VOTES`      | The votes on the problems of the evaluation before (#1294)                |
| 17     | `GREATEST_LOSS`      | What cost the score the most points besides the problems (#1381)          |
| 18     | `PROBLEM_GROWTH`     | The tax rate, workplaces and homes of the year a problem appeared (#1317) |
| 19     | `TAX_RATE`           | The tax rate of the year before, for the chronicle (#1296)                |
| 20     | `DISASTER_RESPITE`   | When the last disaster struck by chance (#1300)                           |
| 21     | `ZONE_POWER_COUNTS`  | The counts of the zones with and without power of the last weeks (#1400)  |
| 22     | `WIND_PLANTS`        | The count of the wind power plants (#398)                                 |
| 23     | `SOLAR_PLANTS`       | The count of the solar power plants (#1143)                               |
| 24     | `MUSEUMS`            | The count of the museums and the culture coverage (#396)                  |
| 25     | `TRAIN_STATIONS`     | The count of the train stations (#1145)                                   |
| 26     | `CULTURE_BUILDINGS`  | The counts of the open-air stages and large parks (#1141)                 |
| 27     | `CITY_HALLS`         | The count of the city halls and the halls that are centers (#397)         |
| 28     | `GOALS`              | The goals the player chose and the progress towards them (#1405)          |
| 29     | `LAND_VALUE_DECLINE` | The land value at the last year turn and the falling years (#1336)        |

Files of version 1 name no layout, although #1185 and #1242 inserted parts into the state. The game reads each of their
checkpoints in the newest of the layouts 3, 2 and 1 from which a city can be restored; a wrong layout fails, because the
parts after an inserted one no longer find the lengths they expect and the state does not end where the city does.

**Rule for new state**: a part added to a checkpoint gets a new `StateLayout` constant with the next number and is
synced through `StateCursor.since`, which lets it start empty when a checkpoint of an earlier layout is restored. It may
sit anywhere in the order, but never unguarded, because every part after it would be read shifted; layouts are never
renumbered or removed. `EarlierLayoutsTest` reads a fixture of every layout (`layout-<number>.checkpoint.gz`, a
gzipped checkpoint of `BusyCities.town()` written by the game that introduced the layout), so a new layout needs its
fixture and a part inserted without one breaks the test.

A timeline file this game cannot read, because it is damaged or a newer game wrote it, is moved aside as
`.history.unreadable` (then `.history.unreadable-2` and so on) when the city is opened, so that the next save does not
replace it.

The branches are a 32-bit count, 1 to 3, the place of the played one and for each its number, the count of its
moments and their places among the moments.

## Moves file

The moves of the run of a city (`MoveFile`) let a run that was saved and closed still be replayed from its first week.
The game names the file like the city file, with the ending `.moves` added, writes it with every save and autosave and
deletes it when the city has no run or its log is closed. It may be deleted at any time; the city stays as it is. It
holds no name, path or time of day.

|   Size   |                                  Content                                  |
|----------|---------------------------------------------------------------------------|
| 4 bytes  | Signature, the ASCII text `MPMV`                                          |
| 2 bytes  | Format version, unsigned, 1                                               |
| 32 bytes | SHA-256 of the city file the moves belong to; another city ignores them   |
| …        | The run as `MoveCodec` writes it, which is what a submitted run holds too |

The run is compressed with DEFLATE (zlib format), at most 1 MiB compressed and 10 MiB unpacked. A *number* below is
written in seven bits to a byte, the lowest first, with the highest bit set on all but the last byte; a *signed number*
n is the number 2n for n ≥ 0 and -2n - 1 below. Unpacked it holds:

|              Size               |                                 Content                                  |
|---------------------------------|--------------------------------------------------------------------------|
| 1 byte                          | Layout of the content, 1                                                 |
| number                          | Number of the simulation (`SimulationVersion`)                           |
| number                          | How the run started (`RunStart`)                                         |
| 1 byte                          | Classic number of the scenario, 0 without one                            |
| 8 + 8 bytes                     | Seed and id of the run                                                   |
| 1 + 1 bytes                     | Difficulty and mode at the start                                         |
| 8 bytes                         | Rules of the modern mode at the start, the bits of the `MODE` section    |
| number                          | Frames the simulation ran after the last move                            |
| number                          | Count of the moves, 200,000 at most                                      |
| number, 1 byte, … for each move | Frames since the move before, the kind of the move and what the kind has |

| Kind |                                      Move and what follows                                      |
|------|-------------------------------------------------------------------------------------------------|
| 1    | Tool: its number, start column and row and the way to the end (signed numbers), 1 byte straight |
| 2, 3 | Undo, redo                                                                                      |
| 4    | Options: auto bulldoze, auto budget, auto go, speed, no disasters, level, mode, rules (8 bytes) |
| 5    | Rates: tax rate (signed number), funding of roads, police and fire (64-bit floating point)      |
| 6    | Loan: the amount (signed number)                                                                |
| 7    | Disaster: its number                                                                            |
| 8    | Key word                                                                                        |
| 9    | Checkpoint captured                                                                             |
| 10   | Checkpoint captured before a disaster                                                           |
| 11   | City opened again: the seed (64 bits) and the 32 bytes of the SHA-256 of the opened city        |

The numbers of tools, speeds and disasters are those of the lists in `MoveCodes`; new values are added at their end,
and no number is ever changed or used again. A file with anything else, beyond these limits or longer than the 60 years
that a replay follows is refused as a whole.

The log of a run goes on when its city is opened, if the file belongs to the city, has the number of this simulation
and starts like the run that the city file holds. The number of the simulation rises only when old records give another
result, so another version of the game alone closes nothing. Otherwise, and after the city went back to an earlier
moment, by time travel or by an older file (`seenRuns` below), the run goes on for the local list, but it can no longer be replayed.

## Highscore file

`scores.json` in the folder of the game (`~/.micropolis`) keeps the results of the player (`ScoreFile`). It is JSON:
`version` (1) and `entries`, each with `runId`, `board` (`category`, `subject`, `mode`, `level` as `EASY`, `MEDIUM` or
`HARD`, `aided`), `value`, `day` (ISO 8601), `cityName`, `course` (the points of every year) and, optionally,
`origin` (`start`, the name of how the run began, and its `seed`) and `facts`, what the city was like when the result
was reached (`RunFacts`): `population`, `rating` (0 to 1000), `approval` (percent), `funds`, `debt`, `taxRate`
(percent), `disasters` (those the chronicle noted since the start of the run, so at least that many), `disastersOn`,
`worstProblem` (name, such as `TRAFFIC`), `aids` (names, such as `WENT_BACK`; unknown ones are ignored) and
`gameVersion`. Each member of `facts` is optional.

Beside `entries`, `challenges` holds the targets of the challenges of a friend that the player took up, at most for the
last 200 runs and left out while there is none. Each has `runId`, `category`, `target` (points or weeks) and `told`
(the player was told that it is reached). A damaged `challenges` member is dropped without losing the results.

`seenRuns` holds how far the runs had come, for the last 200 runs, the one saved longest ago first, and is left out
while there is none. Each has `runId` and `years` (1 to 100), the number of years the run had closed; it is taken down
after each successful save and autosave and never falls. A city opened from a file, an autosave included, whose run has
closed fewer years gets the aid `WENT_BACK`, as after time travel. It is a help for honest players, not a protection:
a player who never saves, deletes the file or opens a file of the same year goes unnoticed. A damaged `seenRuns` member
is dropped without losing the results.

`submissions` holds the results that were sent to the online highscores and is left out while there is none. Each has
`runId`, `board`, `value`, `id` (the UUID of the publication), `deletionKey` (64 hex digits, which lets the player
remove the run again) and `state`: `UNCONFIRMED` (not known whether it arrived), `TAKEN` (the server has it), `LISTED`,
`REFUSED`, `UNANSWERED` (no answer can be expected any more) or `REMOVING` (the server took the request to remove it;
the publication is dropped once the status of the run is gone); an unknown state is read as `UNCONFIRMED`. `sent` is the
day it was last sent, the request to remove it included, or, for one that had none, first found waiting, in UTC as
`2026-12-25`, and `reason` the refusal reason of a `REFUSED` one as the checker names it; both are left out where there
is none, and a `reason` that is no name of capital letters and underscores is dropped. A game from before the states
`LISTED`, `REFUSED`, `UNANSWERED` or `REMOVING` reads them as `UNCONFIRMED`, keeps the deletion key and drops `sent` and
`reason` when it writes the file; it may then send the same publication again, under the same `id`, which makes no
second entry. They stay when their result leaves `entries`. A damaged one is dropped alone, without its neighbors or the
results. An older game that writes the file drops the member and with it the deletion keys.

Beside the file, the folder `scores` holds the records of the runs that can still be sent:
`<run id>-<category>.moves` is the record at the moment the result entered the list, in the format of the moves of a run,
and an empty `<run id>-<category>.closed` says that its log was closed; the category is written like
`after-10-years`. At most 50 records are kept ([HIGHSCORES.md](HIGHSCORES.md#what-the-game-keeps-and-sends)).

The folder `online-lists` holds copies of the [online lists](HIGHSCORES.md#what-the-game-reads) as they were received,
in the folders of the server; it can be deleted at any time.

Later parts are added as further members, which must be optional, because older files do not have them; unknown
members are ignored (and lost when an older game writes the file again). The version is raised only if an older game
must not read the file. The file is untrusted input: more than 5 MiB are not read, and a file that is damaged, too
large or of an unknown version is renamed to `scores.json.unreadable-<date>` and never overwritten.

## Loading and saving

City files are untrusted input. The loader rejects files of any other size or with damaged sections, reads no more
than it needs, and replaces values the game can never produce: numbers out of range are reset
or clamped, and unknown tiles or zones sticking out of the map become dirt.

Saving writes a temporary file next to the target and moves it over the target when it is complete, so a failure
never damages the previous save. Autosaves use the same format.

The rules for changing the format are in [AGENTS.md section 6.2](../AGENTS.md#62-save-files-and-settings).
