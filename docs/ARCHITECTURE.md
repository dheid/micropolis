# Architecture

How the code is organized and which structural rules the build checks. The rules every change must keep are in
[AGENTS.md section 2](../AGENTS.md#architecture); read this page before adding a package, a module or an architecture
rule, or when unsure where a class belongs.

## Layers

The game has four layers ([#541](https://github.com/dheid/micropolis/issues/541)). Package and Gradle module of every
class name its layer, and `LayersArchitectureTest` fails on a class in a wrong package or module and on a dependency
against the layers. The launcher `micropolisj.Micropolis` belongs to the presentation; `micropolis-testing` and
`micropolis-distribution` are outside the layers.

|    Layer     |          Packages          |             Modules              |              Uses               |
|--------------|----------------------------|----------------------------------|---------------------------------|
| Foundation   | `micropolisj.foundation`   | `micropolis-foundation`          | no other layer                  |
| Gameplay     | `micropolisj.gameplay`     | `micropolis-gameplay`            | foundation                      |
| Subsystem    | `micropolisj.subsystem`    | `micropolis-presentation-window` | foundation                      |
| Presentation | `micropolisj.presentation` | `micropolis-presentation-*`      | foundation, gameplay, subsystem |

A module `micropolis-<layer>-<part>` holds `micropolisj.<layer>.<part>` and nothing else; `micropolis-presentation-window`
is the one module of the Java code of the desktop front end and also holds the launcher and the subsystems
(`micropolisj.subsystem`, `InModuleOfItsLayer`). No other layer uses the presentation.

### Inner layers of the gameplay

The subpackages of `micropolisj.gameplay` form three layers. A layer uses only the layers below it, so the state of a
city can be saved, loaded and shown without its rules, and a rule can change without touching what it builds on.

|        Layer        |                                            Packages                                            |     Used by     |
|---------------------|------------------------------------------------------------------------------------------------|-----------------|
| Simulation rules    | `building`, `disaster`, `tool`, `evaluation`, `generation`                                     | –               |
| Simulation services | `census`, `overlay`, `power`, `route`, `sprite`, `view`                                        | rules           |
| City model          | `economy`, `statistics`, `event`, `setting`, `scenario`, `goal`, `run`, `state`, `persistence` | services, rules |

All three build on the map in the foundation (`micropolisj.foundation`). The parent package `micropolisj.gameplay` is
the hub that builds the city from all layers and is in none; `build`, `checkpoint`, `move`, `replay` and `simulation` are ports
that only front ends use.

A checkpoint (`CityCheckpoints`) restores a city exactly, which a city file does not. Every part with state that the
file lacks implements `Checkpointed` of `state`, or has a helper in `checkpoint`; a new field of the simulation must be
added there, or `CityCheckpointsTest` may not notice that a restored city goes on differently, and with a new
`StateLayout` ([SAVE_FORMAT.md](SAVE_FORMAT.md#timeline-file)).

Platform, threads and graphics need no layer of their own: the JDK covers them, and the engine talks to the outside
only through its listeners and views (hexagonal, not stacked on a platform). A new subpackage of the engine joins a
layer in `micropolisj.testing.GamePackages`, or `SimulationLayersArchitectureTest` fails.

### Inner layers of the presentation

The presentation has two front ends that do not know each other, the desktop front end and the playtest. The desktop
front end is one adapter: the Compose application (`GameApplication` of the Compose module, started by
`micropolisj.Micropolis`), which draws every window and dialog, and the window module, which wires the parts and holds
the subsystem layer (platform services and sound) as a package of its own. The subsystems serve the window without
knowing it, and a composable can be shown (by the painter of the playtest, for example) without the window.

|  Layer   |         Packages         |                   Used by                    |
|----------|--------------------------|----------------------------------------------|
| Launcher | `micropolisj.Micropolis` | –                                            |
| Painter  | `presentation.painter`   | –                                            |
| Window   | `presentation.window`    | launcher                                     |
| Client   | `presentation.client`    | launcher, window, painter, compose, playtest |
| Compose  | `presentation.compose`   | launcher, window, painter                    |
| Playtest | `presentation.playtest`  | painter                                      |

An interface a subsystem needs from a view belongs to the subsystem, which the view implements. The subsystems know
neither the engine nor the client: they read the map through the contracts of the foundation, which the engine
implements, so that drawing cannot reach into the rules of the game (`LayersArchitectureTest`; the subsystems are no
JPMS module, so only the architecture test keeps them from the engine).

## Modules

The engine is the core of a hexagon; the playtest and the Compose front end are adapters around it. Between engine and
Compose, the client holds what any front end shows, stores and asks, without a UI toolkit, so that Compose stays a thin
adapter ([#537](https://github.com/dheid/micropolis/issues/537)); it is also the home of all logic that needs no UI
toolkit, because Android is an intended target platform ([ROADMAP.md](ROADMAP.md#platforms)). Below the engine and the subsystems of the front end,
the foundation holds the tile data, the geometry and the read and event contracts both use, so that drawing and sound
need neither the engine nor the client ([#541](https://github.com/dheid/micropolis/issues/541)). The Compose
front end is one module, the only one with Kotlin
([MIGRATION.md](MIGRATION.md)); the more of the front end lives in the client, the thinner that module gets. The module
boundaries show that, so that the compiler keeps the core free of the adapters and their libraries:

|               Module               |                                                                                     Holds                                                                                     |              Depends on               |         Libraries at runtime          |
|------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------|---------------------------------------|
| `micropolis-foundation`            | tile data and geometry (`tiles.rc`), the read and event contracts of the map, the `SoundOutput` port, the setting values, the `Scheduler` contract, the power state           | –                                     | Guava                                 |
| `micropolis-gameplay`              | core: city model, simulation, ports                                                                                                                                           | foundation                            | Guava                                 |
| `micropolis-presentation-client`   | presentation without UI toolkit: texts, stored settings, prompts, sounds, files                                                                                               | gameplay                              | Guava, SLF4J, Jackson, JGraphT        |
| `micropolis-music`                 | the music (MP3 files), no code; only the player JAR contains it ([BUILD.md](BUILD.md#the-music-and-sounds-modules))                                                           | –                                     | –                                     |
| `micropolis-sounds`                | the sound effects of the modern mode (WAV and MP3 files), no code; only the player JAR contains it ([BUILD.md](BUILD.md#the-music-and-sounds-modules))                        | –                                     | –                                     |
| `micropolis-presentation-playtest` | adapter: commands, answers, checks, reports, the `CityPainter` and `FilmStudio` ports                                                                                         | client, gameplay                      | Guava, Jackson, Commons Lang, picocli |
| `micropolis-presentation-mcp`      | adapter: MCP server over stdio, forwarding tools to one `Playtest` process                                                                                                    | playtest                              | MCP Java SDK, Jackson                 |
| `micropolis-presentation-window`   | adapter, Java code of the desktop front end: the subsystems (platform services, sound output), its controllers, the launcher                                                  | compose, client, gameplay, foundation | –                                     |
| `micropolis-presentation-painter`  | draws the playtest pictures and films with the composables (class path, no `module-info.java`)                                                                                | compose, client, playtest             | Guava                                 |
| `micropolis-presentation-compose`  | Kotlin and Compose Multiplatform front end: the composables, windows and dialogs of the application (`GameApplication`); inside the player JAR ([MIGRATION.md](MIGRATION.md)) | client, foundation                    | Compose                               |
| `micropolis-distribution`          | above all layers: player JAR, coverage report of all modules, architecture tests of the whole game                                                                            | all modules above                     | –                                     |
| `micropolis-testing`               | test tools: `ProductionClasses`, `GamePackages`, `ReleaseProbe`                                                                                                               | –                                     | ArchUnit (a test dependency)          |

The two adapters do not know each other, so the front end and the playtest build in parallel.
`micropolis-presentation-painter` joins them: it implements the `CityPainter` and `FilmStudio` services of the playtest with the composables of
`micropolis-presentation-compose` (`PlaytestPictures`, drawn with `ImageComposeScene`), so unlike the other JPMS modules it
is on the class path, like the window module. The layer rule lets it use the compose layer (#841). `micropolis-distribution` is no layer and holds no code: as
the only module that sees all others, it builds the player JAR and the coverage report of all modules (which counts only
modules it names, so it names each) and holds the architecture tests of the whole game. The engine and the subsystems
pass the foundation on (`requires transitive`), so the table lists it only where nothing else brings it.
`micropolis-testing` depends on no other module, because that would be a cycle between projects; fixtures that need the city stay
in the test sources of the module that uses them. Fakes that the tests of another module need live in the source set `testFixtures` of their module (Gradle plugin
`java-test-fixtures`, same packages as the tests), which the other module uses as `testImplementation(testFixtures(project(...)))`;
the production class path never holds them: the foundation (`FakeScheduler`) and the client (`FakePrompts`,
`FakePreferenceStore`, `MutableClock`, `AutosaveFixture`). Only what another module really
uses is moved there; a fake for one module stays in its tests. A resource lives in the module of the class
that loads it, because on the module path `Class.getResource` finds only the resources of its own module. The exceptions are the music in
`micropolis-music` and the modern sounds in `micropolis-sounds`: the client looks them up on the class path, where the game and the tests
run, and leaves out what is missing.

The window module has no `module-info.java`: it is on the class path, because the Compose libraries split packages
([MIGRATION.md](MIGRATION.md), #806); the Compose versions that disagree are pinned in the `compose-conflicts` bundle of
`gradle/libs.versions.toml`, which `micropolis.java-module` forces. The other `module-info.java` files declare what each module may use (describe a module in a `//` comment, because PMD
reports Javadoc there as `DanglingJavadoc`); tests run on the class path (`modularity.inferModulePath = false` in `micropolis.test-tasks`), because they share
packages with the code under test. Players get one JAR with all modules (Shadow plugin in distribution), written to
`build/libs/` in the repository root.

### Desktop APIs of the front end

Compose draws every window and dialog, so no class uses Swing or the AWT hosts of Compose (`ComposeArchitectureTest`).
A few `java.desktop` APIs remain, because Compose Desktop offers nothing of its own for them or builds on them:
`javax.sound` for sounds and music (`WaveEffect`, `JavaSoundMusicDevice`, `SourceDataMusicLine`), the native file dialog (`FileDialog` in `CityFileDialog`), the
Dock icon, the browser and the session and screen events (`Taskbar` in `AppIcon`, `Desktop` in `DesktopBrowser` and
`ScreenPresence`), the screens and their insets
(`Screens.kt`), the clipboard (`AboutDialog`), the AWT event thread on which Compose runs (`EventQueue` in
`GameApplication`, `EventThreadScheduler`, `CityFileDialog`), the AWT key and wheel events behind Compose's
(`KeyNames`, `MapPointerInput`), the resize cursor of the dividers (`FoldingSplit`) and the headless check at the start
(`Micropolis`). They stay in `jvmMain` of the compose module or in the window module, never in `commonMain`, the client
or below. A new use needs a reason in the pull request, because each one is a part that an Android app has to replace
([MIGRATION.md](MIGRATION.md#milestone-4-android-app)).

### Android check with D8

Foundation, gameplay and client stay on release 21: D8 desugars records, pattern `switch`, lambdas and string
concatenation without an error or warning (spike [#579](https://github.com/dheid/micropolis/issues/579)). D8 does not
check which platform APIs exist: Android has no `System.Logger`, so the client logs through SLF4J
([#583](https://github.com/dheid/micropolis/issues/583)), and `java.util.prefs.Preferences` exists but has no working
backend there by default, so the client does not use it (`AndroidApiArchitectureTest`) and the app brings its own
`PreferenceStore`.

The app will target API 37 with `minSdk` 35 (maintainer decision, 2026-12-17). The module `micropolis-android-check`
([#733](https://github.com/dheid/micropolis/issues/733), never shipped) checks every pull request against that: it
compiles the sources of foundation, gameplay and client (without `module-info.java`; copied by `copyCheckedJava`) with
the Android Gradle Plugin 9.5 on JDK 25, `compileSdk` and lint `targetSdk` 37, `minSdk` 35, and Lombok. It is an
application module without code, because only an application runs D8 in `assembleRelease`; Gradle resolves
`guava-android` there through Guava's module metadata. `lintRelease` makes `NewApi` an error and `assembleRelease` runs
D8 (with core library desugaring, which removes `Stream.toList`). `AndroidApiArchitectureTest` stays as the fast deny
list. Run it by name, it is not part of `build` (docs/BUILD.md):

```bash
./gradlew :micropolis-android-check:lintRelease :micropolis-android-check:assembleRelease
```

At `minSdk` 26 the check found 61 uses of APIs that Android lacks there (2026-12-17); the maintainer raised `minSdk` to
35 instead of replacing them, and lint is green. For reference, the findings at 26 were:

|               API (Android level)                | Uses |                                  Where                                  |
|--------------------------------------------------|-----:|-------------------------------------------------------------------------|
| `RandomGenerator#nextInt/nextLong` (35)          |   49 | the engine (`Disasters`, `building`, `disaster`, `overlay`, `sprite` …) |
| `List#addFirst/removeLast` (35)                  |    2 | `CityBudget`, `PowerGrid`                                               |
| `InputStream#skipNBytes` (34), `readNBytes` (33) |    4 | `CityFileSections`, `CityFileBytes`                                     |
| `InstantSource#instant` (34)                     |    3 | `Autosave`                                                              |
| `Path#of` (34)                                   |    2 | `AutosaveFolder`                                                        |
| `InputStream#readAllBytes` (33)                  |    1 | `LicenseText`                                                           |

The engine declares its random source as `java.util.random.RandomGenerator` (24 files), whose methods Android has only
since API 35, which is why `minSdk` is 35: older devices would need `java.util.Random` as the declared type instead.

## Packages

```
micropolisj
├── Micropolis            entry point, starts the Compose application `GameApplication` (micropolis-presentation-window)
├── foundation            micropolis-foundation: below the engine and the subsystems of the front end, knows neither
│   ├── map               tiles, tile specs, coordinates, zone types, the read-only TileView and PlannedTilesView (TileConstants, TileSpec, TileRecipe, TileFrames, TileLoops, CityLocation)
│   ├── view              what drawing reads of a running city and listens to (MapSource, MapEventSource, MapListener, SpriteView, SpriteKind, OverlayView, CityOverlays, CityCenter, EarthquakeShake)
│   ├── setting           the toolkit-free values of the stored settings, which front end subsystems and presentation share (InterfaceTheme, InterfaceColors – the colors of each theme, defined once, InterpolationMode, UiScale, ZoomLevels); the subsystems apply them (DisplayScaling)
│   ├── audio             SoundOutput (SoundCue with its SoundFamily: importance and minimum distance, and its SoundPlacement: pan, level and dullness by the place on the map), MusicOutput and MusicListener, AmbienceOutput with its AmbientLoops: where sounds, music and the ambience are played
│   ├── power             PowerState: whether the device runs on battery or saves power
│   └── timing            Scheduler, ScheduledTask, SuspendableScheduler, SuspendableTask: the timing contract of subsystems and presentation (decision: #596, so that the client holds `SimulationLoop` and `IdlePause`)
├── gameplay              micropolis-gameplay: pure simulation, no desktop modules
│   ├── City              composition root: builds the parts, evaluation, schedule and storage of a city and hands them out
│   ├── CityStorage       loads and saves a city or a scenario through CityFile, using the parts and the evaluation
│   ├── CityParts, SimulationSchedule, SimulationPhase   the parts of a city and the fixed phase table of a step
│   ├── CityMap, CityEvents, MapEvents, CitySettings, CityFinances, HistoryRecorder, SimulationClock, Zones, PowerGrid   parts of the city (tiles, listeners, options, money, graphs, time, zone tiles, power)
│   ├── CityListener, EarthquakeListener   observer interfaces towards the GUI
│   ├── CensusView, DemandView, Sprite, Disaster   read-only views and types the front end sees
│   ├── building          internal: per-tile simulation (TileBehavior, TerrainBehavior, Drawbridge, MapScan), one class per building family (ResidentialZone, PowerPlant …)
│   ├── overlay           internal: overlays of the city (PopulationDensityScan, PollutionLandValueScan, CrimeScan, StationCoverage, TrafficMap, TrafficTrend, GrowthRateMap; values in OverlayGrid)
│   ├── route             internal: the cheapest route over a grid of costs (RouteSearch, RouteGrid), the road network of trips (TripRoads), the walks to train stations (StationWalks) and the search of a trip with the rules of the city (TripSearches, shared by the traffic generator and the query tool), guided for the many trips of the simulation by distance fields that are dropped on a relief (DistanceFields, GuidedGrid, TripReliefs)
│   ├── power             internal: finding the plants and the scan of the power after an action of the player (PowerRefresh, PlantFinder, PlantCount)
│   ├── census            internal: counters, demand for new zones and the advice given to the player (Census, Demand, Advisor, TripCensus)
│   ├── sprite            internal: moving objects (trains, planes, monsters, tornado …), Sprites, SpriteSpawner
│   ├── disaster          internal: random and roaming disasters
│   ├── economy           budget and taxes (CityBudget, the read-only BudgetView, BudgetCalculation, TaxCollector)
│   ├── statistics        History, FinancialHistory
│   ├── event             messages and sounds the city reports (MicropolisMessage, Sound)
│   ├── setting           Speed, GameLevel
│   ├── view              read-only views of a running city for the front end and the evaluation (ZoneQuery, CityAverages, CityEventSource)
│   ├── simulation        Simulation: SimulationStep moves the city forward, SimulationTime reads its time
│   ├── scenario          the scenarios of the original and how far one has come (Scenario, ScenarioProgress, ScenarioGoal, ScenarioEvent)
│   ├── run               the run of a city for the highscores: how it started and population, rating and points of every year (CityRun, RunState, RunYear)
│   ├── move              the moves of a player as values for the replay of a run (PlayerMove, MoveLog)
│   ├── replay            founds the city of a recorded run again and plays its moves (RunReplayer, RunRecord, ReplayForm)
│   ├── persistence       save format (CityFile, CityFileCodec, AtomicFile, MapSanitizer, RecordSanitizer)
│   ├── state, checkpoint   Checkpointed and CityCheckpoints: the exact copy of a running city, which a city file is not
│   ├── build             version and commit of the game (BuildInfo)
│   ├── tool              player actions on a ToolTarget, preview → apply (*Tool, ToolStroke, ToolEffect, ToolPreview)
│   ├── evaluation        CityEval (reads the parts in CityReadings), CityProblem, ScenarioRun (lets a scenario strike and judges it)
│   └── generation        MapGenerator
├── subsystem             micropolis-presentation-window: the services of the desktop front end below its window
│   ├── audio             MixedSoundOutput: sound effects added up (EffectMixer), at most 12 at once, the least important one making room, and below them the ambience (AmbienceMixer: loops and single sounds in one loudness, softer under a warning), on one line and thread (EffectPlayer); StreamingMusicOutput: MP3 decoded and mixed (MusicMixer: fades, layers, levels) on a thread of its own (MusicThread)
│   │   └── sample        the samples: read from files (Mp3PcmSource with JLayer, WaveEffect, LoopFile) and computed with (Ramp, StereoGain, LowPass, SoftKnee)
│   └── platform          Browser, DisplayScaling, icon, ScreenPresence (screen lock), PowerProbes (battery and power saver)
└── presentation
    ├── client            micropolis-presentation-client: the presentation without a UI toolkit, shared by every front end;
    │   │                 the `package-info.java` of each package says what it holds
    │   ├── persistence   city files of the player: Autosave, CityFiles, UnsavedChanges, the shipped cities (SampleCities, ScenarioCities)
    │   ├── sample, scenario   the shipped cities and scenarios, the card of a running scenario and what a verdict does
    │   ├── setting       stored settings: PreferenceStore, UserSettings, GameOptions, the recent cities and where the main window was
    │   ├── prompt        UserPrompts, DestructionPrompts, ErrorReporter: the questions to the player and their choices
    │   ├── loop          SimulationLoop, IdlePause, PlayedCity, WindowEvents, WindowReactions: the running simulation, its pauses and what window events do
    │   ├── power         PowerSource: how the device is powered; a platform adapter answers
    │   ├── district      Districts: the areas of land that water and rail lines separate, numbered
    │   ├── network       NetworkWeakPoints: the lines of the power network or the roads whose loss would cut several zones off (WeakSection); a NetworkSource says what the zones must reach, a ZoneAccess where they hang on the network
    │   ├── game, menu, keys   what the menus and keys of the main window do, as data and actions for any toolkit (GameActions, MainMenu, Shortcut, GameKeys)
    │   ├── map, maplook, minimap, chalk   what the large and the small map show and how they react, without drawing them (MapView, AnimatedTiles, TileTint, GraphicsSet, MiniMapModel, ChalkBoard; UpscaleChoice: which tiles and from which zoom the tile shader upscales; WindowTiles: which tiles belong to a building with windows; StillPlume, PlumePuff: the puffs over a chimney where the moving smoke does not run)
    │   │   ├── maplook.light  the light of the map: DayLight, DayPhase and the tints that follow the local time of the day, DayLightClock: one wake-up per hour that changes the light; NightLights, LightKind, LightLevel: which tile lights the night and how far the lights burn; WindowLights, PowerOnFlicker: whether the windows of a building are lit and how they blink on when its power arrives; WaterMirror: how the lights are mirrored in the water; TileHeights, BuildingShadow: how high a tile stands and how its shadow falls and weakens with the sun; ShapedLight, SunLight: how light and shadow follow the shapes of the height pictures at each time of the day; ContactShade: the soft shade at the foot of buildings (by tiles) and along the drawn edge of the water (by pixels); CloudDrift: how fast and how dark the shadows of clouds drift; CloudCourse: where the wind of the month has carried them; Altitude: how strong the haze and the clouds high up are for the zoom, how they move faster than the map when it scrolls, clear away around the pointer and dim with the sun
    │   │   ├── maplook.effect   when the map effects are shown (their switches, MapEffect, GpuUse and the EffectQuality presets of EffectPresets, are in setting): EffectGate (when an effect is shown), MapEffects (hands the facts and the switches to an EffectScreen, within the ceiling of EffectBudget: no GPU, battery saving, slow frames measured by FrameMeter; StepDownNotice tells the player once), LayerRest (whether a layer of the map rests, so that keeping it as a texture pays), PreviewGlow, PreviewContrast (the pulse, the widths and the contrast of the glowing tool preview), ViewGlider (zoom steps and key steps of the view glide, ViewGlide the ease-out curve), HeatHaze, HeatWatch (which tiles heat the air above them, how the haze ripples and whether one is in view)
    │   │   ├── maplook.motion   what moves over the map in the modern mode, as a particle source (ChimneySmoke: the smoke of coal power plants and industry; FireLight, FireSparks, FireWatch: the glow, the sparks and the light range of fires; WaterWatch: whether open water is in view, for the waver of the reflections; SpriteTrails: the wake of ships, the trail of airplanes and the dust under helicopters; Wildlife: flocks of birds over woods and water; StadiumFlashes: camera flashes in a full stadium; BuildFeedback, BuildBounce: the dust and the small bounce of the tiles when a tool built or bulldozed, told by `ToolFeedback.applied`; GrowthSparkles: the sparkles over a zone that grew and the gray puff over one that declined, as maplook.zone finds them; TornadoDebris: the dots that circle a tornado; MonsterSteps: the ring of foam or the dust of a monster's step; RadiationGlow, RadiationWatch: which tiles glow green, how the glow pulses and whether one is in view)
    │   │   ├── maplook.zone     how zones change, read from their tiles (ZoneLevels, ZoneChange: the density step of a zone center; GrowthWatch, ZoneStep: which zones in view grew or declined, found by comparing a changed tile with the remembered one, and which rose higher than ever since the city was opened)
    │   │   └── maplook.motion.curve   where and how a moving sprite is drawn in the modern mode (SpritePose, from SpritePoses): SpriteMotion averages the recent steps of each sprite, so that it flies curves, turns and climbs gradually; SteadyCourse draws an aircraft that swings between two headings on the one between them; the simulation is only read
    │   ├── photo         photo mode: PhotoMode (on or off, the choices, Save), PhotoFrame (the part of the map, the scale, the band of the caption, at most 64 million pixels), PhotoCaption (its line), PhotoSaving (asks for the PNG file, writes it atomically off the UI thread), PhotoPause (halts the simulation); the front end draws the picture behind PhotoSource
    │   ├── tool, pie, query   using tools: ToolController, the pie menu and the answers of the query tool
    │   ├── history       CityTimeline, TimeTravel: the earlier moments of a city the player can return to, their branches and file
    │   ├── forecast      ToolForecast: what a tool would change, from pairs of copies of the city with and without it, run side by side on an injected Executor (ForecastOutcome, Difference); PreviewMode: takes the finished stroke of a building from the ToolController (`StrokePreview`), forecasts it and builds it on demand (PreviewState, PreviewedTools: which tools); ForecastRows: the rows of its card; OneCard: the card of a query and that of a forecast close each other
    │   ├── particle      ParticleSource (ParticleField, ParticleMix): small moving dots such as snow, rain or sparks, computed without drawing them; ParticleMix adds sources up in the one layer of the map
    │   ├── bestcity      the row of the evaluation that compares the city with the best one (BestCityRow, Lead)
    │   ├── budget, evaluation, graph, demand, status, notification, chronicle, sidepanel, settingspanel, newcity, layout
    │   │                 the panel models (see below): what each part of the window shows and takes
    │   ├── goal          GoalBoard: the goals of free play as texts, the chosen ones with their progress for the side panel (GoalRow) and all of them for the dialog (GoalChoice)
    │   ├── hint          Hints: explains a situation the first time it happens (Hint, also the table of the lessons of the tutorial that explain it themselves), from the census and the messages of the city in play, whose parts it is given (WatchedCity)
    │   ├── tutorial      Tutorial: the running lesson (Lesson, LessonStep: data with text keys and StepConditions), its current step (ShownStep) and why it ended (TutorialEnd); TutorialReports tells it the moves, zooms, queries, tool actions and opened evaluations of the player, without those the game makes itself (GameMoves); it watches the parts of a city (LessonCity), completes steps after tool actions and with the census, has no timer and lets the city go at the end
    │   ├── tutorial.lesson  the lessons themselves (LessonCatalog lists them): GettingStarted on the fixed map that GettingStartedCity founds, Money, Safety and Pollution and Traffic in the cities that ship with the game (LessonCityFile), each with the conditions of its steps ([docs/TUTORIAL.md](TUTORIAL.md))
    │   ├── rules         RulesModel, RuleGroup, RuleTexts: the dialog of the rules of the modern mode (the four groups, the search over all rules, the edits before Save); the composables only draw RulesView
    │   ├── audio         CitySounds, SoundSet, SoundFiles, SoundPacing: which sound of which set plays when, and not again right after itself; MessageSounds: the sounds of the news and disasters in the modern mode, which stand for some explosions; MusicalSignals: one musical signal at a time, with the music lowered below it; BudgetSounds: the sound of a closed tax year; a front end plays them
    │   ├── ambience      Ambience: what is heard of the visible part of a modern city; it counts the tiles in view (ViewSurvey) twice a second while it is heard, the sources (AmbienceSource) offer loops and single sounds, LoudnessBudget chooses among them
    │   ├── music         BackgroundMusic: which piece of music follows; DisasterMusic: the pieces of the disasters; a front end plays them
    │   ├── text          GuiStrings, LocalizedBundle, GameFormats, LicenseText
    │   ├── report        ProblemReport, Anonymizer, ReportEvidence, HttpReportService (sends to report-server/): a problem the player reports
    │   ├── mod           ModFolderReader, ModManifestReader: a mod folder and its manifest as checked values (ModFolder, ModManifest) or a list of ModProblem
    │   ├── update        UpdateCheck, StartupUpdates, HttpReleaseSource: the check behind Help → Check for Updates
    │   ├── score         the highscores without network: what compares with what (ScoreBoard of a ScoreCategory), the results of the player (ScoreEntry, LocalScores), their file (ScoreFile, `scores.json`) and bytes as typed text with a check character (CheckedBase32)
    │   ├── score.keeping puts what the run of the played city reaches into the list (ScoreKeeper, which answers an EnteredResult) keeps the one list of the game and its file (KeptScores) and the record of each result at its mark (KeptRecords)
    │   ├── score.sector  holds the run being played against the best ones (BestCityWatch): the row of the evaluation and the line about five years that beat them
    │   ├── score.recording writes down what the player does to the played city, so that its run can be replayed (MoveRecorder, which keeps its MoveLog)
    │   ├── score.challenge a challenge to a friend as a short code without network: the start of a run and the result to beat (ChallengeCode)
    │   ├── score.accepting takes a challenge up in the start window: what became of the entered text (ChallengeReading), its city and sentence (ChallengeOffer) and, with the map of the week, what is offered on a fixed map (FixedMapOffers)
    │   ├── score.comparing the view of all players in that window: its choices, rows, sentences and facts (OnlineModel) and the switch between it and the own results (HighscoreViews)
    │   ├── score.online  the files of the online lists, their signature and their folders (ListSignature, ListKeys, ListFiles, ListSpan, ListGroup, the records of a list and of a run's status)
    │   ├── score.profile what a player shows of themselves in the online lists: the name by lot, as words of the language (PublicName), and the country, both in the settings (ScoreProfile)
    │   ├── score.publishing sends a result to the score server: what is sent or why not (ScoreParcel, NotSent), the deletion key kept before the request (Publisher) and HTTP with the signed status of a run (HttpScoreService)
    │   ├── score.reading reads the online lists and says where the own result stands (OnlineBoard, BoardView), with the copies of what was read last (`online-lists`)
    │   ├── score.server  the address of the score server and one request to it, for publishing and reading
    │   ├── score.sharing what the window of the highscores says and asks about the online lists (SharedResults): the states of the published results, one result per player and board (OnePerBoard), removal from the server (Unpublishing, Withdrawal, RemoveAllModel) and the dialog that publishes one (PublishModel)
    │   ├── score.standing what a result means: rank, distance and share (Standings), the rows of a board to show (BoardRows) and the sentences (StandingTexts)
    │   ├── score.listing what the window of Game → Highscores… shows (HighscoreModel): the board it opens on, the choices above the list and its rows, the details and course of the marked result (ResultDetails) and its removal, from the Internet too (ResultRemoval, ConfirmedWithdrawal)
    │   ├── secret        surprises the player finds; their texts are the GuiStrings keys
    │   ├── maplook.terrain GroundVariation (which tiles are natural ground, how much the modern mode lets them vary), SoftBorders (how far the borders between them bend), TreeSway (which tiles sway and which way they lean), WoodEdges (which piece a tile of a wood shows beside its neighbors), Surf (which tiles are shores, how wide and strong the foam on them is), WaterDepth (which tiles are water, how deep it looks and how the sun glitters on it), ZoomOutSampling (how many points per axis the tile shader averages for tiles smaller on the screen than in their picture, and how large an averaged copy is), PixelAverage (makes a picture smaller by the mean of its light), FrameBlend and StepClock (which loops blend into their next image, and how far a map is into the step it is in) (sub-package of maplook, which is full)
    │   └── title         the title screen behind the welcome dialog: TitleCity (the sample city Berlin), TitleTour (the slow closed path of the view, `TILES_PER_SECOND` = 0.5), TitleDrift (when the view drifts: GPU, no reduced motion, no battery saving, watched)
    ├── window            micropolis-presentation-window: front end; MainWindow wires the parts into a `GameWindow`, on screen the Compose application (`GameApplication`), the controllers next to it
    │                     hold the logic (MapControls …); JavaPreferenceStore (the `java.util.prefs` adapter of PreferenceStore)
    ├── compose           micropolis-presentation-compose: a package per part of the window (about, budget, demand, evaluation, film (MapFilm, the map drawn without a window on a time of its own), graph, map, messages,
    │                     minimap, newcity, notification, prompt, publish (what publishing a highscore sends), report, rules, settings, sidepanel, status, tools, window …) and the shared parts: dialog
    │                     (DialogButtons, Dialogs), choice (SegmentedChoice, ChoiceList, MapFrame), focus (focusRing, KeyboardFocusIndication),
    │                     selection, card (MapCard, CardTitle, the rows of its table, BesidePlace: the cards that the query and the forecast open beside a place), theme (the tokens of MicropolisTheme), tooltip, motion (the glow of fires: FirePicture, the shader, the clock of its flicker; the heat haze: HeatPicture, HeatHazeEffect, the post effect over the hot tiles in the screen pixels of the view, and HeatHazeLoop, which keeps its look up to date and puts it among the effects only while a hot tile is in view; FrameCountingSource, which makes the map draw the bounce anew with each step of the dust),
    │                     light (LightAtlases: the tiles in the light of each phase of the day; MapLights: all added lights in one pass; the light of the night: LightPicture, NIGHT_LIGHT_SHADER and the `LIGHT_SAMPLING` that the reflection in the water reads too),
    │                     flow (the flow lines along busy roads of the traffic map: FlowPicture, FlowShading and TrafficMapWatch, which tells the large
    │                     map whether the small map shows the traffic map),
    │                     route (the route of the trips of the queried zone over the map: RoutePath, built when the answer changes, and drawRoute, #1279),
    │                     map.tile (the pictures of the tiles in the resolution of the graphics set: TileAtlas, all tiles in one picture, and MapPicture with its MapChunks, the map drawn from it without the tile shader)
    ├── playtest          micropolis-presentation-playtest: headless session driven by JSON commands, with checks that
    │   │                 report findings and replays their report folders (docs/PLAYTESTING.md); the parent holds the
    │   │                 session, its city and the classes that carry out the commands
    │   ├── command       the commands and the small interfaces (`Playing`) they act through
    │   ├── control       the interfaces that found, advance and decide, without depending on the commands
    │   ├── gamescenario  the state of a scenario of the game as the answers tell it
    │   ├── scenario      the playtests with a goal that the playtest brings along (`Scenario`)
    │   ├── input         how command lines are read into commands and written again without file paths
    │   ├── answer        the records the session answers with
    │   ├── forecast      what an action changes: the city with and without it, a number of steps later
    │   ├── check         checks that watch the city, and their findings
    │   ├── report        the report folder and its replay
    │   ├── verify        the checker of the online highscores (docs/HIGHSCORES.md): `SplitRuns`, `VerifyRuns`, the
    │   │                 check of submitted runs, and `BuildLists`, the signed lists; it shares only the protocol's
    │   │                 JSON mapper with the session
    │   ├── picture       what the painter is asked to draw (`CityPainter`, `FilmStudio`), the only exported playtest package
    │   └── protocol      the JSON mapper and `CommandException`
    └── painter           micropolis-presentation-painter: draws the pictures and films of the playtest (`CityPainter`, `FilmStudio`)
micropolis-foundation/src/main/resources
├── graphics/tiles.rc     tile definitions, read through `TileRecipe`
├── graphics/drawn_tiles.rc   the tiles that only maps draw (the ends of woods), which the simulation does not know
└── game-images/          the pictures both front ends read, byte for byte, in the foundation because the front end subsystems may use no other module: `tiles/` (tile sheets), `sprites/`, `icons/` (tools, graphs, legends), and a folder per further graphics set (`GraphicsSet`, whose tiles have 16 or 32 pixels) with the files it replaces; the directory name is no Java package, so that the module path does not hide it from other modules
micropolis-presentation-playtest/src/main/resources
└── micropolisj/presentation/playtest/scenario/scenarios/   the scenarios of the playtest (`Scenario`)
micropolis-music/src/main/resources
└── music/                the pieces `MusicRepertoire` of the client looks up (SOURCES.md there)
micropolis-sounds/src/main/resources
└── sounds/modern/        the sounds of the modern mode that `SoundSet` of the client looks up (SOURCES.md there)
micropolis-presentation-client/src/main/resources
├── cities/               the sample cities of the original (SOURCE.md there)
├── scenarios/            the cities of the scenarios of the original (SOURCE.md there)
├── sounds/               sound effects of the classic mode, which the modern mode plays where it has none of its own (the `tool-*.wav` files are taken over unchanged from `micropolis-activity/res/sounds/` of [SimHacker/micropolis](https://github.com/SimHacker/micropolis), GPL-3.0 with additional terms, and play when a tool is selected; the chalk and eraser icons `icchlk*` and `icersr*` in the foundation are the `.xpm` files of `micropolis-activity/images/`, converted to PNG, under the same license)
└── strings/              ResourceBundles: CityMessages, CityNames, CityStrings, GuiStrings, ScoreNames, StatusMessages (en, bn, de, es, fr, hi, ja, pt_BR, sv, zh_CN)
micropolis-presentation-window/src/main/resources
└── (the game icon `micropolism*.png` in the root)
micropolis-gameplay/src/main/resources-filtered/  build.properties: version and commit hash, filled in by the build (`BuildInfo`)
```

### Panel models

A panel that decides what it shows has a toolkit-free model in `micropolis-presentation-client`, so that another front
end need not copy the decisions ([#581](https://github.com/dheid/micropolis/issues/581)). The budget panel is the pattern:

- The model (`BudgetModel`, own package `client.budget`) holds the values the panel shows (whole percent, formatted
  texts) and takes the input of the player (`chooseTaxRate`, `fundRoads` …), and passes it to the engine through its
  contracts. It knows no UI toolkit and is tested headless with a hand-written fake of the contract.
- The budget form is a composable (`BudgetContent` and `BudgetScreen` in `micropolis-presentation-compose`) that only
  renders the model and forwards input to it; `BalanceTable` is the model of its table. The playtest picture of the
  budget is this composable too, drawn without a window by the painter (`PlaytestPictures`).
- Option parts get a small model of their own (`BudgetOptionsModel`).
- The notification pane has `NotificationModel` (package `client.notification`): it decides whether a message opens a
  notice and returns a `Notice` (title, lead, detail, cause, kind, place); the composables (`NotificationScreen`, `NotificationContent`) only render it and map `NoticeKind` to
  colors, a badge shape and a name ([#602](https://github.com/dheid/micropolis/issues/602)). `NoticeCard` lays it over the map, and `PlaceShower` takes the
  player to the place and overlay of a message ([#572](https://github.com/dheid/micropolis/issues/572)).

### Mods

The code of the mod support lives in `micropolisj.presentation.client.mod` and packages below it. The engine gets only
values and small interfaces from it and never learns of a mod folder, JSON or Lua. The design, the limits and the rules
are in [MODS.md](MODS.md); read it before adding a class there.

## The simulation of the original

The engine follows the C simulation of the GPL release. Chaim Gingold's
[reverse diagrams](https://smalltalkzoo.computerhistory.org/users/Dan/uploads/SimCityReverseDiagrams.pdf)
draw it on six pages: the simulation loop, the data flow between the maps, the maps, the map scan, traffic and the
animated characters. They are the quickest way into `SimulationSchedule` and the `building` package; they use the
names of the C code and may be linked, not copied.

## Architecture tests

ArchUnit tests check the structural rules of AGENTS.md in every build:

- `SimulationArchitectureTest` (gameplay): headless, file access only in loading and saving, save format independent of
  game logic, tools only through `ToolEffect`, listener and sprite conventions, the internal packages, sprites,
  disasters and the evaluation never depend on `City`
- `SimulationLayersArchitectureTest` (gameplay): the [inner layers of the gameplay](#inner-layers-of-the-gameplay)
- `DeterminismArchitectureTest` (gameplay): no wall clock, no hidden randomness, no threads
- `PlaytestArchitectureTest` (playtest): headless, no cycles between the subpackages of the playtest
- `ClientArchitectureTest` (client): no UI toolkit (`GamePackages.PRESENTATION_TOOLKITS`), no front end and no launcher;
  no network access in the packages of mods
- `AndroidApiArchitectureTest` (distribution): foundation, gameplay and client depend on no JDK or toolkit API that Android
  lacks (`java.util.prefs`, `System.Logger`, the toolkits of `GamePackages.PRESENTATION_TOOLKITS`)
- `LayersArchitectureTest` (distribution, the only module that sees all others): the package and the module of every
  class name its [layer](#layers), dependencies follow the four layers, and inside the presentation they point from the
  launcher down; the Compose module builds on the client only and is used by the launcher and the desktop front end
- `ComposeArchitectureTest` (distribution): classes annotated with `kotlin.Metadata` reside only in
  `micropolisj.presentation.compose`, and no class uses `javax.swing`, `com.formdev` or the AWT hosts of Compose
  (`ComposePanel`, `ComposeWindow`, `ComposeDialog`), because Compose draws every window; an Android app module joins
  the first rule when it is added
- `EnergyArchitectureTest` (distribution): periodic work goes through the injected `Scheduler`, so no class uses
  `java.util.Timer`, `ScheduledExecutorService`, `Executors.newScheduled*` or `Thread.sleep`, and in the Compose module
  only a short list of classes, each with its reason in the test, calls `delay`, `withFrameNanos`/`withFrameMillis` or
  `rememberInfiniteTransition` ([AGENTS.md 6.8](../AGENTS.md#68-energy-and-sustainability)); the client test
  `IdleHoldsNoTimerTest` shows that a paused, minimized or backgrounded game holds no task of the loop and the bolt
- `ArchitectureTest` (distribution): no package cycles, no mutable static fields, `System.Logger` or SLF4J (the client: SLF4J only, `ClientArchitectureTest`), no object
  deserialization or class loading by name
- `CityPartsArchitectureTest` (distribution): only the classes that found, load, switch or paint whole cities know the composition
  root `City`; all others take the parts of a city
- `PackageStructureTest` (distribution): no cycles between the subpackages of engine, client or subsystems; the city model in
  `economy`, `statistics`, `event`, `setting`, `scenario`, `goal`, `run` and `persistence` ignores the gameplay packages; only the engine itself
  uses its internal packages and `CityParts` and writes tiles of the `CityMap`; no package has more than 30 classes
- `FrontEndArchitectureTest` (window): the environment only through the adapters of [AGENTS.md section 5.4a](../AGENTS.md#54a-design-for-testability-headless-first);
  every class of the window uses a platform API (AWT, sound, image I/O, accessibility, `java.util.prefs`, Compose) directly
  or through another class of the module, because toolkit-free logic belongs in the client; the
  [inner layers of the presentation](#inner-layers-of-the-presentation) of the desktop front end

The parent packages `gameplay`, `presentation.window` and `presentation.playtest` are hubs and stay out of the cycle check. A layer test that requires
every class to be in a layer (`ensureAllClassesAreContainedInArchitectureIgnoring`) sees the foundation on the class
path of every module and ignores it (`GamePackages.FOUNDATION`), because `LayersArchitectureTest` places it. Package patterns live in
`micropolisj.testing.GamePackages`. ArchUnit's `callMethod(Owner.class, name)` matches only calls whose target type is
exactly `Owner` – use `callMethodWhere` with `isAssignableTo` for inherited methods, and check every new rule against a
deliberate violation. Every JVM that checks a rule first reads all classes of the game, several seconds of CPU time, so
the tests of the distribution module share one JVM (`maxParallelForks = 1`); put a new rule there or into the
architecture test its module already has. Architecture tests in another package name package-private classes as strings
(`FrontEndArchitectureTest`) instead of widening them.
