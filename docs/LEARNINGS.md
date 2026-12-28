# Learnings and known issues

Non-obvious facts about the code, the build and the tools that cost time to find, sorted by topic.
[AGENTS.md section 12](../AGENTS.md#12-learnings-and-known-issues) says when to read and how to extend this page: read
the section of the topic you are about to work on.

Entries are short and dated (`YYYY-MM-DD – finding – consequence`). Move one into the proper guide once it turns into
a general rule, and delete it once it is fixed or no longer true.

## Simulation and data

- 2026-12-14 – A map scan clears the census and fills it over the following steps of the week, and a city file stores
  the counts as they are – zone populations of a loaded city can be partial (`HistoryRecorder.restorePopulation`).
- 2026-12-15 – A city file is not a complete copy of the state: the cycles of `SimulationClock`, the density maps and
  the sprites are missing, so a city loaded from bytes goes on differently from the one saved (a forecast from a copy
  of the file lost 1 powered zone in 300 steps) – copy a played city by playing its commands again on a new session
  (`CityHistory`). Since #450 `CityStorage.getCheckpoints()` copies a city exactly (`CityCheckpoint`), which the playtest
  does not use yet (#380).
- 2026-12-19 – A new `MicropolisTool` value needs icons (`FlatToolIconsTest`), a sound (`ToolSoundFilesTest`), texts in
  all locales and a place in the palette, the pie menu and `ToolKeys`; one that builds nothing is excluded in
  `MicropolisTool.changesCity`, which the preview, the playtest and `ToolGoldenMasterTest` read.
- 2026-12-19 – A problem report sends `GameOptions` and `CityOptions` as their records print themselves, so a new component
  is in the report at once – never add one that holds a path, a name or other personal data; new facts go into
  `ReportEvidence` and the list in `website/src/pages/privacy.astro`.
- 2026-12-19 – The query card's pollution word is never "None" (`ZoneStatusQuery` takes `max(13, …)` and then adds one, so
  clean ground reads "Moderate"), and a built factory tile pollutes while an empty zone does not – `ZoneCauses` therefore
  reads the raw overlay values, and tests that need pollution place a tile with `Factories.place` and call `scanLand()` of the parts once, no ticks.
- 2026-12-20 – `Smoothing.diffuse` amplifies (the cell and its four neighbors, each with weight
  1/4, so 5/4 per pass), a normalized kernel does not – `GAUSSIAN_POLLUTION` halves the pollution average of the sample cities after ten
  years, so tune thresholds with that in mind.
- 2026-12-20 – An `ExplosionSprite` may move to its second image before it first reports `spriteMoved`, so half of them
  are never reported with frame 1 – tell a new one by its instance, not by its frame (`MapExplosions`).
- 2026-12-21 – A new `StateLayout` needs a stored checkpoint `layout-<n>.checkpoint.gz` beside the others for
  `EarlierLayoutsTest`, and `CheckpointCodecTest` uses the next free number as its unknown layout – raise it with the
  new layout.
- 2026-12-21 – The census tests cannot build `CitySettings` (package-private constructor), so the `Advisor` asks the
  rules through a `Predicate<CityRule>` (`settings::has` in `CityParts`) – do the same for a rule a census class reads.
- 2026-12-21 – A playtest city starts in the classic mode, and the sample files store no mode (modern look, every rule
  off) – `set MODERN_MODE` before measuring a modern rule. One playtest step is two `animate()` frames, so ten years
  are about 15 360 of them.
- 2026-12-21 – The traffic density saturates at 240 after about five trips on a tile, and the traffic average of the
  map is large in small towns (`bruce.cty` has no traffic at all) – compare densities where roads are not saturated
  (`GridTrafficTest` measures the parallel roads only).
- 2026-12-22 – No induced demand in the modern mode (`InducedTrafficTest`, #1363; four lots, jammed trunk road, parallel
  road after 4 years, seeds 1–6): the old road eases in the first year (density 201 → 178 of 240 on average, very
  different from seed to seed) and is full again in the fifth (203 → 202), but the population does not rise with the road
  (sum 70 without, 68 with; over seeds 1–24 270 and 275). The traffic returns because the town grows to its lots anyway; with
  twice the lots the trunk road stays saturated with or without the second one.
- 2026-12-21 – The stored checkpoint of a new `StateLayout` is easiest made with a throwaway test that writes
  `CheckpointCodecTest.busyCheckpoint()` gzipped into the test resources.
- 2026-12-22 – Without `TRIPS_USE_ALL_ROADS` every trip and the route the query shows start at the first road cell
  around the zone; with it `TripStarts` hands all of them to one search. While the rule only helped trips that failed, a
  new street on the other side of the zones stayed empty beside a jammed one (density 202 and 0; now 106 and 105).
- 2026-12-22 – A cell of the traffic map holds two by two tiles, so whatever shares a cell shares its value: rails have
  a grid of their own (`TrafficMap.getRails`), but two roads side by side in one cell still count as one road.
- 2026-12-22 – A road keeps up with less than one trip per decay step (50 a trip, 24 to 34 a decay), so two streets of
  equal length both saturate at two trips a step – routing alone cannot clear a road that many zones share.
- 2026-12-21 – `CensusState` syncs a fixed range of `CensusCounter`s by position, so a new counter stays out of that
  range and gets a state class and a `StateLayout` of its own (`WorkingCounterState`), or older checkpoints read shifted.
- 2026-12-21 – The census is cleared at the start of each week and filled band by band by the map scan, so it is
  complete only from `collectStatistics` on – a phase or test that reads it earlier sees partial counts; use `History`
  or read after the last band. A `ZoneTown.with` census still holds the counts of its settling ticks, so call
  `census.clear()` before counting in a test.
- 2026-12-21 – `VisitGrowthTownTest` runs the modern mode with every rule on and measures growth against the dice, so a
  new rule that changes growth or draws can break it – switch that rule off there with a comment (STEADY_ZONES,
  HOUSES_GROW_INTO_BLOCKS, EXACT_SURVEYS are).
- 2026-12-21 – `set MODERN_MODE` in a playtest turns every rule on, so a playtest cannot measure one rule alone –
  compare one rule with a headless test that switches only it, or compare the player JARs of the commits before and
  after it with the same commands: `load` a sample city, `set MODERN_MODE` off and on, 20 years, several seeds. A run
  takes 5 seconds. Rules add up: the ten of the third round of milestone 37 raised the population of the 20 inhabited
  sample cities by 17 % (`DISTRICT_CENTERS` alone by 12 %) and the score from 422 to 535.
- 2026-12-22 – `switchRule` has no effect in a test city before `setMode(GameMode.MODERN)`, because the classic mode has
  every rule off – set the mode first.
- 2026-12-22 – `Sprite.move()` can make a ship that exploded visible again, so a test that moves a sprite many times
  stops as soon as `isVisible()` is false (`CarefulShipTest`).
- 2026-12-21 – `CityBudget` starts with a city tax of 7, which the survey counts as a problem – survey tests set
  `setCityTax(0)` first. The population density is always even, so a threshold test uses even values (64 and 66).
- 2026-12-21 – `PowerGrid.distribute` takes the plants out of the list it is given, and the weekly `PowerGrid.scan`
  counts nothing in the census (only the map scan and `restore` count plants) – a scan between the weekly ones
  (`PowerRefresh`) finds the plants itself and keeps its own list, or the weekly scan finds none.
- 2026-12-21 – The power bit sits on the center tile of a zone only – code that asks about a tile of a zone finds the
  center through `Tiles.get(tile).getOwnerOffsetX/Y`, with a fallback for tiles without a spec, because
  `Tiles.require` throws there (tile 960 in `EngineEventsAndBudgetTest.zoneStatusDescribesEveryTile`).
- 2026-12-22 – The town of `TownFixture` is grown after about five years (8,000 steps) and only wavers from then on, the
  one of seed 1 even dies out by itself after 42,000 steps, so tests that let 60,000 steps pass were slow and proved
  less – let a town grow for 10,000 steps, share a grown town that the tests only read, and simulate past 32,768 steps
  only for the counters of `SimulationClock` that start again there (`CityCheckpointsTest`). `CityCheckpoints.capture`
  draws a new seed, so a test that continues from a checkpoint to save time sees other numbers than an unbroken run.
- 2026-12-22 – A zone sends few trips: a residential zone of n houses only in n of 36 steps – a rule that looks at the
  result of a trip alone hardly works for small zones (`REACHABLE_DESTINATIONS` changed the residents of the sample
  cities by 0.5 % that way), so it asks `TripCheck` before the zone grows, too.
- 2026-12-22 – In several sample cities half of the roads decay within ten years, even with a full treasury, unless the
  departments are funded fully – a measurement of traffic or growth calls `CityBudget.fundRoads(1)`,
  `fundPoliceStations(1)` and `fundFireStations(1)` first, or it measures the decay (homes and factories without a
  destination after ten years: about 600 instead of 80).
- 2026-12-22 – `ZoneCause.NO_ROAD` has two rules behind it, `CHEAPEST_ROUTES` and `ZONES_NEED_ROADS` – a test that expects
  no `NO_ROAD` in the modern mode switches both off (`ZoneCausesTripsTest`).
- 2026-12-22 – `MicropolisMessage` is stored by its ordinal in checkpoints (`Advisor`, `PopulationDrop`) – append a new
  message at the end of the enum, even if its topic is further up.
- 2026-12-22 – When a checkpoint is restored, `Chronicle.restore` runs after the state sync – what a loaded city must
  forget belongs into `CityStorage.restore`.
- 2026-12-22 – `FlatParts`, the cities of `TownFixture` and the playtest `new` start in the classic mode – a test of a
  rule calls `setMode(GameMode.MODERN)` first. A loop that strikes until something burns never ends while
  `DISASTER_RESPITE` is on.
- 2026-12-22 – `getPollutionAverage()` divides by the polluted blocks only, so cleaning lightly polluted blocks raises
  it (#1302) – a rule that lowers pollution has to say over which blocks the average goes (`UnfilteredPollution`).
- 2026-12-22 – A measuring loop calls `getSimulation().step().animate()`; `step()` alone never advances the time, and a
  loop that waits for a year never ends. Give such a loop a deadline.
- 2026-12-22 – A house tile has no offset to its zone, its center is the neighboring `RESCLR` – do not look for it with
  the offsets of the other zones.
- 2026-12-22 – A spread `StationCoverage` leaves only about a fifth of the added strength at the building itself, so an
  estimate of a new building from its strength is far too high (#396: 25 points expected, 5 measured) – measure the
  effect beside the building in a test and set the divisor by that.
- 2026-12-22 – Code of zones assumed buildings of 3 by 3 or more; the wind power plant has a single tile – check the
  offsets around the center (`repairZone`, destruction, bulldozer) when a building has another size.
- 2026-12-24 – `CityRule` has only bit 63 left – the city file needs a second word before the next but one new rule.
- 2026-12-22 – What makes a trip cheaper or opens a way must count as a gain in `TripTiles` or `TripReliefs` (a wide
  road, a station with power, a switched rule), or the cached distance field is no lower bound and routes turn out wrong.
- 2026-12-22 – `ToolGoldenMasterTest` goes only to the first gap of the tile numbers, so it does not check the tools on
  the modern tiles above 1023 – test those directly. A `lay` that always returns true makes `RoadLikeTool.applyArea` run
  forever.
- 2026-12-22 – An abandoned city keeps clean and so dear land (a rail-only city without stations: population 0, land
  value 101 against 63 of the road city, #1305) – never judge a city by the land value alone.
- 2026-12-23 – A `.cty` file holds neither the overlays nor the evaluation, so a prepared city shows its problems only
  after two simulated years – ship it as a checkpoint ([TUTORIAL.md](TUTORIAL.md)); `restore` brings its seed, so a test
  that varies seeds calls `setSeed` afterwards.
- 2026-12-23 – `BudgetNumbers` caps the funded amounts and percents at the funds, so a city without money looks balanced –
  read the chosen percents of `BudgetView` to judge a budget.
- 2026-12-23 – A condition on a number that moves with who lives in a city, as crime does, may hold for a moment without
  any help – test it over the whole time, not at the end only (`UnsolvedStepsTest`).
- 2026-12-23 – A `City` of a test has no funds, so `ToolStroke.apply()` builds nothing – set the funds first.
- 2026-12-24 – `Disasters.earthquake` sends its sound before its message, `Sprite.explodeSprite` the message first, and a crash bangs
  a second time from `ExplosionSprite` – a sound that answers a message must not count on an order.
- 2026-12-24 – The engine never sends `OUT_OF_FUNDS_REPORT` or the report of a riot, and `SimulationListener.budgetDue()` fires only
  without the automatic budget – look for the sender before a sound or text waits for an event.
- 2026-12-24 – Zones of a settled city go up and down between the same steps all the time (up to 8 in 10 s of a view at the fast speed)
  – reward only a step higher than all before (`GrowthWatch`).
- 2026-12-24 – `SimulationSchedule.collectStatistics` also collects taxes and evaluates in week 0, because 0 is a
  multiple of 48 – whatever counts years skips the week a city starts in (`CityRun.yearClosed`).
- 2026-12-24 – `setMode(MODERN)` switches every rule on, so a new rule changes tests with scripted draws and the tutorial
  cities – switch it off in those tests, and write the checkpoints of the lessons again if it changes pollution or fire.
- 2026-12-24 – `evaluationChanged` also fires on loading and on time travel – a turn of the year is an evaluation in
  another year than the one noted at `wholeMapChanged`.
- 2026-12-25 – `CityCheckpoints.capture` reseeds the played city, so every capture changes its later random events and
  must be noted as a move – whoever only looks at a copy (forecast, building preview) uses `captureForCopy`.
- 2026-12-24 – The advisor runs before the scan of the land value, so counts of that scan are fresh only from the week
  after the turn of the year.
- 2026-12-24 – JGraphT recurses once per tile in `BiconnectivityInspector`, which overflows the normal stack on a large
  network, and `BlockCutpointGraph` hashes whole blocks – find blocks through `GraphBlocks` (a thread with a deep stack).
- 2026-12-24 – In a playtest a tool that cannot build answers `UH_OH`, which is no error, so a sweep counts that run too;
  the answer of `help` is limited to 2500 characters.
- 2026-12-25 – Jackson's `FAIL_ON_NULL_FOR_PRIMITIVES` does not catch a record member that is missing – mark it
  `@JsonProperty(required = true)`.
- 2026-12-25 – `@JsonProperty(access = READ_ONLY)` did not keep a damaged optional member from spoiling the whole file – leave it out
  with `@JsonIgnoreProperties(value = …, allowGetters = true)` and read it by itself, as `ScoreDocument` does; its test
  must assert that the file still exists, because the results are taken up before the optional part is read.
- 2026-12-25 – `CityRun.plant` sets the seed of the generator, which `kotlin.random.Random.asJavaRandom()` refuses – give a city a
  `java.util.Random`.
- 2026-12-25 – A year closes in the last step of its week, after `evaluationChanged` – a listener sees it only at the next event of
  the census or the demand.
- 2026-12-25 – Overlays are not part of the hash of the city, only the map and the score are, so a changed display value keeps
  `StoredRunsTest` green – break a value the simulation reads to see that a guard works.
- 2026-12-25 – A zone tool dragged from row y covers y - 1 to y + 1, and a coal plant at (x, y) covers x - 1 to x + 2 and y - 1 to
  y + 2; zones that overlap give `UH_OH` – leave a road between them in scripts.
- 2026-12-25 – A test that starts a disaster directly must note a `DisasterMove`, or the replay of its run gives another city.
- 2026-12-25 – `ScoreKeeper` hears of a closed year only with the next census, and a year of a test is 1,536 frames – run a little past the year, and count frames when a time limit is tested with a ticking clock.

## Compose and its tests

- 2026-12-22 – Film time (`MapFilm`): `ImageComposeScene` with a `StandardTestDispatcher(TestCoroutineScheduler)` draws
  the map on a time of its own; what reads `System.nanoTime` instead takes `CityMapState.millis`, and the effects must
  not measure frames (`MapEffects.setMeasuringFrames(false)`), or slow software frames switch them off. Compare frames as
  lists, because arrays are equal by identity. Skia draws 1-2 s per 960x540 frame with the default effects.

- 2026-12-12 – On a Linux machine without installed fonts Java draws no text, so panel pictures of the playtest fail
  there – install a font (maintainer decision: no font dependency).
- 2026-12-19 – Dialogs have no fixed size any more: the window packs to its content, capped at the screen, and
  `DialogButtons` scrolls the content, so `DialogFitsTest` and `GameDialogFitsTest` (compose module) check that every
  dialog keeps its primary button in view at 200 % on 1280 x 800 in French; `SettingsContentSizeTest` keeps the
  settings within 1280 x 760 at 175 % and 200 %. A scroll inside the scrolling content needs a maximum height, or it
  throws.
- 2026-12-23 – A dialog window is shown without its title bar, whose height the system reports some time later; the window
  then keeps its outer size, so the content loses that much, and the system may set the old size once more after a
  correction. `KeepFitted` therefore compares the room the content really gets with the size it wants, instead of
  watching the insets or a timer. To see it, run the dialog in a headless GNOME Shell (`gnome-shell --headless`) and set
  the window to the height of its content; Xvfb has no window manager and shows none of it.
- 2026-12-17 – A `setContent` lambda of a Compose UI test keeps every model it captures alive, so a `ReleaseProbe` test
  never sees it released – keep the model only in a `mutableStateOf` that the test clears or replaces
  (`ModelStateTest`), and take the probe with `checkNotNull(state.value)` instead of a local variable.
- 2026-12-17 – The composables read `GuiStrings` through the base name `strings.GuiStrings`, hard-coded in
  `micropolis-presentation-compose` (`GuiText.kt`), because `GuiStrings` exposes no base name for a locale-specific
  lookup; a public constant there would be a separate refactoring with its own tests.
- 2026-12-17 – `lintJvm` of `micropolis-presentation-compose` (Android lint, error `RestrictedApi` for `Density.fontScale`)
  runs only when called by name and with an Android SDK, so it fails in CI but not in a local `build` – avoid restricted Compose APIs (the job `Android check`
  lists them in `build/reports/lint-results.html` of CI) and read the CI log with `gh run view <id> --log-failed | grep
  -A3 'Lint found'` instead of rebuilding.
- 2026-12-20 – The Android lint of the compose module (`ModifierParameter`: a composable's `Modifier` parameter is named
  `modifier`) fails only the CI job `Android check`, because `build` does not lint – after adding or
  changing a composable's parameters run `ANDROID_HOME=~/Android/Sdk ./gradlew :micropolis-presentation-compose:lintAndroidMain`
  (half a minute).

- 2026-12-17 – A Compose API may differ between `commonMain` and the desktop JAR (`Slider`/`SliderState` changed
  between versions, deprecations break the build with `-Werror`) – write a ten-line composable and compile it before the
  real one, and check signatures with `javap` on the pinned JAR in `~/.gradle/caches/modules-2`.
- 2026-12-18 – `KeyEvent.nativeKeyEvent` of Compose Desktop is not an AWT event – compare `event.key == Key(awtKeyCode)` and put
  `onKeyEvent` before `focusable()` in the modifier chain.
- 2026-12-18 – A `Canvas` without a size modifier is 0 x 0 and draws nothing, which a rendering test sees only as an empty
  picture – give a picture composable `Modifier.fillMaxSize()` as its default, and look at the first golden image
  (`build/reports/compose-shots/`) before committing it.
- 2026-12-18 – A Compose test that fills the width of its default 1024 dp window lays the mini map out far taller than the
  real side panel, so the parts below it sit off screen and a click on their bar hits the wrong node – give such a
  test the real width (`setContentInSidePanelSize`).
- 2026-12-18 – A test that sets the default locale changes it for the test classes of the JVM that run at the same
  time, so a Compose test that reads texts without `LocalGuiLocale provides Locale.ENGLISH` fails now and then
  ("Ligne" for "Wire", `ToolPaletteScreenTest`) – give every test that finds nodes by text or description a locale.
- 2026-12-18 – An `ImageBitmap` made before the first Compose scene of the JVM throws "No Compose UI graphics
  implementation is registered" – make pictures inside the composition (`remember`), and in a test open an
  `ImageComposeScene` before (`layerOf` in the map tests).
- 2026-12-19 – Compose's `InputModeManager` starts as keyboard in every new window and turns to touch on any pointer
  press, so it cannot hide the focus ring of a dialog that just opened; `KeyboardFocusIndication` (in `MicropolisTheme`)
  tracks the last input itself, and a test that checks a ring gives the focus by keyboard (`FocusRingPixels`). And a
  `LaunchedEffect` that calls `pack()` on a dialog window ran inside Compose's own pack and broke the coroutines of the
  application – post such window calls with `EventQueue.invokeLater` (`Dialogs`).
- 2026-12-18 – Compose reads keys through `onKeyEvent` of the window (`MapDragKeyEvents`, the keys of the client), not
  through AWT dispatchers; xdotool under `xvfb-run` cannot press number pad keys, so check zooming with the plain Minus
  key (`.claude/skills/play-check/pref-shot.sh`).
- 2026-12-18 – The Compose compiler adds `ComposableSingletons$…` classes that keep lambdas in non-final static fields and
  count as classes of the package – `ArchitectureTest`'s static-field rule excludes them by `haveNameNotMatching(".*\\.ComposableSingletons\\$.*")`,
  because ArchUnit's simple name drops the part before the `$`, and `PackageStructureTest` counts them towards the 30
  classes (make the lambda capture something, or inline it).
- 2026-12-18 – Compose's `application { }` exits at once when no window is in its first composition, so the game is built
  before it starts (`EventQueue.invokeAndWait` in `GameApplication.run`) – keep it so; the rule to start a change to a
  window under Xvfb is in [docs/UI_GUIDELINES.md](UI_GUIDELINES.md#desktop-convention-rules).
- 2026-12-18 – The settings measured 754 px on macOS but 797 px in the Linux CI with the same code, because the wider
  letter spacing of `bodyLarge` wrapped the check boxes into one more row with Linux fonts – keep the settings labels at
  `MicropolisTheme.type.label`, and do not compare pixel sizes measured on macOS with a tight limit.
- 2026-12-18 – A tooltip that shows on focus is a popup with a second Compose root, so `onRoot()` fails with "found 2
  nodes" in a test that focuses such a control – capture `onAllNodes(SemanticsMatcher("root") { it.isRoot })[0]`.
- 2026-12-19 – `FocusRingPixels.showsFocusRing` (compose tests) compares a pixel with Material's default
  `lightColorScheme().primary`, so it only sees the ring of content that is not wrapped in `MicropolisTheme`.
- 2026-12-19 – A size test of a composable must measure it inside `MicropolisTheme`, because the theme raises the
  small text styles to 16 sp; without it `SettingsContentSizeTest` measured the settings too small.
- 2026-12-19 – Material3's `DropdownMenu` keeps 48 dp from the top of the window (`MenuVerticalMargin`), so a menu of
  the 32 dp menu bar opened 16 dp below it, and it cannot place a submenu beside its item – the menus use `MenuPopup`
  (`compose.window`) with a `PopupPositionProvider` of their own.
- 2026-12-19 – A Compose `DialogWindow` composed outside the content of the `Window` has no owner, and AWT treats a
  modal dialog without an owner as modeless, so the game stayed usable behind its dialogs – `Dialogs` is an extension of
  `FrameWindowScope`; give every new window or native dialog an owner.
- 2026-12-19 – Material3's `DropdownMenuItem` stops at 280 dp, so a longer entry wrapped and was clipped in a
  one-control-high row (German Options menu, #997) – menus use `MenuItem` in `GameMenuBar.kt`, which grows to its text.
- 2026-12-19 – A multiline text field in a dialog types Tab as a character and lets the Enter of a new line reach
  `DialogButtons`, which presses the primary button – take Tab for the focus and consume Enter (`ReportContent`).
- 2026-12-19 – The footer of `DialogButtons` gives a third button its full width and the primary one what is left, so a
  long label in a narrow dialog left "Send" 0 dp wide while `DialogFitsTest` passed – leave a third action out or put it into
  the content, and check the width in a long language (`ReportDialogTest.hasRoomForTheSendButtonBesideLongLabels`).
- 2026-12-22 – `GraphicsLayer.toImageBitmap()` draws again on the CPU and on the UI thread, shaders included: the picture of a
  large GPU drawn window froze the game for about 18 s (Report a Problem) – take pictures of the window without the GPU
  effects (`WindowPicture.PlainWhileTaken`). Xvfb has no GL context for Skiko; `gnome-shell --headless
  --virtual-monitor` in a `dbus-run-session` of its own runs the game on the real GPU, keys through
  `org.gnome.Mutter.RemoteDesktop`.
- 2026-12-19 – The language switches while the game runs (#409): `SettingsActions.apply` sets the default locale, then
  `ShownLanguage` (called first in `MainWindow.reloadOptions`) gives the window `GuiLanguage`, which provides
  `LocalGuiLocale` and makes every `rememberModelState` read again (`LocalModelReading`). A model that keeps a formatted
  text must format it when it is read (`MessageEntry`) or get a `languageChanged()` in `ShownLanguage`'s list; a
  new `remember` of something locale-dependent in a composable takes `LocalGuiLocale.current` as its key.
- 2026-12-19 – The events of `java.awt.desktop` (`UserSessionEvent`, `ScreenSleepEvent`) cannot be made headless
  (`HeadlessException`) – declare the unread parameter of a listener `@Nullable` and pass `null` in its test
  (`ScreenPresenceTest`).
- 2026-12-19 – Skia's bilinear (smooth) scaling rounds its last bit differently on ARM and x86, so a golden image of a
  smoothly scaled picture made on Linux failed on the macOS runner – compare such a picture with a reference drawn on
  the same machine (`ChunkBorderRenderingTest`), and keep stored goldens to unscaled or pixelated pictures.
  Translucent layers round differently too: compare such a golden with `GoldenImage.blended`, which allows two steps per
  channel.
- 2026-12-19 – A focusable Compose `Popup` keeps the pointer from the content below it, so a menu per popup cannot follow
  the pointer to another title or item – the menus of the bar are one window-sized layer (`MenuOverlay`) that places
  every open menu itself.
- 2026-12-20 – The function `MicropolisTheme` paints a `Surface` behind its content, so a themed overlay wrapped around a
  full-size `Box` hid the whole map while every composable test passed – size and align an overlay outside the theme,
  and test that a click beside it reaches what lies below (`NoticeCardTest`).
- 2026-12-22 – That surface is square, so it filled the rounded corners of the notice card – give a rounded overlay its
  colors with `ThemeValues` (no surface) and its own `Surface`, and test a corner pixel (`NoticeCardCornerTest`).
- 2026-12-20 – A composable called in another branch of an `if` gets new layout nodes, so a map canvas that moved there
  for an effect lost the focus – keep one call site and change only its modifier (`MapCanvases`, `ShockWaveOnMapTest`).
- 2026-12-21 – Virtual time is not free: `mainClock.advanceTimeBy` (and `waitForIdle` with `autoAdvance`) draws every
  16 ms frame in between, and the software renderer of `runComposeUiTest` runs the map shader for every pixel of each
  (measured 8 ms per frame for a 120 px map, 33 ms for 240 px, about 0.5 s for the full 1024 × 768 window; the window
  size itself costs nothing). Map and title tests that let seconds pass took up to 50 s alone and hit the 1 minute
  timeout of `runTest` whenever the machine was busy – show every map in `SmallMap` (`MapFixture.kt`) as small as the
  effect allows, never raise the timeout, and treat a compose test that takes more than a second as a finding.
- 2026-12-22 – 82 of the 1905 compose tests took more than half of the test time, because they drew dozens of frames or
  the full window, and drew the same comparison picture once per test (JUnit makes a new instance for each test, so
  `by lazy` in the class shares nothing) – let effects run faster with the `speed` of `SmallMap` (`LocalEffectSpeed`)
  instead of advancing seconds, keep pictures that several tests compare with in the `companion object`, and check that
  a test that expects a standing picture fails when `CityMap` ignores the pause.
- 2026-12-22 – More than half of the drawing of the compose tests was frames no test looked at, and the size of the map
  hardly lowers the fixed cost of the map shader (about 3 ms per frame) – let time pass with `Curtain.pass`, which
  draws only the last frame, and leave the curtain closed where a test looks at no pixel. Tests that count what is drawn
  (`CityMapRedrawTest`, `KeptLayersTest`) need every frame. Before shortening a test compare its captured pictures with
  the ones before, and check with a deliberate defect that it still fails.
- 2026-12-22 – Every `ImageComposeScene` and `runComposeUiTest` makes a font manager that loads all fonts of the system
  again (about 20 ms of CPU time with 2,000 fonts), so scenes opened only to register the graphics of Compose or to draw on a
  plain canvas took most of the time of the small rendering tests – call `registerGraphics()`, draw with `picture` or
  `rendered` (`MapFixture.kt`), which need no scene, share the tile sheets (`CLASSIC_SHEETS`), and check a list of
  languages or states in one scene that changes its state (`StatusBarWidthTest`) instead of one scene for each.
- 2026-12-20 – A top-level `private const` in a Kotlin file adds a facade class, which pushed the package `compose.map`
  over the 30 classes of `PackageStructureTest` – put a new constant into a class that exists.
- 2026-12-20 – A Skia `Bitmap` of `installPixels` (alpha only, `ALPHA_8` or `BGRA_8888`) used as a child shader of a runtime
  effect returned transparent in `ImageComposeScene`, while `Image.makeRaster` of the same bytes worked (`GroundMask`) – make
  the mask an `Image`; the bitmap of `TileNumbers` works, so test a new child picture with a drawing test, not only with
  its pixels.
- 2026-12-20 – A tile shader helper that looks up another tile than the pixel lies in (`bent` in `TILE_MAP_SHADER`) must
  keep every pixel of a non-natural tile on its own place and fade its shift out toward the middle of a tile, or the
  middle of textured natural tiles changes too (`SoftBordersRenderingTest`); a mask child that the shader never reads
  when its switch is off gets the `numbers` picture instead, so the mask picture is not made for nothing.
- 2026-12-20 – `mainClock.advanceTimeBy(8)` in a Compose UI test advances by a whole frame of 16 ms, so a test that counts
  the changes of a clock in steps of 8 ms sees twice the time – step by the frame length. A loop that sleeps with `delay`
  between frames (`rememberFireClock`) does follow `mainClock`, so a frame rate can be tested without real time.
- 2026-12-22 – Each group of passes of the large map (`MapGroup`, `drawGroup` in `MapDrawing.kt`) has a graphics layer of
  its own and draws again only for the state it reads: what a pass reads that is no state goes into `observe` of `CityMap`,
  or the game shows a stale picture while a test that draws with `rendered` (one canvas) looks right. In Compose an
  invalidated draw node runs every other one that shares its graphics layer. `CompositingStrategy.Offscreen` caches nothing
  on the desktop (a `saveLayer` in every frame); a `Picture` drawn as a shader does (`KeptPicture`).
- 2026-12-20 – A light that a power bit decides (`NightLights`, a zone glows when powered) does not see the bit change,
  because `setTilePower` reports no tile: `CityMapState.showDate` reads the light picture anew each date.
- 2026-12-20 – `GroundMask` takes the function that says which tile counts (`maskOf`, natural ground by default), so a
  further one-pixel-per-tile mask for a shader (`MapLayer.waterMask()` of the water mirror, `WaterMirror.maskOf`) is one
  more instance, not another copy of the class.
- 2026-12-20 – A `ParticleSource` that scans the tiles in view for its sources (`ChimneySmoke`, `FireSparks`,
  `Wildlife`, `StadiumFlashes`) must say `isSettled()` from that scan, or the frame loop of the layer never stops; after
  it stopped, only a changed key restarts it, so `CityMap` wakes the layer with `layer.tilesVersion` and the view while
  the sources are settled (and keeps the key constant while they run, or each tile change would reset the clock).
  A source that waits for something that happens by time (`Wildlife`: the next flock) is settled and says `nextChangeInMillis()`:
  the layer waits with one `delay` and no frames, and tells the source how long it waited even if a wake cancels the delay.
  A random generator for a test of a random schedule must only be asked for floats: `RandomGenerator.nextInt(bound)`
  never ends over a constant `nextLong` (`FixedRandom`).
- 2026-12-20 – The shader numbers of the surf (`Surf`, blue byte 4 of `TileNumbers`) and the shader text must agree by
  hand; the shader finds land next to water by the color of the atlas (blue clearly above red and green), read from
  `atlas` unlit, so that the light of the day does not move the border, while the drawn pixel still comes from `lit`
  (`SurfRenderingTest`). A rendering test that compares sums over a tile needs a tile with water and land (12 of the
  river edges), not open water.
- 2026-12-20 – A `ParticleSource` that is fed by an event (`BuildFeedback`, told by `CityMapState.toolApplied`) cannot wake
  the layer through the tiles, because the event comes after the tile change that already woke it: `CityMapState`
  counts the events (`feedbackCalls`) into the `wake` key of the layer. What the map draws from such a source besides the
  particles (the bounce) reads a counter that a `FrameCountingSource` raises with each step, so that it is drawn anew
  with every frame of the source and with none while it rests.
- 2026-12-21 – A source that learns of changes from the map itself (`GrowthSparkles`, fed by `MapLayer.tileChanged` through
  `CityMapState.tileChanged`) has to remember the tiles to know what grew, because `MapListener` names a place, not the
  old tile: `restart()` takes the snapshot, and everything that replaces the tiles as a whole (switching it on, a new
  city, `wholeMapChanged`, the game running again, reduced motion off) must call it, or the first change after it
  counts as growth. It counts a wake (`growthCalls`) only when it was settled before, because a counter that rises with
  every changed tile would compose the map for every zone. `ParticleSink` draws squares only, so the shapes of
  sparkle and puff differ by number, size, direction and fading, not by outline.
- 2026-12-21 – A shader that needs the height of a tile reads `MapLayer.heights` (`HeightPicture`, `TileHeights`): one alpha
  byte per tile, a changed tile writes its own byte, and the picture is made anew only when a shader asks after a
  change. `steppedShader()` gives each tile its own height, `blendedShader()` blends neighbors (a shadow without stairs),
  both cut off to 0 outside the map. `TileHeights` follows the owner of a tile (`TileSpec.getOwner`), so a smoking
  chimney, the radar and a zone that grew keep the height of their building, and only the loops without a
  `building-part` in `tiles.rc` (the game of the stadium, the nuclear loop) need a range of their own. A loop of a
  shader (`for (int step …)`) needs a constant bound in SkSL, so `BuildingShadowShaderTest` checks that the text states
  the same `STEPS` as `BuildingShadow`.
- 2026-12-21 – `ParticleLayer` draws what `forEach` gives it even while the game is paused, so a source whose dots follow a
  sprite (`TornadoDebris`) stands still in the picture instead of vanishing, and one that makes dots by steps
  (`SpriteTrails`, `MonsterSteps`) shows only what lived. A wake for such a sprite must be a value that changes when the
  sprite comes or goes (`disasterShown` in `CityMap`), because `spritesVersion` alone raises on every move. Tiles that
  glow (`RadiationPicture`) follow the pattern of `FirePicture`, and `rememberCycleClock` is the shared clock of both.
- 2026-12-21 – The contact shadows (`ContactShade`, `CONTACT_SHADE_SHADER`) reuse the height picture and draw the building shadows as a
  child shader (identity matrix, so it reads the same pixels) in the same pass, which returns the greater of the two
  alphas instead of stacking two black layers. Since 2026-12-23 only the classic mode shows both (`MapEffect.getMode`). The edge of the water shades the *land* side by `SHORE_DROP`,
  as the issue's done-when says, although its text calls water lower.
- 2026-12-21 – A shade decided by tile heights can only change at tile borders, but the soft borders (#1246) bend the
  drawn edge of woods and water by up to 3 pixels and the shore tiles are round, so the contact shade lay as a square
  frame beside and under them (#1241). Only square things (buildings, houses) are shaded by tiles now; woods count as
  flat (`ContactShade.castHeight`), and the shore is shaded by pixels: `CONTACT_SHADE_SHADER` shares `DRAWN_GROUND`
  with the tile shader (`wetPixel`, `bentPlace`, so it reads the same atlas pixel the map draws) and looks for water on
  rings around the pixel, only within a tile of a water or shore tile. A rendering test of such an overlay compares
  the picture with and without it, against the blue pixels of the picture itself, and watches only the part the
  power plant of `builtCity` does not shade.
- 2026-12-21 – The water depth (`WaterDepth`, `WATER_DEPTH_SHADER`) reads a mask whose alpha is 1 on open water, about a
  half on a shore tile and 0 on land, with linear filtering: the mean over two rings of 8 points is the depth, and
  `clamp((alpha - 0.75) * 4)` at the pixel itself keeps land and the land part of shore tiles exactly untouched and
  fades the overlay out toward shore tiles without a tile-aligned seam. `rememberLoopClock` is the shared clock of the
  water mirror and the glitter.
- 2026-12-21 – The view glide (`ViewGlider`, #1219) changes the `MapView` itself at every frame (the tile kept under the pointer
  as a fractional tile position, so the rounding of one frame does not add up), instead of drawing a shifted copy, so
  hit tests, the mini map and the scroll bars always see what is shown. It reads a change it did not make as the
  player taking over and ends the glide, which is how a drag, the scroll bars and a resize cancel it.
- 2026-12-21 – The shader of the mini map (`MINI_MAP_SHADER`, `MiniMapShading`) tints only the map of the zones; the
  overlay maps keep their colors, because their legends name exact colors. The shader reads picture coordinates (a
  local matrix scales the picture to the box) and keeps the shader of the picture it last got, so a shimmer frame copies
  no bitmap – a test of it draws `MiniMapShading` straight into a canvas with a phase instead of waiting for the clock.
- 2026-12-21 – A Kotlin `const val` that refers to a `const val` declared further down in the same file fails with
  "must be initialized", so a shader source built from constants (`TileShader.kt`) declares the parts before the whole.
- 2026-12-21 – A rendering test of a new way of sampling stays green against the old code when sharp bilinear has the
  same property (only two colors, a kept checker pattern); only a measure that tells them apart, such as the largest
  step of a diagonal, goes red first (#1238).
- 2026-12-21 – A new `MapEffect` constant breaks the compile of `CityMapState.show` and `CityMapEffectSwitchTest` until
  both have a branch for it.
- 2026-12-21 – A `SideEffect` that reads a delegated state must copy it into a local `val` first.
- 2026-12-21 – A view follows a change of the mode only through `CitySettings` → `optionsChanged()` of the city events
  (`GraphBoard`) – subscribe to it.
- 2026-12-21 – A third column in the legend of the graphs narrowed the plot of a small window until `drawYears` coerced
  into an empty range and threw, and a fourth row of a column does not fit `GRAPHS_HEIGHT` (176) – test a new curve at
  the narrowest width.
- 2026-12-21 – A pixel test of the large map must check a pixel away from the query card, which is drawn at the tile of
  the answer (`CityMapRouteLineTest`).
- 2026-12-22 – The game ships no font, so width tests measured the Noto Sans of a desktop locally and the wider DejaVu
  Sans in CI, and failed only there (`RulesWrapTest`, `StatusBarLightWidthTest`) – on Linux every test task now draws in
  DejaVu ([BUILD.md](BUILD.md#fonts-of-the-tests)); a limit measured in the running game still needs room for that font.
- 2026-12-21 – Find a text field in a Compose test with `hasSetTextAction()`, not by its English text, or the test fails
  in other locales; a text field without a label needs a fixed height (56 dp), or a dialog grows by 2 px while typing.
- 2026-12-21 – Under strong skipping a composable redraws only for a new parameter – hand it a fresh immutable view
  record (`RulesView`) after each change, not the mutable model.
- 2026-12-21 – New events of `RecordingToolFeedback` need a counter of their own, not the `events` list, which
  `ToolControllerTest` and `ToolControllerChalkTest` expect to stay empty.
- 2026-12-22 – `builtCity { … }` sets the money only after its block – change the funds with `.also { … }` behind it.
- 2026-12-22 – A `Popup` inside a layout of its own needs a `Box` as anchor; clicks of `runComposeUiTest` do not close a
  popup, `ImageComposeScene.sendPointerEvent` does (`MomentPopupPointerTest`).
- 2026-12-22 – A scroll bar has no intrinsic height (`IntrinsicSize` fails with "out of range") – let the list decide
  the height and lay the bar over it with `propagateMinConstraints` and `matchParentSize` (`MomentList`).
- 2026-12-22 – A leak test must not use the city that a field of the test holds itself, or it can never be released.
- 2026-12-22 – `assertDoesNotExist` on a tag that no composable ever gives is always green – show such a test red once
  with a discarded change.
- 2026-12-22 – `performScrollTo` never returned for a row inside a sideways and a downward scroll with DejaVu, and no
  timeout of the test ends that loop – bring the row into view with `requestFocus()`, as the keyboard does
  (`GraphNarrowPaneTest`).
- 2026-12-22 – `SeededTiles` of the rendering tests uses numbers up to 1023 although only 960 classic tiles exist, so
  new tiles start at 1024. The picture of the tile numbers holds the phase of a loop in its blue byte (`PHASE_STEP` in
  `MapScaling.kt`), which allows loops of at most 31 pictures.
- 2026-12-22 – `setReducedMotion` of the city map also stops `particlesRunning` – a test that needs reduced motion in a
  running game sets the latter afterwards.
- 2026-12-22 – An effect that stands still with reduced motion says `animates = false`, which also puts it into the
  quality "Low" – add it to `STANDING_LOOPS` of `EffectPresets` when it has a frame loop of its own (#1233).
- 2026-12-22 – Every row of the palette makes it higher, and no test looks at a low window – think of the smallest window
  when a part grows (`ToolPaletteScrollTest`).
- 2026-12-23 – `MapFilm` draws every GPU effect without a display and is the quickest way to judge a group of
  pictures, but a large section takes seconds per frame and many frames exceed the limit of five minutes per test –
  draw small sections in several tests.
- 2026-12-23 – `MapFilm` redraws a moved sprite only after `MapListener.spriteMoved`, and `MonsterSteps` follows one
  route for all monsters, so two test monsters cancel each other's dust – use one, and report its move.
- 2026-12-23 – The heat haze slants everything within two tiles above a fire or a power plant, which looks like a
  drawing error in a still picture – switch the effect off before judging the drawing.
- 2026-12-23 – A focus ring shows in a Compose test only if `LocalShowsFocusRing` is provided inside
  `MicropolisTheme`, because the theme sets it.
- 2026-12-23 – Compare an effect that moves pixels between picture sets of 16 and 32 pixels by the mean of 2 × 2
  pixels, and half transparent pictures by their alpha, or rounding makes the test red.
- 2026-12-23 – A pixel of brightness 200 or more on a building tile shines at night (`NightTint.LIGHT_LUMINANCE`),
  white flowers and seats included – keep light details below it ([ART_DIRECTION.md](ART_DIRECTION.md)).
- 2026-12-23 – Compose for desktop reports a pointer that only rests as a `Move` again – a hover handler that acts on a
  move compares the position with the last one (`MapPointer`).
- 2026-12-23 – A button that changes its meaning in place keeps the keyboard focus, so a second Enter presses the new
  one (*Next* became *Skip Step*) – move the focus to where the player acts next.
- 2026-12-24 – A shader that walks a ray in steps (`SHAPED_LIGHT_SHADER`, 3 pixels) steps over whatever is thinner than a
  step, so a chimney 4 pixels deep had no shadow and a beam 3 pixels high one of single dots – make the hit window half
  a step wider than the body is deep, and leave thin beams and ropes out of the heights (`flat` in `relief.px.js`).
- 2026-12-24 – Heights are whole pixels, so a slope falls by 0 and 1 in turn and a normal from the direct neighbors draws
  stripes on it – take the mean over two pixels where the fall is small, and the direct neighbor at an edge.
- 2026-12-24 – `swipeRight()` does not move a slider that stands at 0, `down(center); moveTo(centerRight); up()` does; arrow keys of
  `performKeyInput` reach a control only after `requestFocus()`.
- 2026-12-24 – The settings dialog is as tall as its tallest section and must fit into 640 dp (`SettingsEffectsLayoutTest`) – put
  new switches into a section with room.
- 2026-12-24 – A new part in the status bar squeezes the demand gauge at 800 to 1240 dp – add the text to a caption line,
  which has room.
- 2026-12-24 – `ShownSearch.show` compares the search with `equals`, and a method reference on a field
  (`rule::getAsBoolean`) binds the object of the moment – let the search ask the field through a method of its own
  (`MiniMapSearches.isRailRoad`), or it keeps the rule of the city before.
- 2026-12-24 – `onFocusChanged` reports `false` while a focused card is being removed, before effects run – ignore it then
  if the focus has to return to the map (`ForecastOverlay`).
- 2026-12-24 – A release test of a composable bites only if both cities share the holder that lives as long as the window
  (`ScenarioCardReleaseTest`) – break the undo once to see it fail.
- 2026-12-24 – The Compose module has no `junit-jupiter-params`, and a test that measures text needs `registerGraphics()`.
- 2026-12-24 – The playtest `screenshot` knows neither legend, theme nor scale – render the composable for such pictures.
- 2026-12-24 – `commonMain` of the Compose module sees foundation, gameplay and client only on the desktop, and `build`
  does not compile its Android target – after a change there run `:micropolis-presentation-compose:compileAndroidMain`
  and pass plain values from `jvmMain` (`WindTexts`).
- 2026-12-25 – A dialog window is centered for the size it opens with and grows to the right and down, so a dialog that loads its
  content later hung off the screen, which no headless test showed – hand over what is known before it opens
  (`KeptScores.onceRead`), and try a new dialog in the running game twice, from every place that opens it.
- 2026-12-25 – Nodes with `clearAndSetSemantics` are not found by their text – a test that a row is gone must look for the content
  description, or it is green for nothing.
- 2026-12-25 – `performScrollTo` hides that something lies below the fold – assert first what is displayed without scrolling.
- 2026-12-25 – A composable that waits with `withFrameNanos` hangs in tests – use `onPlaced` to act once something has its place.
- 2026-12-25 – Kotlin with `-Werror` refuses the constructor `Locale(String)` – use `Locale.forLanguageTag`.
- 2026-12-25 – The coordinates of `ImageComposeScene` are pixels, not dp.
- 2026-12-25 – Labels of menus end with a letter in parentheses in ja, zh_CN, hi and bn – take it off with `MenuKeySuffix` before
  showing such a text outside a menu.
- 2026-12-25 – `TextStyleTest` takes an English text without a full stop for a label and wants title case – add parts of sentences to its `FRAGMENTS`.
- 2026-12-25 – A Compose UI test that pastes presses Meta on macOS and Ctrl elsewhere, and exact pixel colors differ on macOS – choose the key by system and compare colors with a tolerance.
- 2026-12-25 – `bringIntoView` scrolls every scrolling ancestor, so a list that arrives late can scroll its dialog away – scroll only the inner state.
- 2026-12-25 – `focusRequester` with `focusRing` on a `Text` does nothing without `focusable()`, and the initial focus of `DialogButtons` beats one asked for in a `LaunchedEffect`.
- 2026-12-25 – A new parameter with a default before a trailing lambda changes the Java overloads of a `@JvmOverloads` function – add it at the place that keeps the calls of Java, or change them too.
- 2026-12-25 – `GuiStrings.STRINGS` keeps the locale of its first load – pictures in another language need a test run of their own.

## Coverage gates

- 2026-12-22 – A local `build` writes no coverage report; the files named below appear after
  `./gradlew -p <module> jacocoTestReport` ([BUILD.md](BUILD.md#coverage-reports-and-the-coverage-of-main)).
- 2026-12-14 – JaCoCo's gate counts a source line once, while summing the class rows of `jacoco.csv` counts a line
  shared by several classes once per class, so the sum reads slightly higher (playtest: 96.90 % against 96.89 %) –
  take a new gate from the last `LINE` counter in `<module>/build/reports/jacoco/test/jacocoTestReport.xml`.
- 2026-12-14 – Each JaCoCo gate counts only the tests of its own module, so splitting a module drops the coverage of a
  part whose classes were exercised by the tests of another (the front end subsystems fell from 83 % to 78 %) – move
  the tests that exercise only one part with it, and show that coverage did not decrease with the aggregate report in
  `micropolis-distribution/build/reports/jacoco/testCodeCoverageReport/testCodeCoverageReport.csv` against `main`.
- 2026-12-14 – Moving well-tested classes out of a module lowers its line coverage even though no remaining class loses
  any (moving `gui.input` dropped the front end subsystems from 86.4 % to 84.9 %) – close the gap with tests for the
  largest uncovered classes left behind (`awk -F, 'NR>1 && $8>0 {print $8, $2"."$3}'
  <module>/build/reports/jacoco/test/jacocoTestReport.csv | sort -rn | head`), never by lowering the gate.
- 2026-12-17 – The compose module's coverage gate counts every line, and a default lambda of `compositionLocalOf` counts as an
  uncovered line unless a test composes without a provider – test that default (`GuiTextCompositionTest`) rather than
  lowering the gate.
- 2026-12-22 – `micropolisj.presentation.compose.window` is at the 30 classes of `PackageStructureTest`, which only a full build or
  the distribution module shows – put a new class into a package of its own topic (as `compose.timing`).
- 2026-12-17 – Before touching `MainWindow`, compute the headroom of the window gate from
  `micropolis-presentation-window/build/reports/jacoco/test/jacocoTestReport.xml` (last `LINE` counter) – a new dialog
  class there failed it three times (#817); build dialogs in the compose module and keep one call in `MainWindow`.
- 2026-12-17 – A new untested adapter (a window or dialog host) lowers the coverage of `micropolis-presentation-window` below
  its gate, and `MainWindow` sits at PMD `GodClass` – put the dialog logic into `micropolis-presentation-compose`
  (`jvmMain`, 80 % against a 50 % gate), keep a thin Java host behind a small interface (`PromptDialog`, `GameWindow`) and
  test the callers with a fake (`MainWindowTest`); `FrontEndArchitectureTest` moves any class without a platform API to the client.

## PMD, SpotBugs and architecture tests

- 2026-12-14 – PMD's `CouplingBetweenObjects` counts only the types of fields, parameters and return values, not
  those used inside method bodies, and `CityParts` and `City` sit exactly at its threshold of 20 – a
  new type in their signatures has to replace one, moving a call into a helper does not help.
- 2026-12-14 – `PackageStructureTest`'s `PACKAGES_STAY_SMALL` rule already held the bare `micropolisj.gameplay` package
  at its 30-class limit before issue #503; a new public persistence facade there (`CityRecords` renamed to
  `CityStorage`) had to reuse the existing file (`git mv` + merge) instead of adding one, and could not move to
  `gameplay.persistence` either, because that package is `CITY_MODEL` and must not depend on the `GAMEPLAY` classes
  (`CityParts`, `CityEval`, `City`) the facade needs (`CITY_MODEL_IGNORES_GAMEPLAY`).
- 2026-12-14 – SpotBugs `EI_EXPOSE_REP*` calls a type mutable if it has a method starting with `set`, `add`, `remove`
  and the like, interfaces included – name the methods of a role interface that views keep after the task
  (`subscribe`, `fundRoads`), instead of suppressing the finding.
- 2026-12-17 – PMD `TooManyMethods` counts test classes too and shows only in `build`/`pmdTest`, not in `test --tests` –
  after a new test run `-p <module> pmdTest` at once, and put a new behavior group into a test class of its own.
- 2026-12-18 – SpotBugs `EI_EXPOSE_REP2` flags a constructor that stores a collaborator with `set*`/`toggle`-like methods;
  keep only the actions instead (`MenuActions`: a map of method references by key), and read the findings in
  `<module>/build/reports/spotbugs/main.txt`, which `quick-check.sh` prints.
- 2026-12-18 – SpotBugs `EI_EXPOSE_REP2` also fires for the private setters that Kotlin generates for delegated properties
  (`by mutableStateOf`) – keep `MutableState` fields instead of delegates in classes that store collaborators.
- 2026-12-18 – The root package `micropolisj.presentation.compose` is at the 30-class limit of `PackageStructureTest`, so one
  more top-level Kotlin file or class breaks distribution – put a new one into a package of its topic (`compose.focus`).
- 2026-12-19 – PMD `DoNotUseThreads` flags every `Thread` in the source, `Thread.ofPlatform()` included – give work that
  blocks an `Executor` of `MainWindow.backgroundThread()`, which carries the one justified suppression.
- 2026-12-22 – `DoNotUseThreads` flags every `ExecutorService` too, `ForkJoinPool.commonPool()` included – for CPU work
  that never blocks outside the game, pass `task -> ForkJoinTask.adapt(task).fork()` as the `Executor` (common pool).
- 2026-12-20 – The constructor of `MainWindow` sits at the PMD `NcssCount` limit (59 statements) and `MainMenu` at `CouplingBetweenObjects` 20 – pass collaborators inline as arguments (`Restores` groups the two ways back), and a new switch in the settings goes to the section with room: the Game section is the tallest and `SettingsContentSizeTest` fails at 200 % in French with one more row there.
- 2026-12-20 – The constructor of `MainWindow` hit the PMD `NcssCount` limit again with one new statement; inlining a single-use local (`MenuWindows windows`) freed it. In tests, `@CsvSource` rows that repeat a word fail PMD `AvoidDuplicateLiterals`, a `checkNotNull` counts as a second assert for `UnitTestContainsTooManyAsserts` (NullAway still rejects `Map.get` there) – look the value up in a `switch` helper that throws for unknown names, and write red-run stubs without unused fields, because `-Werror` turns those into a compile error.
- 2026-12-20 – `micropolisj.presentation.compose.map` is at the limit of 30 classes (like the root package of the compose
  module), and only `PackageStructureTest` of distribution says so – keep new state in existing classes or a new package.
- 2026-12-20 – A new Kotlin file with a top-level function counts as a class there too (its `…Kt` facade), so the
  sprite shadows needed two places and the pie menu composables moved to `compose.pie` – move a topic with no
  dependency back on `map` when the package is full.
- 2026-12-20 – The ArchUnit slices of the client are the first package segment, so `setting` must not use `maplook.*`
  (`setting → maplook → map → game → setting` is a cycle): `MapEffect` lives in `setting`, the gate in `maplook.effect`.
  The dialogs have no scroll of their own, so a long section scrolls inside itself (`EffectRows`).
- 2026-12-21 – The packages `answer` and `command` of the playtest are at the 30-class limit – new commands and answers
  go into a package of their topic (`command.loan`, `answer.loan`, `answer.budget`) with a `package-info.java` and an `opens` in
  `module-info.java` for Jackson.
- 2026-12-21 – PMD `NonPrivateMethodCanBeStatic` makes a getter of a client model that reads no state static, so Kotlin
  calls it on the class (`LoanModel.getStepText()`); helpers of a test class count toward `TooManyMethods`, so shared
  ones go into a fixture class (`LoanFixture`).
- 2026-12-21 – A map from every constant of an enum trips PMD `AvoidInstantiatingObjectsInLoops` or Error Prone
  `EnumOrdinal` when filled by hand – build it with `Maps.toMap(EnumSet.allOf(…), …)`, and read it with
  `checkNotNull(map.get(…))`, because NullAway takes `Map.get` as nullable.
- 2026-12-21 – PMD `ShortMethodName` rejects a factory named `of`, PMD `UseVarargs` flags `int[]` parameters of test
  helpers, and Error Prone `UnusedVariable` and identical branches fail red-phase stubs – let a stub return a constant.
- 2026-12-21 – A hand-written constructor that stores `CitySettings` gets SpotBugs `EI_EXPOSE_REP2`, a Lombok one does
  not (`lombok.config` marks it generated) – keep `@RequiredArgsConstructor` (`PollutionSources`), private with a static
  factory where something has to be computed.
- 2026-12-21 – `gameplay.building` was at the 30-class limit until #1278 moved `CongestedRoads` to `route`, and
  `compose.effect` is at 30 too – a new map effect or drawing goes into a package of its topic (`compose.flow`,
  `compose.route`).
- 2026-12-21 – A new `query.*` fragment key must join `FRAGMENTS` of `TextStyleTest`, and a translation must carry the
  same `choice` placeholders as the English text (`BundleCompletenessTest`), ja and zh_CN included.
- 2026-12-21 – `CityFileSections` sits at the cyclomatic limit of 9 – a new section gets a class of its own
  (`TrafficHistorySection`, `BudgetSection`).
- 2026-12-21 – `TextStyleTest` wants Title Case in rule titles, prepositions of four letters included ("From"); Error
  Prone `BooleanParameter` wants `/* rule= */ true` at a boolean argument; PMD wants the imported constants of
  `TileConstants` and the fields of a class before its methods.
- 2026-12-21 – The root package `micropolisj.gameplay` holds exactly 30 classes (`packagesStaySmall`) and `CityParts`
  sits at `CouplingBetweenObjects` – a new service goes into a subpackage (`power`) and is built where it is used.
- 2026-12-21 – Error Prone `ImmutableEnumChecker` forbids a `List` field in an enum (return it from a `switch` with
  `ImmutableList.of`, as `PieKind` and `RuleGroup` do), `InconsistentOverloads` forbids overloads with another order
  of parameters, and PMD `AccessorNaming` turns a method that only assigns a field into a Lombok `@Setter`.
- 2026-12-21 – PMD `ExcessiveImports` counts static imports too – refer to many enum constants as `CityRule.X`.
- 2026-12-22 – PMD `TooManyMethods` leaves out `get`, `is`, `has` and `set` methods, but counts those named `can…` –
  name a predicate of a class at the limit `is…` (`GrowthZone` is at the limit).
- 2026-12-22 – PMD `ExcessivePublicCount` counts the constants of an enum (limit 45), so `CityRule` carries the one
  justified suppression – a new rule needs none. A public constructor that stores a `CityMap` gets SpotBugs
  `EI_EXPOSE_REP2`; take the read-only `TileView` instead (`SeparateGrids`).
- 2026-12-22 – A new rule changes the hit counts of `RulesModelSearchTest` and `RulesSearchTest` when its texts contain
  "fire", the word they search for – run both after adding a rule; `quick-check.sh` of the engine does not.
- 2026-12-22 – PMD `UnitTestContainsTooManyAsserts` counts every call of a method named `check…` or `assert…`, own
  helpers included – name a helper of a test after what it does.
- 2026-12-22 – `gameplay.overlay` must not use `gameplay.route` (package cycle) – pass in what it needs from there.
- 2026-12-22 – `micropolisj.presentation.client.maplook.motion` holds 30 classes too, and a Kotlin file with only a
  top-level function counts as a class – put the clock of a new effect into `compose.motion`.
- 2026-12-22 – `OverlayScans` is at the PMD limits of coupling and methods – new state of the scans goes into a class it
  hands out (`CityCenters`), not into a method of its own.
- 2026-12-23 – `DeterminismArchitectureTest` forbids `java.util.concurrent` in gameplay, `CopyOnWriteArrayList` too –
  replace the listener list on every change instead (`CityEvents`).
- 2026-12-23 – `CityPartsArchitectureTest` runs in the distribution module only and lists the classes that may know
  `City` – give a new client or window class a record of the parts it needs (`LessonCity`, `WatchedCity`).
- 2026-12-23 – A `ReleaseProbe` on a `City` misses a view that holds only parts of it – probe `city.getCityMap()` too.
- 2026-12-24 – Jackson buffers the unknown properties of a record, so a `DeserializationProblemHandler` sees them without
  their line – collect them with a `@JsonAnySetter` map whose value type reads the line (`UnknownMember`). A custom
  deserializer extends `StdDeserializer`, because `Nulls.FAIL` fails on one without `handledType()`.
- 2026-12-24 – An exhaustive `switch` over all values of `MicropolisTool` breaks `CyclomaticComplexity` – use an `EnumMap` and a test
  that every tool has an entry.
- 2026-12-24 – At the limit of 30 classes: `micropolisj.gameplay.overlay`, `client.setting` and `presentation.playtest`;
  `OverlayScans` is at the coupling limit of PMD (20), so new state goes into the scan that owns it.
- 2026-12-24 – PMD counts a `set…` method with more than one statement towards the ten methods of a class and rejects a
  `switch` with 27 labels – use two sets and a test that they cover the enum (`PreviewedTools`).
- 2026-12-24 – `CityPartsArchitectureTest` keeps client classes from taking a `City` – pass the `MapSource`, the events and
  suppliers of the few values (`ScenarioCardModel`).
- 2026-12-24 – `BundleCompletenessTest` compares the placeholders of all languages, so a plural pattern needs the same
  branches in each of them, also where the language has no plural.
- 2026-12-25 – `UnitTestContainsTooManyAsserts` also counts `checkNotNull` and methods called `verify…` or `check…` – name helpers of
  a test differently.
- 2026-12-25 – `DoNotUseThreads` also flags `FutureTask` – `CompletableFuture.supplyAsync(task, Runnable::run)` does the same.
- 2026-12-25 – `DataClass` flags a class that holds only constants – put them where they are used.
- 2026-12-25 – Client packages must not form cycles, which only distribution checks – run `quick-check.sh --arch` right after adding a
  package.
- 2026-12-25 – Classes of the client may not take a `City` (`CityPartsArchitectureTest`), and in the window module only `MainWindow`
  may read the clock – take the parts and a `Clock` instead.
- 2026-12-25 – `Stream.iterate` with a predicate needs Android API level 34 – write a loop in the foundation, gameplay and client
  modules.
- 2026-12-25 – `CityViews` (29), `NewCityDialog` of the window module and `TutorialWindow` (test) are at the import limit of PMD – hand
  them one object instead of three.
- 2026-12-25 – A placeholder of a text must be the same in all ten languages, and a Jazzer `@FuzzTest` with a `String` gets `null`
  unless it has Jazzer's own `@NotNull`.
- 2026-12-25 – PMD counts calls whose name starts with `check`, `verify` or `assert` as assertions, and `DoNotUseThreads` flags `Executors.newVirtualThreadPerTaskExecutor` too.
- 2026-12-25 – SpotBugs `EI_EXPOSE_REP` also flags a record that holds a `SecureRandom` or a class with `clear…` methods – pass a `Supplier` or a narrow interface.
- 2026-12-25 – The architecture tests of the window module refuse a class without a platform API and any system clock outside `MainWindow` – logic goes to the client, the clock is passed in.
- 2026-12-25 – Jackson's `FAIL_ON_MISSING_CREATOR_PROPERTIES` also demands `@Nullable` members – mark the required ones with `@JsonProperty(required = true)` instead.
- 2026-12-25 – `Files.walk` throws `UncheckedIOException` while it is read, and the read timeout of `HttpURLConnection` counts for each read, not for the answer – catch the first and limit the whole answer separately.

## Performance

- 2026-12-19 – Compose Desktop draws an `ImageBitmap` through `Image.makeFromBitmap`, which gives a mutable bitmap a new
  image on every draw (without copying it on the CPU), so a GPU renderer uploads it as a new texture each frame – draw
  large pictures that rarely change from a bitmap made with `setImmutable()` (`MapChunk`), which keeps its texture; a part
  of a picture keeps the shader placement of the whole picture (`origin` in `MapScaling`), or scaling rounds differently.
  On the CPU (software rendering) a runtime shader is interpreted and costs several times a plain image draw (pixelated map
  at 1280 × 800: 0.3 ms as an image, 6.5 ms as the exact shader), which was accepted for exact pixels (#919).
- 2026-12-19 – A step of the engine takes 20 µs, but took 7 ms in the game, because a `MapListener` runs for every step
  (five a frame at the fastest speed) and the large map drew all looping tiles each time (#928) – profile the running
  game, not only the engine, and time a step with Flight Recorder's `method-timing`
  ([docs/PERFORMANCE.md](PERFORMANCE.md)); `jdk.CPUTimeSample` blames the wrong methods (safepoint bias), and wall
  clock times of a benchmark vary with the builds of other sessions, so compare thread CPU time (`tools/StepProbe.java`).
- 2026-12-19 – Moving the drawing of the small map from the step into a frame callback (`withFrameNanos`, woken by a
  conflated `Channel`) cut the step to a quarter but raised the CPU time of the game by 40 %: of five reports a tick the
  waiting receiver takes the first and the channel keeps another, which asked for a second, empty frame – empty the
  channel in the frame (`MiniMapPicture`), and after moving work out of a step also compare the CPU seconds of
  `energy.sh` and the number of frames ([docs/PERFORMANCE.md](PERFORMANCE.md)), not only the time of the step.
- 2026-12-20 – A map layer with a new tint takes about 70 ms to build in a test JVM (the atlas alone 4–12 ms warm, the
  rest is drawing the chunks), so a tint that changes with the time of the day would stutter at fast speed; the light of the
  day is mixed in the tile shader between the cached atlases of the four phases (`MapLayer.lightAtlas`, `lightMix`), which
  costs no layer and no atlas per step (#1204); the four are built in the background (`LightAtlases`)
- 2026-12-21 – `ScanAllocationTest` passed in full builds (cache, other forks warming the JIT) for several merges while
  it failed alone: a `new CityLocation` per plant and an unmodifiable view with its iterator per bridge allocated in
  every scan (#1321 to d78f8324) – after a change to the map scan run it alone with `-p micropolis-gameplay test
  --tests ScanAllocationTest --rerun`.
- 2026-12-21 – A for-each loop over an `ArrayList` allocates an iterator, enough to break the 100-byte budget of a
  scan (`PowerRefreshAllocationTest`), and PMD `ForLoopCanBeForeach` forbids the index loop – remove the loop instead.
- 2026-12-22 – A coroutine that waits in `withFrameNanos` makes Compose render the window even if it then changes nothing
  (`FrameRecomposer` invalidates while the frame clock has awaiters), so a loop that skipped frames by itself still drew
  at the rate of the display – sleep with `delay` up to the next beat (`EffectBeat`) and decide by the number of the beat, not by
  a minimum step, because jitter would halve the rate. Whoever sleeps between frames tells the `FrameMeter` so
  (`rest()`), or the budget of the effects takes the sleep for a slow computer. A test of aligned clocks must start them
  several frames apart, or they are aligned by accident.
- 2026-12-22 – `Canvas.drawVertices` has no anti-aliasing and draws its arrays whole: good for many particles in one call
  (`RectBatch`, the unused rest holds triangles without an area), but cars at fractional places changed their shape at
  most zooms, so they stay single rectangles.
- 2026-12-22 – `settings::has` as an argument allocates a lambda at each call and breaks `ScanAllocationTest` – pass the
  settings in a hot path (`TripRoads.usesStations`).
- 2026-12-24 – A `Clip` of Java Sound buffers about a second and cannot be faded or moved while it plays – mix in software
  (`AmbienceMixer`), with one line for everything.

## Build, CI and packaging

- 2026-12-24 – The website renders the README section "Play" as its page *Install and play*, but copies no pictures of the
  README, so a relative picture there turns the check "Check the site" red – put README pictures outside that section.
- 2026-12-13 – GNOME Shell ignores window icons and takes dock icon and name only from an installed `.desktop` file
  matched by `WM_CLASS` (`micropolisj-Micropolis`, derived from the main class; `packaging/linux/Micropolis.desktop`) –
  a plain JAR start cannot show the icon without writing files.
- 2026-12-15 – A release published with `GITHUB_TOKEN` does not trigger the `release` event of other workflows, so `release.yml`
  starts `website.yml` itself with `gh workflow run` (`workflow_dispatch` is the exception to that rule); and `npm audit` findings
  of transitive packages break `dependency-review` (`fail-on-severity: moderate`), so `website/package.json` pins fixed versions
  with `overrides` until the parent packages catch up.
- 2026-12-15 – apt reads `file://` sources as the user `_apt`, which may not enter `/home/runner` (mode 750), so a
  local repository fails with "Permission denied" – pass `-o APT::Sandbox::User=root` (`smoke-test.sh`, `website.yml`);
  and `xvfb-run` as process 1 of a Docker container hangs after the script ends – test the smoke test in a container
  with `docker run --init`.
- 2026-12-15 – On a machine with Docker, LXD containers have no network (Docker sets the `FORWARD` policy to drop), so
  `snapcraft pack` fails in `apt-get update` – build in a container `ubuntu:24.04` with the host's snapcraft
  (`-v /snap:/snap:ro`, `snapcraft pack --destructive-mode`), then pack `prime/` with the host's `snap pack`; the Docker
  snap only mounts folders below the home folder that are not hidden.
- 2026-12-15 – Inside the snap, `user.home` is the real home folder, but the interface `home` denies its hidden
  folders, and a shell under another AppArmor label than `unconfined` (the Claude desktop app's) may not signal the
  snap's processes – so `packaging/smoke-test.sh <file.snap>` reports a process left running in such a session, while
  CI passes; the jpackage launcher expands `${VAR}` in its `.cfg`, which `prepare_snap` uses for `SNAP_USER_DATA`.
- 2026-12-17 – A new project dependency of a Kotlin module (for example `runtimeOnly(project(...))`) fails the
  configuration cache with "Resolved … which is not part of the dependency lock state", and `-p <module> resolveAndLockAll
  --write-locks` did not write the lock – run `./gradlew allDependencies --write-locks` from the root instead.
- 2026-12-18 – Skiko's `libskiko-linux-x64.so` needs `libGL.so.1`, which the core24 snap lacks (`libgl1` in `snap/snapcraft.yaml`),
  and `xdotool search --name` found none of the snap's windows although `getwindowname` reads them – the smoke test
  searches by class `micropolisj` and matches the names itself (`find_window`); without the library the Compose
  dialog throws in the event thread and its window stays unmapped, which looks like "no window".
- 2026-12-18 – The Dock icon on macOS comes from `java.awt.Taskbar.setIconImage` (`AppIcon.installTaskbarIcon`), not from
  the window icons, so `java -jar` showed the Java icon – nothing headless can show the Dock, so the tests only pin the
  image and that systems without a taskbar are ignored; the name under the icon stays "java" without `-Xdock:name`
  or a jpackage app bundle.
- 2026-12-20 – jpackage resets the modification time of the JAR on every copy (also from a finished app image into a deb),
  and an AOT cache (JEP 483) or any archive made beforehand checks it, so only an archive the installed game writes on
  its first run can match (`packaging/jvm-options.sh`); the runtime that jlink makes has no CDS archive unless
  `--generate-cds-archive` is given (which needs `bin/java`, so no `--strip-native-commands`), and without that archive
  `-XX:+AutoCreateSharedArchive` only warns. Java's `user.home` comes from the system's user database, not from `$HOME`, so
  a measurement with another home needs `JAVA_TOOL_OPTIONS=-Duser.home=…` next to `HOME=…`.

- 2026-12-20 – GitHub blocks `pull_request_target` in public repositories by default since 2026-12-02: the run ends in
  `startup_failure` without jobs or logs and mails "No jobs were run" – react to `push` of all branches instead
  (`cancel-on-conflict.yml`), or `pull_request` where a conflict does not matter.
- 2026-12-24 – CI runners have no audio device, the smoke test fails on any `Exception` or `Error:` in the game's log,
  and `package.yml` runs on a pull request only for packaging changes, so the music broke it unseen – log what a
  computer may simply lack as a warning without a stack trace. To reproduce: give the game in
  `smoke-test.sh --staged-snap` a `--tmpfs /dev/snd` and `ALSA_CONFIG_PATH=/dev/null`, and delete `build/libs/*.jar`
  first, because `package.sh` keeps an existing JAR.
- 2026-12-24 – The first run of an installed game ends seconds later than all others, because the JVM writes the class archive
  then (`packaging/jvm-options.sh`), so a check after a fixed 2 s failed by chance – wait for the end of a process with a
  limit, and measure an end with the JVM options of the package, not with `java -jar` alone.
- 2026-12-25 – The website builds without network after `node scripts/generate-pictures.mjs --placeholders` with
  `MICROPOLIS_RELEASE_JSON=$PWD/tests/fixtures/release.json npm run build`; headless Chrome shows a blank page for
  `file://` – serve `dist` over HTTP.
- 2026-12-25 – Every page of the manual must have the skeleton of the English one – add a section in all ten languages at once.
- 2026-12-25 – Neither the build of the client nor `build` of the other modules finds a JDK call that Android 15 lacks, such as `Files.writeString`; only `:micropolis-android-check:build` does – run it with every change of foundation, gameplay or client.
- 2026-12-26 – The snap had no plug `network` up to 3.12.0, so AppArmor denied every socket and the game said "could not reach GitHub",
  while the smoke test listed the denial as a harmless probe – look for the cause before adding to `JVM_PROBES`. To try code in the
  confinement of an installed snap without `sudo`, copy the classes to `~/snap/<name>/common` and run
  `snap run --shell <name> -c '…'`; the plug `network` lets the JDK use only IPv4, because it hides `/proc/net/if_inet6`.
- 2026-12-26 – On a system without any font the game starts with a black window ("Could not load font"), because Java and Compose
  depend on none – a package that uses the Java of the system must require a font (`packaging/obs`); the `PKGBUILD` names none yet.
- 2026-12-26 – `org.flatpak.Builder` cannot see `/tmp`: started there, `flathub-build` writes `builddir`, `repo` and
  `.flatpak-builder` into the home folder – build in a folder below it. It also sets `SOURCE_DATE_EPOCH` itself, so
  `packaging/flatpak/install.sh` takes the release date from the time of a file of the source archive.

## The score server and its checker

- 2026-12-25 – The coreutils of Ubuntu in Rust drop leading zeros in `date +%s%3N`, and their `timeout -s KILL` exits with 124 instead of 137 – use `date +%s%N | cut -c 1-13` and accept both codes.
- 2026-12-25 – The Docker snap has a `/tmp` of its own, sees no hidden folders of the home directory (so no worktree in `.claude/`) and starts nothing with `no-new-privileges` – mount other folders below the home directory, or pipe `tar` into `docker exec -i`.
- 2026-12-25 – PHP inside a shell script passes ShellCheck when it is fed to `php --` through a quoted here-document.
- 2026-12-25 – PHP's `is_link()` says no for a link that leaves `open_basedir` – look at the resolved path too.
- 2026-12-25 – A test that a duplicate or unknown field is refused must stay within the allowed number of fields, or it sees the refusal for the number.
- 2026-12-25 – A held lock lets `curl` wait for good – give every request of a script `-m`.
- 2026-12-25 – One `php:apache` container with virtual hosts by name can test many broken copies of the server at once; old TLS needs a port of its own and `SECLEVEL=0`. Dependabot does not update the digest of that image in `score-server/tests/apache.sh`.
- 2026-12-25 – A mounted bucket needs the options for uid and gid and `metadata-cache-ttl-secs=0`, and a JAR is copied to `/tmp` before it starts.
- 2026-12-25 – `<Dockerfile>.dockerignore` next to the Dockerfile lets the build context be the parent folder.
- 2026-12-25 – The names of the online lists come from words of the game: words for weather have slang meanings and names of crafts can be names of castes – have a word read by a native speaker before it is added.
- 2026-12-25 – Files that `docker exec` creates have the umask 022 on GitHub and none with the Docker snap, so PHP could not append to a file of root there – run such commands with `-u www-data`.
- 2026-12-25 – Writing 10,000 small files takes about 10 s on the Windows runner – prepare them in `@BeforeEach`, which `@Timeout` on a test does not count.
- 2026-12-25 – Google wants 6 to 30 characters for the id of a service account, and the fake `gcloud` accepted `timer`, so the first real run stopped halfway – a fake refuses what the real service refuses; after a failure in the middle `setup-cloud.sh` can simply run again.

## Tools for agents

- 2026-12-22 – Stable Diffusion XL, with and without a pixel-art LoRA and with an own sketch as input, produced no usable
  building: wrong angle, far too much detail for 48 × 48 pixels, no common style – draw pictures with a program instead
  ([DRAWING.md](DRAWING.md#what-did-not-work-image-models) has the settings and the reasons).
- 2026-12-22 – `.claude/scripts/gradle.sh <arguments>` runs Gradle and prints only findings, failed tests with their
  reason, the number of tests and the result; the log is in `build/agent-logs/` – use it for every Gradle call of an agent.
  `NO TEST MATCHED --tests` (exit status 4) means a green build that checked nothing. Run it unfiltered: about half of the runs of the first
  day were piped into `tail` or `grep` despite the rule, so the hook `block-filtered-gradle.sh` refuses that now.
- 2026-12-22 – `.claude/scripts/wait-run.sh [seconds]` waits for the run of `gradle.sh` or `quick-check.sh` of this checkout and says
  whether it ended (with its output and status), is `RUNNING` (with the age of the last output) or `DIED` – use it when the
  tool moved a build to the background, and with `0` before reporting that a build still runs.
- 2026-12-17 – `.claude/scripts/quick-check.sh <module> [--arch] [--tests <pattern>]` lets Error Prone fix the mechanical
  findings, prints the others of the compiler, PMD and SpotBugs and then runs the tests (and the coverage gate, without `--tests`) of one module, with
  `--arch` also the architecture tests of distribution – run it after each larger step
  instead of waiting for `build`. The Kotlin compose module has no PMD or `test` task, so the script runs its `build`.
- 2026-12-14 – Spotless' Markdown formatter (flexmark) breaks YAML front matter (it turns the closing `---` into a
  heading underline), so project skills under `.claude/skills/` have none – Claude Code then takes the name from the
  directory and the description from the first paragraph, which must say when to use the skill.
- 2026-12-17 – `sd` takes a replacement that starts with `- ` (a Markdown list item) as an option – write `sd -s -- 'find'
  'replace' file`; for one-off Markdown edits `Edit` is simpler.
- 2026-12-18 – `sd` replaces **every** match, so adding an import after another one (`sd 'import a.B;' 'import a.X;\nimport a.B;'`)
  duplicates it wherever the text recurs – use `Edit` for a single place, or look at the result with `sd --preview`.
- 2026-12-19 – Every build reformats the `*.kt` and `*.java` files with Spotless (also a failed one, at compile), so an
  `sd` replacement written against the text before a build may miss it afterwards, and `sd` does not report a miss –
  run `./gradlew spotlessApply` first, check with `sd --preview`, and look at the result with `rg` or `git diff`.
- 2026-12-19 – The money, number and percent formats belong in `LocalizedNumbers` rather than in `GameFormats`; and `sd`
  turns `$` in a replacement into a capture reference, so edit Java strings that contain `$` (money) with `Edit`.
- 2026-12-18 – `.claude/skills/play-check/pref-shot.sh` takes screenshots of the game for given stored settings (theme, `ui_scale`)
  without a UI automation server; the Skia layer logs "Cannot create Linux GL context" under Xvfb and falls back to software,
  which is harmless. A Swing automation server sees no Compose window; drive the game by keys and screenshots.
- 2026-12-18 – xdotool under `xvfb-run` without a window manager does not deliver keys reliably – check accelerators with a window manager in the virtual display, or in a
  Compose UI test.
- 2026-12-20 – Killing the `java` of a measurement under `xvfb-run` left its Xvfb server running (38 of them after one
  session) – end the whole process group, and look at `pgrep -x Xvfb` and `pgrep -af micropolis` after every series.
- 2026-12-18 – In the main session a `cd` carries over to the next Bash call as long as it stays inside the folders of the
  session, so a `cd` into a subfolder makes later relative paths wrong; after a `cd` out of them, and in a subagent, the
  shell starts in its start folder again – start each command with `cd <worktree> &&`, and replace blocks with `Edit` or
  `sd`, never with `perl -0pi` (search-replace skill).
- 2026-12-19 – Reviewing many issues against the code cost minutes of `gh` calls and shell loops – `.claude/scripts/issues-sync.sh
  pull <milestone> <dir>` downloads the open issue bodies once, `check <dir>` lists the files and classes they name that the code
  lacks (half a second), `push <dir>` sends back only edited bodies; replace text in them with `sd -F -- 'find' 'replace'` (the
  `--` is needed when the text starts with `- `) and look at `diff` against the `.orig` file.
- 2026-12-20 – On Windows PowerShell a `gh --jq` expression with `|` or `\(...)` fails ("unknown arguments") because the shell
  mangles the quotes – read with `--json <fields> | ConvertFrom-Json` and filter in PowerShell; `.claude/scripts/actionlint.ps1`
  runs the pinned actionlint there (it also reports ShellCheck findings of the workflows if `shellcheck` is on the `PATH`),
  and the "State" section of an issue can be stale (#922 asked for what #1041 had merged), so compare it with `main` first
  (`/work-on-issue`, `/triage-issue`). The development PC has no battery and `energy.sh` knows only Linux and macOS
  (`energy.ps1` is its Windows twin and shows only the CPU seconds), so the hardware checks of #922 need another
  machine.
- 2026-12-24 – The shadows of clouds drift with the wind of the simulation: `CloudCourse` adds up the way and wraps it
  where the noise pattern repeats (`CloudDrift.PATTERN_TILES`), so a turn of the wind or of the clock (`PERIOD_MILLIS`)
  moves no cloud by a jump. Value noise with a `sin` hash gives other patches on the GPU than the same formula in doubles, so
  find where a test sees a cloud by rendering, not by computing. A `CityMap` test must scroll *after* the first frames, and
  every millisecond advanced costs a software-shaded frame at 4 fps, so drift tests raise the `speed` of `SmallMap`.
- 2026-12-21 – The calm zoom-out (`ZoomOutSampling`, `area` of `TILE_MAP_SHADER`) averages in linear light over a grid of
  taps inside the footprint of the screen pixel (`1 / scale` pixels of the tile pictures); the shader's `pixelAt` is the
  one place every tap goes through, so the other effects work at every zoom. Test it with a hand-made atlas and tile
  numbers drawn by `shadedMap` (`HandMadeTiles.kt`), not with the real tiles: dirt has a texture of single pixels, so a
  mean over scroll positions of a real city only measures rounding. Keep a hand-made map larger than the view, because
  the shader clamps to the edge pixel outside the map.
- 2026-12-21 – The blend of the animations (`FrameBlend`, `StepClock`, `blended` of `TILE_MAP_SHADER`) reads the
  next image from the table of the loops (`LOOP_TABLE` in `MapScaling.kt`), as it reads the image of now, so the blended
  pixel goes through `lit` like every other read of the atlas. The
  next step is unknown, so the share comes from the time since the last step and the length of the one before
  (`MapLayer.blendShare`, a clock passed in); a rendering test gives the share to the scene and compares pictures by
  what they have in common (colors between the two images), not by pixels at hand-picked spots. `MapScaling.kt` binds
  no blend with reduced motion, because `MapLayer` reports it.
- 2026-12-21 – A post effect that needs a picture per tile (`HeatHazeEffect`) gets the `Image` as a child shader whose local
  matrix scales a pixel to a tile and moves it to the corner of the map on the screen (`-origin * pixelScale`), so the
  shader reads the heat at `position` directly; the look (`HazeLook`) is a state of the effect that `HeatHazeLoop` writes
  from the view, so a scroll draws the layer again without composing. The old `Image` is not closed when the picture is
  made anew, because the layer may still draw with it until the look changes. Photo mode leaves the haze out, its look
  belongs to the view of the window. A test that waits for the effect to leave the list needs one more frame after the
  change (`advanceTimeBy`), because the loop reacts in the next one.
- 2026-12-21 – The haze and clouds high up (`Altitude`, `HIGH_CLOUD_SHADER`) reuse the noise of the cloud shadows (`CLOUD_NOISE`) and
  their clock (`rememberCloudClock` runs while either layer is on and shows); the field is moved by the parallax of the scroll in the
  `offset` uniform, so a test of the parallax draws `drawHighClouds` over an empty picture and compares alpha only (over tiles the
  blend depends on the ground). The strength comes from the device matrix at draw time (`tile * hypot`), as in `isZoomedOut`; photos
  are never smaller than 16 pixels a tile, so they stay clear.
- 2026-12-21 – Branches that all append to the ResourceBundles conflict at every rebase – rebase with
  `*.properties merge=union` in `$(git rev-parse --git-common-dir)/info/attributes`, remove the line afterwards, and
  check that the `# TODO translate` lines of bn and hi survived, because twice they did not.
- 2026-12-21 – `sd` reads `$name` in a Kotlin string template as a capture group – use `sd -F` for Kotlin.
- 2026-12-21 – `gh issue view --comments` printed nothing in one agent session – `gh issue view <n> --json comments`
  works.
- 2026-12-21 – `quick-check.sh micropolis-presentation-compose` does not run PMD of the client module, so a finding in a
  new client class shows only in its own module run – run `quick-check.sh` for every module the change touches.
- 2026-12-22 – `git reset --soft <milestone branch>` to squash commits takes back what the branch gained since the start
  of the work, without a message – rebase first, then squash, and read `git diff --stat <milestone branch>`.
- 2026-12-22 – Subagents of one session share its scratchpad and overwrote each other's files – give each issue a
  subfolder.
- 2026-12-22 – In Xvfb without a window manager the main window gets no keys after the start dialog, and
  `xdotool windowfocus` on it does not help either (on its `FocusProxy` child window it does) – click into the window first, and prove
  keyboard paths with Compose tests. `pref-shot.sh` needs `pause_in_background=false`, or the game stays paused after a
  dialog.
- 2026-12-22 – Issues that touch the same view merge without a conflict and then fail to compile (a new popup used the
  old signature) – build after every rebase, a clean merge is no proof.
- 2026-12-22 – `sd` interprets `\u…` in the replacement – double the backslash for the escaped ResourceBundles.
- 2026-12-22 – The `help` of the playtest is at its limit of 2500 characters – shorten a text there when a tool or
  command is added.
- 2026-12-22 – Never switch the branch of the main checkout during a milestone run: a build that ran at that moment tested
  `main` and looked green – compare the number of tests with the run before.
- 2026-12-23 – Another session may switch the main checkout to `main` while a milestone run merges there (it follows
  the sync rule of `CLAUDE.md`), and `git merge --ff-only` then lands on `main` – merge in a worktree that has the
  milestone branch checked out, behind `test "$(git branch --show-current)" = <branch> &&`.
- 2026-12-23 – `gradle.sh` cuts long AssertJ dumps, so the name of a failing element is lost – put it into `as(...)`.
- 2026-12-23 – One longer text in a Markdown table (`game-images/SOURCES.md`, `music/SOURCES.md`, `docs/MUSIC_DIRECTION.md`)
  pads the whole table again and conflicts in a rebase – take the file of the base and insert your rows again.
- 2026-12-28 – A low-pass filter with a fixed frequency made the high notes of a recorded trumpet 14 dB softer than its low ones –
  let the filter follow the key (`darker` in `tools/music/orchestra.py`), and measure every key after a change.
- 2026-12-24 – FluidSynth stops at the last MIDI event and cuts what still rings – the MIDI file needs an event after the last tone. A
  Fourier transform over a whole piece does not fit the processor cache – filter in blocks (`tools/music/filters.py`), which made
  the renders about three times as fast.
- 2026-12-24 – A maintainer who approves music by ear needs a short sketch of each new genre first: whole pieces were discarded
  before that (guitars, folk, too playful, always the same instruments), none after it.
- 2026-12-24 – An instrument hides traps that no level of a whole piece shows, such as an attack that is too slow for short notes or
  held notes that are louder than short ones – measure single notes in the length they are used, and give a final chord
  its own track.
- 2026-12-24 – Most clashes in composed pieces come from the same places: a dominant with a flat ninth in held pads, thirds
  under a melody whose chord is a plain triad, and the hum on G2 against a bass on A2 or F2 – look there first.
- 2026-12-24 – `Band.chords` of `tools/music/arrange.py` fails with "min() iterable argument is empty" when a triad loses a tone to
  the melody – leave a section that is only briefly accompanied out of `LEADS`.
- 2026-12-24 – Three disaster pieces kept every rule for game music and were rejected as slow and not alarming at all, because the
  rules for calm pieces (soft beginning, closed filters, long relief) took the tension out – ask first what a piece has to do to
  the player, and measure that: attacks a second, brightness, dissonance and the seconds until it is at full force.
- 2026-12-24 – Different composers fell into the same opening (B4 D5 E5 D5 B4 A4 G4), although each piece alone was checked – compare
  the first theme of a new piece with those of all others, not only with the approved ones.
- 2026-12-24 – A level measured in a file says little about how loud a sound is in the game, because sliders, families and distance
  change it – judge and compare levels as heard over the music ([SOUND_DIRECTION.md](SOUND_DIRECTION.md)).
- 2026-12-24 – Findings of the sound effects: a low sound needs overtones above 200 Hz for small speakers, MP3 smears a hard start of
  noise (use WAV), the limiter of pedalboard adds gain, and saturation folds back without four times the sample rate.
- 2026-12-24 – Held synthesizer chords measure as one flat block, so a short piece made of them has no arc – give it a level
  course of its own (`course` in `tools/sounds/effects/signals.py`).
- 2026-12-24 – The maintainer turned down sounds of work that were small scenes, although each was plausible alone: played in a row they
  irritate – one sound is one event, and the listening file repeats it as a player does.
- 2026-12-24 – numpy starts a thread per core in every process, so several agents drove the machine to a load of 40 – set
  `OPENBLAS_NUM_THREADS=1` for scripts that run side by side, and compare the hashes of samples only with the same setting.
- 2026-12-24 – A comparison of two outputs said "the same" because both were empty – check that there is something to compare.
- 2026-12-24 – `gh issue view --comments` prints only the comments – read the body without that option.
- 2026-12-24 – A row wider than its table in `docs/LIBRARIES.md` makes Spotless rewrite every row – keep new cells short.
- 2026-12-25 – A running game breaks when a build replaces its JAR – play-check with a copy of the JAR.
- 2026-12-25 – The scratchpad is shared by all agents of a session – name files with `mktemp`.
- 2026-12-25 – The hook refuses the whole command when a `gradle.sh` call in it is piped, and `rm "$folder/…"` without `${folder:?}`.
- 2026-12-25 – The hook against pushes of merged branches reads `HEAD` in the start folder of the session, not after a `cd` – name the branch in `git push origin <branch>`.
