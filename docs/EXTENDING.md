# Adding features

Where to change the code to add a tool, a building type, a disaster or an overlay. The guide lists the places that exist
today and adds no extension point: an event bus, service loading or plugin interface waits for a feature that needs it
(AGENTS.md 5.6, KISS and YAGNI). Work test first (AGENTS.md 5.4) and check the change as described in AGENTS.md
section 3; the rules for strings, architecture and suppressions apply as everywhere.

Mods are the planned way to change the game without touching its code: pictures, sounds, texts, balancing values,
scenarios, buildings and Lua scripts. [MODS.md](MODS.md) holds their design; until its issues land, everything goes
through the places below.

A place that is unreasonably hard to extend gets an issue of its own (labels and milestone: CONTRIBUTING.md, section 1),
named in the pull request; see [Known friction](#known-friction).

## Add a tool

Example: a `TREES` tool that plants one tree per tile like the park tool, but never a fountain. It needs no new tiles.
Take [`ParkTool`](../micropolis-gameplay/src/main/java/micropolisj/gameplay/tool/ParkTool.java) as the model; the
other strokes are `RoadTool`, `WireTool`, `ZoneTool` and `BuildingTool` (a building from one center tile).

1. **Test first** in `micropolis-gameplay/src/test/java/micropolisj/gameplay/tool/` (`TownFixture.flatCity(seed)`, then
   apply the tool): a tree appears on dirt and costs the tool's cost; a built-on tile is refused without charge. See
   `ToolInformationTest` for the style. `ToolGoldenMasterTest` runs every constant of `MicropolisTool`, so its
   expectation changes with the new tool; explain that in the PR.
2. **The stroke**: a class `TreesTool extends ToolStroke` in `micropolisj.gameplay.tool`. Compute the effect in
   `apply1(ToolContext)` with `eff.spend`, `eff.setTile` and `eff.block`, never on the map directly, so that preview
   and apply stay the same (AGENTS.md 6.1). Randomness only through `getTarget().getRandom()`. A tool that draws a line
   also belongs into `BuildFeedback.isLine` (client), or a short stroke bounces like a building.
3. **The constant**: add the cost as a constant of `Tunable` and as a row of [MODS.md](MODS.md#the-balancing-values), so that
   a city can change it, and `TREES(size, Tunable.TREES_COST)` to
   [`MicropolisTool`](../micropolis-gameplay/src/main/java/micropolisj/gameplay/tool/MicropolisTool.java) with a
   `beginStroke` that returns the stroke. Tools of size 3 and more build around the pointed tile.
4. **The tool bar**: a row entry in `ToolPaletteModel.TOOL_ROWS` (`micropolis-presentation-client`) and the key order in
   `ToolKeys.ORDER` (client), through which the keys X and Z step. An optional hold key is `main.hold.TREES.shortcut` in the
   strings.
5. **The strings** (`micropolis-presentation-client/src/main/resources/strings/GuiStrings*.properties`, all ten locales,
   AGENTS.md section 4, item 5): `tool.TREES.name`, `.tip`, `.border` and `.bgcolor` (cursor colors, read by
   `ToolCursorPalette`), and `.icon`, `.selected_icon` and `.flat_icon` for the tool bar button. A missing icon falls
   back to `/game-images/icons/trees.png`, which must exist then. Icons follow
   [docs/UI_GUIDELINES.md](UI_GUIDELINES.md).
6. **The sound** (optional): a line in `ToolSoundFiles` (`micropolis-presentation-client`) and the file
   `sounds/tool-<name>.wav`; a tool without an entry is silent. A sound of the modern mode goes through
   [Add a sound](#add-a-sound).
7. **The playtest**: `Help` lists `MicropolisTool.values()` by itself; add the name to the list in
   [docs/PLAYTESTING.md](PLAYTESTING.md) and use the tool in a playtest to see it drawn (`/play-check` in Claude Code).
8. **Docs**: `rg -w SEAPORT docs README.md` finds the places that list all tools; add the new one there.

A building tool needs more: the building's tiles in `micropolis-foundation/src/main/resources/graphics/tiles.rc`
and its constants in `TileConstants`, then `new BuildingTool(target, this, xpos, ypos, TileConstants.X)` in the
`beginStroke`. See [Add a building type](#add-a-building-type).

## Add a building type

Example: the seaport (`PORT`), the simplest zone with a behavior of its own.

1. **Tiles**: the sprite rows and the center tile in `tiles.rc`, the center tagged
   `(zone)(building=4x4)(behavior=SEAPORT)(description=#13)`; the center constant in `TileConstants`; the name of the
   `description` number as `zone.<n>` in `StatusMessages*.properties` (all locales). Do not renumber tiles, because
   saves store them ([SAVE_FORMAT.md](SAVE_FORMAT.md)). A building of the modern mode takes its numbers from the
   [table of reserved numbers](SAVE_FORMAT.md#tile-numbers), from 1024 up.
2. **Behavior**: a class `Seaport extends BuildingBehavior` in `micropolisj.gameplay.building` with `apply()`
   (power check, census count, repairs, sprites) and its entry in the table of `MapScan`, keyed by the `behavior=` name
   of `tiles.rc`. A building without behavior (a plain tile) needs no class.
3. **Census**: a new count is a constant of `CensusCounter` that other classes read through `CensusView`.
4. **Tool**: a `BuildingTool` constant in `MicropolisTool` ([Add a tool](#add-a-tool)).
5. **Tests**: the behavior in `micropolis-gameplay/src/test/java/micropolisj/gameplay/building/`;
   `EngineGoldenMasterTest` and `DeterministicSimulationTest` pin the simulation, so a deliberate change updates them.
   New tiles also change the rendering pictures of `micropolis-presentation-compose` (`src/jvmTest/resources/rendering/`).

## Add a building of the modern mode

A building that the original does not have, offered only while its rule is on. Models: the wind power plant
([#398](https://github.com/dheid/micropolis/issues/398)), one tile with behavior `WIND`, and the solar power plant
([#1143](https://github.com/dheid/micropolis/issues/1143)), 3 by 3 tiles with behavior `SOLAR`; search for
`SOLAR_PLANT`, `SOLAR_POWER` and `MicropolisTool.SOLAR` to see every place. The museum
([#396](https://github.com/dheid/micropolis/issues/396), behavior `MUSEUM`) is the model of a building that is no power plant
and acts on its surroundings. With the rule off the tool is not offered and refuses, a
building that already stands keeps working.

Tiles and pictures:

1. `graphics/tiles.rc` (`micropolis-foundation`): numbers from the [table of reserved numbers](SAVE_FORMAT.md#tile-numbers),
   from 1024 up, at the end of the file. The center tile carries `(zone)(building=...)(behavior=...)`, `(conducts)` if
   power passes, `(description=#<n>)` with a free number, and `(standin=...)` if a classic file shall not show dirt.
2. `TileConstants`: the center constant. A building larger than one tile takes the numbers around the center row by
   row (center at `first + width + 1`), and its other tiles carry `(conducts)` if power passes. Nothing else is needed
   for them: `isModernBuildingPart` lets them burn and shake down like those of classic buildings, and the bulldozer
   finds the center through their owner.
3. Pictures, drawn as [DRAWING.md](DRAWING.md) describes, in `game-images/tiles/` (16 px per tile) and `game-images/icons/` (`ic<name>.png`, `ic<name>hi.png`,
   `ic<name>flat.png`) for the classic set, and the same files at 32 px per tile (icons in the same size) for the
   [modern set](#add-a-picture-of-the-modern-set), each with a row in [`SOURCES.md`](../micropolis-foundation/src/main/resources/game-images/SOURCES.md).
   The unselected icon has the checkerboard of the originals, and `tools/flatten_tool_icons.py` writes the flat one from it
   (`FlatToolIconsTest` checks the pair).

Simulation (`micropolis-gameplay`):

4. `CityRule`: a new bit ([rules](#add-a-rule-of-the-modern-mode)), its line in the bit list of
   [SAVE_FORMAT.md](SAVE_FORMAT.md), `RuleGroup`, `rule.<NAME>` and `.hint` in all locales, and a bullet in
   [GAME_DESIGN.md](GAME_DESIGN.md#rules).
5. `MicropolisTool`: a constant with a `BuildingTool`, and its rule in `getRule()`. `ToolStroke` refuses a tool whose
   rule is off (`PlacementProblem.RULE_OFF`), for preview and apply.
6. A behavior in the package `micropolisj.gameplay.modernbuilding` (extends `BuildingBehavior`) and its entry in
   `ModernBuildings.behaviors`, keyed by the `behavior=` name. A building of 3 tiles or more calls `repairZoneEvery`,
   as the classic buildings do.
   A building that needs no power (the large park) is named in `Zones.updatePower`, so that it never shows as unpowered, and
   calls `Zones.updatePower` instead of `checkZonePower`, which would count it.
7. A count is a new constant at the **end** of `CensusCounter`, synced by a new class in `checkpoint` (added to the
   list in `CityCheckpoints`) under a new `StateLayout` (row in the layout table of SAVE_FORMAT.md, fixture `layout-<n>.checkpoint.gz` as
   `EarlierLayoutsTest` describes, unknown number in `CheckpointCodecTest`).
8. An effect on the surroundings is a `StationCoverage` that the scan reading it owns, as the culture coverage of
   `PollutionLandValueScan`: the behavior calls `parts.getScans().getCultureCoverage().addStation(x, y, strength)`, the
   rule gates the spreading and the reading, and the grid goes into the checkpoint.
9. `AssessedValue` (the value in the city), and `Advice` if it covers a need.
10. Only a power plant: `PlantCount` (capacity; `isPlant` follows from it), `PlantFinder`, `PowerGrid.scan` and
    `restore`.
11. Buildings smaller than three tiles stand on their center: `Zones.replaceImages` and `Bulldozer` handle it.
    `Zones.plop` and `repair` (growth and repair) assume three or more.

Front end (`micropolis-presentation-client` unless named):

12. `ToolPaletteModel.TOOL_ROWS` (at most 3 tools in a row, the side panel is no wider), `ToolKeys.ORDER` (before the airport, which stays the last one), `ToolSoundFiles`, `ModernSlots.BUILDINGS` (the classic menu
    stays as it is; with more entries `PieLayout` widens the ring to the smallest radius at which none covers another). Palette, keys,
    pie menu and hold keys ask `ToolSelection.offers`, so nothing else gates the tool there. `PreviewedTools` says whether
    **Preview Before Building** forecasts the tool; `PreviewedToolsTest` fails until it does.
13. `GuiStrings*.properties`: `tool.<NAME>.name` and `.tip` in all locales, `.icon`, `.selected_icon`, `.flat_icon`,
    `.border` and `.bgcolor` in the English and French files; `StatusMessages*.properties`: `zone.<description>` in all
    locales.
14. `TileHeights` (shadows of the classic mode; those of the modern one come from the height pictures) and, if it glows or smokes, `HeatHaze`. `WindowTiles` finds the building by its `zone` and `building`
    attributes and leaves its bright pixels lit at night, so exclude a building without windows there; `ChimneyTiles` lists the
    buildings whose chimneys smoke, and the chimneys without a smoke loop.
15. Playtest: the name of the description in `Words.BUILDINGS` (its index is the number, so fill the numbers in between with `UNKNOWN`), the tool list in [PLAYTESTING.md](PLAYTESTING.md). The `help` answer is at its limit of 2500 characters and lists
    every tool, so shorten a text of `Help` for the new name.

Tests: behavior, rule off in both modes, fire and flood, bulldozer, city file, checkpoint and timeline file.
`ToolGoldenMasterTest` changes with the new tool; `EngineGoldenMasterTest` and `DeterministicSimulationTest` must not.
Tests that count tiles or list tools change too: `ModernTileNumberTest`, `TileFramesTest`, `ToolPaletteModelTest`,
`ToolStepKeysTest` and, because every entry moves the others, `PieKeysTest` and `PieOfferTest`.

## Add a picture of the modern set

`ModernSetCoverageTest` (`micropolis-foundation`) knows which pictures the modern set still lacks; its list is empty,
because the set is complete. For each new picture:

1. Draw it in its art file in [`tools/art/`](../tools/art/) as [ART_DIRECTION.md](ART_DIRECTION.md) describes.
2. Put the picture into `game-images/modern/<tiles|sprites|icons>/` under the name of the classic file: tile sheets and
   sprites twice as wide and high, icons as large as the classic one.
3. Remove its line from `micropolis-foundation/src/test/resources/modern-set-missing.txt`.
4. A tile sheet also gets its height picture `modern/heights/<file>`: tell its bodies in the art file
   ([the height pictures](ART_DIRECTION.md#the-height-pictures)) and run `tools/draw_modern.py`.
5. Add a row for `modern/<folder>/<file>` (and the height picture) to
   [`SOURCES.md`](../micropolis-foundation/src/main/resources/game-images/SOURCES.md) that names the art file.

A new classic picture gets a line in the list until its modern picture exists.

## Add a sound

`SoundSet` (`micropolisj.presentation.client.audio`) looks up a sound by its name: in the classic mode
`/sounds/<name>.wav` of the client, in the modern mode first `/sounds/modern/<name>.wav`, then
`/sounds/modern/<name>.mp3` and then the classic file. A sound that only the modern set has is silent in the classic mode. A name may hold a folder (`ambience/<name>`).

In the modern mode a sound may have variants that take turns, so that a repeated action does not sound identical: the
files `<name>-1` to `<name>-5` (WAV or MP3), next to or instead of `<name>`. `SoundVariants` never plays the same file
twice in a row, and `SoundPacing` counts all of them as one sound. Give 3 to 5 to what is heard often (building, clicks
of tools, single sounds of the ambience), 2 to explosions and 1 to signals, because a player recognizes a signal by
hearing the same one. Variants differ audibly, in the grains, the pitch of the body or the detail at the end, but not in
loudness or length. Every variant needs its own row in `SOURCES.md`.

1. Make the file with a script in `tools/sounds/`, so that it can be generated again: a short sound as WAV, a long one as
   MP3 with 48 kHz, encoded with `-write_xing 0`, because `MixedSoundOutput` cuts off exactly the 1105 samples of delay
   that such a file begins with.
2. Put it into `micropolis-sounds/src/main/resources/sounds/modern/` under the name of the classic sound it replaces.
3. Add its row to the `SOURCES.md` there: the file, the script relative to `tools/sounds/`, the function, the author and
   the licence. `ModernSoundsSourcesTest` fails without it.
4. For a new sound, map it to its name and its `SoundFamily` (how important it is, and how soon it may sound again)
   in `SoundFiles` (a `Sound` of the engine) or `ToolSoundFiles` (a tool).

## Add a sound to the ambience

The ambience of the modern mode (`micropolisj.presentation.client.ambience`) looks at the visible part of the map and
asks its sources (`AmbienceSource`) what could be heard. A file is `ambience/<name>` of the modern set; one that does
not exist yet is silent and takes no place from another.

1. **A layer or a sound of tiles**: a line in the `LOOPS` (`LoopRule`: from which part of the view on it is at its
   loudest, by day and by night) or the `SINGLES` (`SingleRule`) of `Districts` or `Nature`. A new kind of tile is a
   constant of `TileGroup`.
2. **Something else**, such as the weather: a class of its own that implements `AmbienceSource`, in the list in
   `Ambience`. `AmbienceMix.loop` adds up the power of all sources that name the same loop.
3. **Zoom and density choose what is heard**, not only how loud it is: far away nothing but the hum of the city and the
   wind, in between up to five loops of the districts and the single sounds that carry (`SingleSound.carrying`), close
   up at most three loops and the small sounds of single places (`SingleSound.closeUp`). `AmbienceMoment.density` tips
   the mix from birds at the edge of a city to the traffic in its centre.
4. **Traffic has three distances** (`Traffic`): close up `CarPasses` lets single cars and buses pass on the roads around
   the middle of the view, at most three at once and beside the other single sounds; the rest of the view is a loop; where
   it is busier just beyond the view, `city-hum` is heard. `AmbienceMix.pass` offers a car, `AmbienceOutput.playPassing`
   moves it from one ear to the other.
5. Never set a loudness against the other layers in the code beyond the levels of the rules, because the files have one
   loudness and `LoudnessBudget` shares it: all of them together are never louder than one loop.

## Add a disaster

Example: `AIR_CRASH`.

1. **Engine**: the logic in `micropolisj.gameplay.disaster` (a class such as `AirCrash`, or a method of
   [`Disasters`](../micropolis-gameplay/src/main/java/micropolisj/gameplay/Disasters.java) when it is small) and a
   public method on `Disasters` that returns whether it started. Randomness only from the injected `Random`.
2. **Random strikes** (optional): one more equally likely entry in the `outcomes` list of `RandomDisasters`; the list
   length is the odds, so a new entry changes every seeded city and the golden masters.
3. **The enum** [`Disaster`](../micropolis-gameplay/src/main/java/micropolisj/gameplay/Disaster.java), the
   `switch` over it in `GameActions` (`micropolis-presentation-client`) and in `PlayCommands.disaster` (playtest), and
   the list in `MainMenu` (the disaster menu). The `switch` expressions are exhaustive, so the compiler names
   each place you forgot.
4. **Messages**: a constant of `MicropolisMessage` with entries in `CityMessages*.properties`; the menu and prompt
   texts `menu.disasters.<NAME>`, `.key`, `disaster.<NAME>.query` and `.start` in `GuiStrings*.properties`.
5. **Docs**: the `disaster` command table in [PLAYTESTING.md](PLAYTESTING.md).
6. **Tests**: strike it on a seeded `TownFixture` and assert the map and messages; the code never reads a clock.

## Add an overlay

Example: the pollution overlay.

1. **Data**: a grid in `micropolisj.gameplay.overlay` (see `TrafficMap` and `StationCoverage`; scans such as
   `PollutionLandValueScan` fill grids) that `OverlayScans` creates, fills in its scan step and hands out through
   `CityOverlays` (`micropolis-foundation`, the read-only view the front end uses). Scans run every cycle, so keep
   them free of allocation per tile (AGENTS.md section 7).
2. **The enum value** in `MapState` (`micropolis-foundation`); the compiler then points to the `switch` expressions
   over it (today `MiniMapScene`, the menus in `MiniMapScreen` and `PictureFraming`; find them with `rg -w MapState`).
   A map of the modern mode only gets an entry in `MapGroup` with the map that the classic mode shows instead, which
   hides it in the menu, the drop-down of the small map and its shortcut.
3. **Shading**: how a value becomes a color, in `MiniMapLevels` and `MiniMapScene` (`micropolis-presentation-client`); colors and contrast follow
   [docs/UI_GUIDELINES.md](UI_GUIDELINES.md#accessibility-rules); the legend and menu texts are
   `menu.overlays.<NAME>` and `.key` in `GuiStrings*.properties`.
4. **Save format**: an overlay that is not recomputed after loading needs a format extension, which is a compatibility
   contract ([SAVE_FORMAT.md](SAVE_FORMAT.md), AGENTS.md 6.2).
5. **Tests**: the scan on a hand-made map, `MiniMapSceneTest` for the shading, and a golden picture in
   `MiniMapPictureRenderingTest` (`micropolis-presentation-compose`).

## Add a rule of the modern mode

Every deviation from the rules of the original is a switch of its own ([GAME_DESIGN.md](GAME_DESIGN.md#rules),
"Toggles"). A rule is on only in the modern mode; choosing the mode switches all rules on.

1. **The constant** in `CityRule` (`micropolis-gameplay`, `setting`) with a bit that no rule ever had and a Javadoc line
   saying what the rule changes. The city file stores the bit ([SAVE_FORMAT.md](SAVE_FORMAT.md)).
   Its `RuleEffect` is `SHOWN_ONLY` only if it just changes what is shown, named or announced, and `SIMULATION` in
   doubt, because switching a rule of the second kind is an aid of a run ([highscores](HIGHSCORES.md)); a new
   `SHOWN_ONLY` rule also joins the list of `CityRuleEffectTest`.
2. **The effect**: the class of the simulation asks `CitySettings.has` each time it needs the answer and never keeps it
   in a field, because the options are replaced. With the rule off it behaves and draws random numbers as before.
3. **Tests** in both modes, with the rule on and off; the golden masters stay unchanged.
4. **Texts** `rule.<NAME>` (the title) and `rule.<NAME>.hint` (one line saying what changes, title case, no period) in all
   locales. **Options → Game Mode → Rules…** (`RulesContent`) lists every constant of `CityRule` by itself, but each
   rule needs its group in `RuleGroup` (`micropolis-presentation-client`, `rules`); `RuleGroupTest` fails for a rule
   without one. The dialog fits eight rules without scrolling, so write the title and the hint short enough that they do
   not wrap in English (`RulesWrapTest`).

## Add an effect of the map

An effect of the modern mode that only changes the look (a shader, a layer, a tint) is no rule and gets a switch of its
own in **Settings → Modern Mode Effects**, on at first. All switches share one list, so a new effect adds one entry
per place and the settings, the stored preferences and the gate need no further code:

1. **The property** on `CityMapState` (`micropolis-presentation-compose`), as for every effect; it is false at first and
   does nothing in the mode the effect is not made for.
2. **The constant** in `MapEffect` or, for what a building does, in `BuildingEffect` (both `EffectSwitch`,
   `micropolis-presentation-client`, `setting`): `(key, GpuUse, animates)`. `GpuUse.REQUIRED` for a shader that is left out without a GPU, `IMPROVES` where a GPU draws it better
   and it is drawn more simply without one, `NOT_USED` otherwise; `animates` is true if the effect moves by itself, so
   that `EffectGate` turns it off with reduced motion, a paused game, a hidden window and battery saving. The key names
   the stored preference `effect_<key>` and the text. A new effect is on by default (`EffectPresets.isOnByDefault`, which
   lists the one exception, the night look, in one place); an effect that changes how the whole city
   looks needs a reason to be added there. An effect belongs to the modern mode; one made for the classic pictures says
   so in `MapEffect.getMode`, as the two shadows of buildings, and the settings name it.
3. **The branch** in `CityMapState.show` (a `when` over `EffectSwitch`, which the compiler demands) that sets the property.
   The window calls `CityMapState.effects` (`MapEffects`) with every fact once; do not set the property anywhere else.
4. **The text** `settings.effect.<key>` in all locales (Title Case label). The settings dialog lists every constant
   (`EffectRows`) and states the GPU note from `GpuUse`, so it needs no change.
5. **Tests**: add the constant to the table of `CityMapEffectSwitchTest`; `MapEffectSettingTest` and `MapEffectTest`
   cover the round trip and the text by themselves.
6. **The quality presets** (`EffectQuality`, `EffectPresets`, **Effect Quality** above the switches) need no code for a new
   effect, because the effect itself decides: `EffectPresets.isPreset` (every effect that is on by default, so every one
   but the night look, and the day light which `NO_PRESET` of `EffectPresets` keeps out) puts it into **High**, and `EffectPresets.isInLowQuality` puts it into **Low** if
   it is a preset effect with `animates` false (or one of the `BURSTS` that draw a short burst of frames only after
   an action of the player, as the dust of building). So `animates` is also the way to say that an effect keeps a
   frame loop of its own, which **Low** leaves out and which the game drops first when the frames are slow. Add the
   constant to the lists of `EffectPresetsTest` (the pinned members of **Low**), and only an effect that must
   stay out of the presets (it changes how the whole city looks) joins `NO_PRESET`, and `OFF_BY_DEFAULT` of `EffectPresets` if it is also off at first.
   Every constant of an enum counts for PMD `ExcessivePublicCount` (limit 45), so a full enum gets a sibling of its own
   topic that implements `EffectSwitch`, and logic about the effects belongs in `EffectPresets` or another class of
   `setting`.

A pass that draws on the map joins exactly one group of `drawGroup` (`MapDrawing.kt`), which every picture of the map
draws from. What it reads besides the scene (a version of the layer, a counter) is read for its group in the `observe`
block of `CityMap`, or it stays stale on screen; the value of a clock is passed to `MapScene` as a function, read while
the pass draws. `CityMapRedrawTest` pins which group a change redraws.

Photo mode (`compose.photo.MapPhotos`) draws its pictures with the same `sceneOf` as the window, so a property that
`sceneOf` passes on shows in the picture without more code; an effect with a layer of its own (particles, overlays)
needs a branch there too.

`EffectGate` also decides `CityMapState.particlesRunning` (the particles and cars move), so an effect that draws frames
asks `particlesRunning`, never the window.

The game steps the quality down by itself (`EffectBudget`, held by `MapEffects`): without a GPU the highest quality
allowed is **Off**, with the battery saver **Low**, and each sample of 120 frames (`FrameMeter`) that averages more than
25 ms lowers it by one more level, until the player saves the settings (`SettingsSurface.showEffectsChosen`) or restarts.
The frames are measured where the map already asks for them, in `ParticleLayer` (`onFrame`); nothing draws, so nothing
is measured, and no loop or timer of its own runs for it.

## Known friction

Places that cost the most work for a new feature, in the order a contributor meets them:

- A new tool touches five modules (gameplay, views, client, strings, sounds) with its name repeated in lists. The
  tool bar, key order and sounds could come from one definition of the tool. The buildings of mods get one tool
  for all of them instead ([#1555](https://github.com/dheid/micropolis/issues/1555)).
- A new building type needs a behavior name in `tiles.rc` that `MapScan` resolves by string, so a typo fails when
  a city is made, not at compile time.
- The `MapScan` behavior table and the `RandomDisasters` outcomes are lists to edit, not registrations.

File an issue for any other place that made a feature hard and link it here.
