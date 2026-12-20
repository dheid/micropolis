# Scenario cities

Except for `berlin.cty`, the `.cty` files in this folder are the scenario cities of the original game, taken unchanged from the GPL release and
only renamed from `snro.111` … `snro.888` to the name of their scenario. `snro.333`, the Hamburg scenario of 1944, is
left out (maintainer decision).

- Source: [SimHacker/micropolis](https://github.com/SimHacker/micropolis), folder `micropolis-activity/res`, commit
  `c98f6b08519887b450d9be198bfca5237aab6d0c`
- Copyright (C) 1989-2007 Electronic Arts Inc.
- Licence: GPL-3.0 with the additional terms of the release, which grant no trademark rights (see `LICENSE` and
  `README.md` of this project)

The rules of each scenario (start year, funds, event and goal) come from the C source of the same release:
`src/sim/s_fileio.c` (`LoadScenario`), `src/sim/s_sim.c` (`SimLoadInit`), `src/sim/s_disast.c` (`ScenarioDisaster`) and
`src/sim/s_msg.c` (`DoScenarioScore`). They are pinned by `ScenarioRulesTest` in the engine.

## Berlin

`berlin.cty` is own work of this project under GPL-3.0, not part of the original game. It is generated from the playtest
scripts in `micropolis-presentation-playtest/src/test/resources/berlin/` ([rebuild
commands](../../../../../docs/BERLIN.md#files-and-how-to-rebuild-them)). Its water and parks are a *Produced Work* of
[OpenStreetMap](https://www.openstreetmap.org) data under the
[ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/): © OpenStreetMap contributors.
