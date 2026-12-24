# Product roadmap toward an excellent Micropolis

Agents may pick items from this list when asked for improvements. Each item must follow every rule of
[AGENTS.md](../AGENTS.md) (tests, determinism, save compatibility, localization). Mark items as done here when they
land, and add new ideas with a short rationale. Planned work is tracked in the GitHub milestones.

**Reliability and comfort**

- [x] Atomic saving (`AtomicFile`) and periodic autosave with rotation (`Autosave`, last 3 autosaves).
- [x] Validated loader: out-of-range values are clamped, any byte sequence loads or is rejected
  (`LoadSanitizingTest`, `LoadFuzzTest`).
- [x] Undo/redo for building and bulldozing (`ToolHistory`).
- [x] "Unsaved changes" detection on every exit path (`UnsavedChanges`, `CityFiles.mayDiscard`).
- [x] Persisted preferences: sound, difficulty, zoom, smooth scaling, reduced motion, interface size, autosave,
  time travel, language, window bounds and recent cities (`UserSettings`).
- [ ] Persist the simulation speed.
- [x] Own light, dark and high-contrast theme with all interface colors in one place, checked for contrast, and
  larger text ([#291](https://github.com/dheid/micropolis/issues/291)).
- [x] Localized, actionable message for unexpected errors and failed loading or saving; the exception goes to the
  log and the details (AGENTS.md 6.6, [#164](https://github.com/dheid/micropolis/issues/164)).
- [x] Report a problem from within the game, with a picture of the window
  ([#176](https://github.com/dheid/micropolis/issues/176)).
- [x] Option to pause while the window is minimized or in the background, and no blinking while paused or minimized
  (AGENTS.md 6.8, [#165](https://github.com/dheid/micropolis/issues/165)).

**Gameplay depth (classic-compatible, switchable)**

- [x] The seven scenarios of the original, with their events, deadlines and win conditions as data
  ([#278](https://github.com/dheid/micropolis/issues/278)); own scenarios in data files come with the mods
  ([#183](https://github.com/dheid/micropolis/issues/183)).
- [ ] Berlin as scenario and sample city ([milestone](https://github.com/dheid/micropolis/milestone/28), design in
  [BERLIN.md](BERLIN.md)).
- [ ] Advisors that explain the top city problems with concrete, clickable suggestions
  (based on `CityEval`/`CityProblem`).
- [x] Query card explaining why a zone does not grow or a place is polluted (power, demand, traffic,
  pollution, crime, land value), each cause with what to do about it.
- [ ] Additional overlays and graph ranges; exportable statistics (CSV).
- [ ] Mods: pictures, sounds, texts, balancing values, scenarios, buildings and Lua scripts from a folder or a file,
  offline and without a restart ([milestone](https://github.com/dheid/micropolis/milestone/18), design in
  [MODS.md](MODS.md)), because players then extend the game themselves.
- [ ] Optional larger map sizes (without breaking the classic 120 × 100 save format).

**Technical foundations**

- [x] Headless tests for as much behavior as possible: injectable environment, thin windows (#159).
- [x] Layered Gradle modules, JPMS where the libraries allow it: foundation, gameplay, a toolkit-free client, the
  playtest with its painter, the window module, the compose module and distribution above all
  ([ARCHITECTURE.md](ARCHITECTURE.md#modules)); the engine is the composition root `gameplay.City` with its parts
  instead of one facade (#496).
- [x] Golden-master simulation tests (`EngineGoldenMasterTest`, `DeterministicSimulationTest`).
- [x] Headless simulation runner for playtesting and balancing analysis (`micropolisj.presentation.playtest`, #170; compact
  versioned protocol, #171).
- [x] The playtest reports crashes, broken invariants and anomalies as findings with stable fingerprints (#172).
- [x] The playtest takes pictures of the map and the panels without a display, and of every finding (#173).
- [x] Deterministic replays (seed + recorded player actions) for bug reports and tests (#174); so far for playtest
  sessions, not for games played in the window.
- [ ] AI playtesting as its own scheduled CI workflow that reports only replay-confirmed findings
  ([#293](https://github.com/dheid/micropolis/issues/293)), because nobody plays every build by hand.
- [ ] JMH benchmarks for simulation step and rendering.
- [x] Remove the shared static `DEFAULT_PRNG`; inject a seeded `Random` per engine instance.

**Accessibility, i18n and presentation**

- [ ] Desktop conventions (AGENTS.md 6.7): shortcuts for Save As, Settings and Quit.
- [ ] Bring the existing dialogs in line with the dialog layout rules (AGENTS.md 6.7, [UI_GUIDELINES.md](UI_GUIDELINES.md)), starting with
  the start dialog (worked example there).
- [x] Full keyboard play: a map cursor on the arrow keys that builds and queries ([#144](https://github.com/dheid/micropolis/issues/144)).
- [ ] Screen-reader friendly labels for dialogs.
- [x] Overlay colors that differ in lightness too, and the demand levels as text in the tooltip (#147).
- [x] UI scaling setting and automatic scale on Linux (`DisplayScaling`, #102).
- [ ] HiDPI-crisp rendering ([#57](https://github.com/dheid/micropolis/issues/57)).
- [ ] Modern rendering for the modern mode: lighting, weather and other effects drawn by the GPU, each a switch
  (milestone [Modern rendering](https://github.com/dheid/micropolis/milestone/30)), because a city that looks alive
  is more fun to watch.
- [x] Overlay legends drawn as localized text instead of images (`legendmm.png`, `legendpm.png`).
- [x] Option to switch off the earthquake shake and the blinking unpowered-zone bolt.
- [ ] Rebindable keys.
- [ ] Message history, so that news ticker messages can be read again.
- [x] A test that verifies every locale translates every text (`BundleCompletenessTest`; keys that need no translation
  are listed there).
- [ ] Own tile sets for the modern mode or as mods
  ([#181](https://github.com/dheid/micropolis/issues/181), [MODS.md](MODS.md)) with the themes
  ancient Asia, medieval, wild west, future and moon colony, because a new setting keeps the same simulation fresh.
  Draw them from scratch; the sets of MicropolisCore are not free ([LIBRARIES.md](LIBRARIES.md#assets-of-other-projects)).
- [ ] More translations.

**Website**

- [x] Homepage with the downloads of the latest release, information pages and the code signing policy, built from `website/`
  and published with GitHub Pages ([#4](https://github.com/dheid/micropolis/issues/4)).
- [x] English player manual on the website: getting started, controls and interface, goal and core mechanics, the world and its
  dangers, tips, FAQ and credits, written from the engine code ([#126](https://github.com/dheid/micropolis/issues/126),
  [#127](https://github.com/dheid/micropolis/issues/127)).
- [x] The manual in every language of the game, chosen by the language of the game
  ([#129](https://github.com/dheid/micropolis/issues/129)).

**Platforms**

- [x] Gradle build and Compose Multiplatform front end on the desktop, Kotlin only where Compose requires it; iOS
  deferred ([MIGRATION.md](MIGRATION.md)).
- [ ] Android app (`targetSdk` 37, Android 17; `minSdk` 35), the next platform. The
  [Android preparation](https://github.com/dheid/micropolis/milestone/8) is done: foundation, gameplay and client
  compile and are linted for Android in CI, and shared logic lives in `micropolis-presentation-client`, which stays
  free of any UI toolkit ([ARCHITECTURE.md](ARCHITECTURE.md#modules)). What the app still needs is in
  [MIGRATION.md](MIGRATION.md#milestone-4-android-app); its distribution (APK in GitHub releases, F-Droid or other) is
  the maintainer's decision, still open ([#586](https://github.com/dheid/micropolis/issues/586)).

