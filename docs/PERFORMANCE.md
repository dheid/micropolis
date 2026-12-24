# Performance

Budgets and rules for the simulation and the drawing. [AGENTS.md section 7](../AGENTS.md#7-performance) says when to read
this page.

The default map is 120 × 100 tiles; the simulation must stay smooth at the fastest speed on a
low-end laptop. Targets:

|                     Budget                     |                 Target                  |
|------------------------------------------------|-----------------------------------------|
| One simulation step (full city, fastest speed) | ≤ 2 ms average on a mid-range CPU       |
| Frame time while scrolling / animating         | ≤ 16 ms (60 fps)                        |
| Startup to playable window                     | ≤ 2 s                                   |
| Steady-state allocation in the simulation loop | ~0 bytes per step (no garbage per tile) |

**Measuring the startup:** `tools/GameProbe.java` starts the packaged game and prints the milliseconds from its `main`
method to the New City dialog, without the start of the JVM. Given a file prefix, it also prints the window sizes and
saves pictures of the dialog and the main window, for before and after comparisons of UI changes:

```bash
./gradlew shadowJar
java -cp build/libs/micropolis-*.jar tools/GameProbe.java build/probe             # needs a display
xvfb-run -a java -cp build/libs/micropolis-*.jar tools/GameProbe.java build/probe # Linux without one
```

Compare several runs of both versions on the same machine. `-Dsun.java2d.uiScale=2` shows 200 %. The settings of the
player stay untouched on Linux only, because Java stores preferences elsewhere on Windows and macOS.

**Measuring a simulation step:** `tools/StepProbe.java` plays the sample city `haight.cty` without a window and prints
the CPU time of one step of the engine, twice: first with the classic rules, then with all modern rules, because a
sample city stores no mode and so otherwise plays with every rule off. The classic rules cost about 14 µs a step; all
modern rules cost up to about 140 µs a step in a dense city such as `kobe`, most of it the search of the routes of
trips. The two runs start from the same seed, but after a while they are not the same city, because the rules let it
grow differently:

```bash
./gradlew shadowJar
java -cp build/libs/micropolis-*.jar tools/StepProbe.java
```

In the running game a step also costs what the listeners of the city do with it on the event thread, which was 200 times
the engine before [#928](https://github.com/dheid/micropolis/issues/928). JDK Flight Recorder times the methods that
`JAVA_FLAGS` names, in the game as [`energy.sh`](SUSTAINABILITY.md#the-script) starts it; `jfr view method-timing` then
prints how often each was called and how long a call took:

```bash
JAVA_FLAGS='-XX:StartFlightRecording=filename=build/step.jfr,method-timing=micropolisj.gameplay.SimulationSchedule::animate;micropolisj.presentation.client.loop.SimulationLoop::tick' \
  .claude/skills/play-check/energy/energy.sh build/libs/micropolis-<version>.jar SUPER_FAST
jfr view method-timing build/step.jfr
```

For the methods that take the time, record `settings=profile,jdk.ExecutionSample#period=1ms` with
`-XX:+UnlockDiagnosticVMOptions -XX:+DebugNonSafepoints`. The samples of `jdk.CPUTimeSample` (JDK 25) are taken at the
next safepoint, so they blame loops and allocations for the code before them: use them for the share of a phase, not of
a method.

A step that got cheaper may only have moved its work into the frame, or made the game draw more frames. So also compare
the CPU seconds per minute that `energy.sh` prints, and time the frames with
`org.jetbrains.skiko.SkiaLayer::update$org_jetbrains_skiko_skiko`, which runs once for each frame of the window: their
number should stay that of `SimulationLoop::tick`.

**Skiko settings for measuring** (Skiko 0.156.1; a system property is passed as `-D<name>=<value>`):

|                        Setting                        |                                                    What it does                                                     |
|-------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------|
| `SKIKO_RENDER_API` (environment) or `skiko.renderApi` | Forces the API: `SOFTWARE`, `OPENGL`, `METAL`, `DIRECT3D`                                                           |
| `skiko.fps.enabled=true`                              | Logs the frames per second (`skiko.fps.periodSeconds` sets how often)                                               |
| `skiko.vsync.enabled=false`                           | Draws without waiting for the display; only to find the cost of a frame, never as a default                         |
| `skiko.gpu.priority`                                  | `integrated` or `discrete` on Metal and Direct3D (`IntegratedGraphics`, [SUSTAINABILITY.md](SUSTAINABILITY.md#gpu)) |
| `skiko.gpu.resourceCacheLimit`                        | The bytes of textures Skia keeps on the GPU                                                                         |

Rules:

- **Measure first.** Optimize only with evidence: JDK Flight Recorder (`-XX:StartFlightRecording`),
  `jcmd`, or a JMH benchmark in a dedicated source set. Put numbers before/after into the PR.
- **A listener of the city pays for every step.** The fastest speed takes five steps for one frame, so a `MapListener`
  only notes what changed (`tilesAnimated`, `tileChanged`) and leaves the drawing to the frame, and to the part in view
  (`MapLayer` draws a changed tile and the next image of the loops when the map draws their chunk; `MiniMapPicture`
  draws the loops of the small map in the frame after the report, with `withFrameNanos`, and only counts a change
  when a pixel differs).
- What the engine asks for every tile (the successor of a tile, whether it loops, its behavior, its pollution) comes
  from a table by tile number that is filled once (`TileLoops`, `MapScan`, `TileSpec`), never from the attributes of
  `tiles.rc`, which are texts.
- Hot paths (map scan, `TileBehavior` and its subclasses, power scan, traffic generation, `animate()`, tile
  painting): primitive arrays, no boxing, no streams/lambdas/iterators allocating per call, no
  string concatenation, no logging, no exceptions for control flow.
- The trips of the simulation share a distance field for each grid of roads (`GuidedGrid`): the cost from every cell
  to the nearest destination, which guides the search without changing its route. A relief (traffic or visits decay or
  are restored, a new road, rail, station or destination, a station that gets power, a new map, the capacity of rails or
  a rule of the stations switched) throws it away. It is built
  only after the plain searches have expanded an eighth of the cells of the map since the last relief, because a field
  in every scan made `freds` twice as slow (19 → 45 µs a step).
- With the rule `ROAD_BOUND_COVERAGE` the roads around the fire and police stations are searched again only when the
  stations or their strengths differ from those of the last search, or `CityMap.getRoadChanges` grew (a road built or
  removed, a new map), because the search every week took about 13 % of the engine time of `haight`, which
  has many stations (`StationCoverage`). Whatever else the search comes to depend on must be compared too.
- The power grid is walked again only when its capacity, the plants or their order, the rules of the walk or
  `CityMap.getPowerChanges` (a conductor or plant built, removed or replaced, a new map) differ from the last walk, or
  that walk ran out of power, because walking it every week took 20 to 29 % of the engine
  time with the classic rules (`PowerWalkMemory`). Whatever else the walk comes to depend on must be compared too, and whoever else writes its result forgets the walk.
- Prefer flat or row-major arrays and cache-friendly iteration order; avoid recomputation by
  maintaining incremental state (dirty flags, counters) – but keep it testable. `CityMap.animate` reads only the rows
  that changed since the last frame: reading all of them took 48 % of the CPU time of the gameplay tests and 30 % of the
  playtest ones (JFR, 2026-12-22). So code that writes `CityMap.getTiles()` directly must call
  `MapEvents.wholeMapChanged()` afterwards.
- Rendering: draw only what changed, cache tile images, never decode or scale images while drawing a frame and never
  allocate large objects per frame (pictures, arrays, lists), and nothing per tile. A few small short-lived objects per
  frame (the key of a lookup, a shader for a sprite) cost next to nothing on a desktop JVM, and Compose allocates more
  for every frame itself: remove them only when a measurement shows them (Android, where collecting garbage costs
  more, is where to look first). How the large map does it:
  - The tiles come from the tile atlas, one unchangeable picture of all tiles (`TileAtlas`), which a `TileTint`
    recolors once when it is built.
  - The map is kept as chunks of 16 × 16 tiles (`MapChunk`). Only the chunks in view are drawn, and a chunk is made
    anew only after one of its tiles changed, so that the GPU keeps the textures of the others. Changed tiles and the
    tiles that loop are drawn once a frame; scrolling and zooming only place the pictures elsewhere.
  - With a GPU the map draws its tiles with one shader from the tile numbers and the atlas (`TileNumbers`,
    `drawTilesByShader` in `MapScaling.kt`), which `LocalGpuRendering` switches on. With a software renderer, during
    a shake and in the playtest pictures it draws the chunks. A changed tile writes only its own pixel of the numbers,
    the next picture reads only the places that hold a zone center again, and it is uploaded only when a pixel
    differs. A loop is computed in the shader from its tile, its phase and the frame (the table of the loops), so the next
    images upload nothing; a looping tile costs one more read per tap than a still one.
  - The large map is drawn in one canvas per group of passes (`MapGroup` in `compose.map.layers`: tiles, ground
    shadows, drifting shade, moving lights, planned tiles, cars and sprites, high clouds, marks), each with a graphics layer of its own,
    so that a tick of a clock runs the draw code of its group only; without a layer of its own, invalidating one draw
    node reruns every one that shares the layer. The layers keep the recorded drawing and are no offscreen pictures, so
    the blend modes still work across groups. A scroll, a zoom, the light of the day and an earthquake redraw all
    groups. The GPU replays the recorded passes of every layer in every frame, except those kept as textures (next point).
  - With a GPU a group that rests (`MapGroup.isKeepable`: the tiles and the shadows of the ground) is kept as textures
    (`KeptPicture`), so that a frame that moves only cars, sprites or particles runs neither the tile shader nor the
    contact shadows again. `LayerRest` keeps a group only if its last drawing is at least 100 ms old, because a texture
    that changes in every frame costs more than none: at normal speed the loops step every 125 ms and are kept in
    between, at fast speed, while a loop blends (tiles) or the water glitters (ground) and during a scroll the group is
    drawn directly. After a scroll in a paused game it stays so until its next change. A keepable group may only draw
    with source-over or blend with what it drew itself, so the ground variation (soft light) belongs to the tiles. The
    textures are at most 1024 pixels wide and high, because Skia shrinks, and so blurs, a picture shader of more than
    about 2048 × 2048 pixels in area. Measured with a test program and a heavy shader on Skia's OpenGL backend (llvmpipe,
    1000 × 700, 2026-12-22): 38 ms for a frame that replays the shader, 0.6 ms from the texture, 40 ms if the picture
    changes in every frame. The saving in the game on a real GPU has not been measured.
  - The lights that are added to the map (fire, radiation, lamps, their reflection) are summed in one shader and blended
    in one pass (`drawAddedLights`), so a new additive light joins that sum instead of drawing a pass of its own.
  - The atlases of the four phases of the day are built in the background once the map shows the light of the day
    (`LightAtlases`), so that no frame waits for the atlas of a new phase; `TileSheets` may be used from any thread.
  - A scroll composes nothing of the large map: the view is read while drawing, in `derivedStateOf`, or in a small
    composable that alone depends on it (the particles, the card of a queried zone).
  - The calm zoom-out averages the pixels of the tile pictures under one screen pixel (`ZoomOutSampling`), so the tile
    shader costs more only when zoomed out: 1 tap per screen pixel from a tile size of 16 pixels (the shader takes the
    old path), 4 taps (2 × 2) from 8 to just under 16 and at most 16 taps (4 × 4) below 8; each tap reads `numbers` and
    the atlas (twice by day light), and the soft borders and the surf multiply their own reads per tap.
  - A graphics set of 32 pixels (`GraphicsSet.tileSize`) is averaged whether the calm zoom-out is on or not, so its taps
    start one zoom step earlier: 1 from a tile size of 32 pixels, 4 from 16 to just under 32 and up to 16 below 16. Its
    atlas has four times the pixels, once for each light of the day. Without the tile shader the map draws from an
    averaged copy of the atlas and of each sprite with as many pixels as the screen shows (`GamePicture.shownAt`), made
    when a zoom level first needs it; the last four copies are kept. The picture of the map that the chunks copy
    (`MapPicture`) has the size of that copy and takes memory only once a chunk is drawn, never for the shader.
  - The zoom levels above 32 pixels per tile (48, 64, 96) need no memory of their own: no picture is enlarged for a
    level, the shaders scale the atlas, the chunks and the sprites while they draw. So a chunk stays at most 512 × 512
    pixels (1 MiB) and the picture of the map of the software renderer (`MapPicture`) at most 3840 × 3200 (47 MiB). Never
    keep a picture of the map in the pixels of the zoom level: at 96 it would have 11,520 × 9,600 pixels (422 MiB), and
    some GPUs take no texture that wide.
  - The smooth pixel art redraws tiles of 24 screen pixels and more with the xBR upscaler (`XBR_LV2`,
    `UpscaleChoice`): 21 taps per screen pixel instead of the 4 of sharp bilinear, each tap as above, so a shore with
    surf or soft borders costs the most. Below 24 pixels and on the woods the shader keeps sharp bilinear, and so it does
    up to 32 pixels for a set of 32, which is upscaled only at 48, 64 and 96 (or on a scaled display); sprites get
    the same upscaler, one shader per sprite picture.
  - Every shader text of the map lies in `TileShader.kt` of `commonMain`, is listed in `MAP_SHADERS` and must compile
    with `RuntimeEffect.makeForShader`, which uses the language of Android's `RuntimeShader` (AGSL) too, so that the
    Android app can use the same shaders.
  - The overlay of the small map is one picture made when the overlay changes.
  - Post effects over the map (`MapPostEffect`, GPU only) are chained in the fixed order of
    `CityMapState.arrangeEffects` and run in one pass over the layer of tiles and sprites. The shock wave of an
    explosion is in the chain only while it runs (`ShockWaveLoop`), so that it asks for no frames otherwise.
  - The fireworks of a population milestone (`FireworksLayer`, GPU only) are a layer of their own above the map: each
    burst is a shader on the square around it, added with `BlendMode.Plus`, and frames are asked for only while the
    show runs.
  - Gliding sprites of the modern mode (`SpriteGlideLoop.kt`, timed by `GlideClock`) ask for frames only while a
    sprite is on its way. Their curves (`SpriteMotion`) are the mean of the last steps, so they need no frames of
    their own and the picture follows a few steps behind the simulation.
  - The smog on the large map (`SmogPicture.kt`, `SmogDrawing.kt`) is one picture with a pixel per pollution cell, made
    when the overlays change and not animated; with a GPU a shader thins it into clouds, otherwise it is stretched over
    the map.
- Every effect of the modern mode is a switch (`MapEffect`, **Settings → Modern Mode Effects**) and `EffectGate` shows it
  only in the modern mode. Needs a GPU (`GpuUse.REQUIRED`): water shimmer, tilt shift, glow, shock waves, fireworks, flood
  animation, driving cars, ground variation, soft borders, aircraft height, chimney smoke, swaying trees, light of fires,
  light of the time of day, wakes and trails, street lamps, dark windows without power, water mirror, wildlife, surf, building shadows, the light and shadows of the shapes (up to `ShapedLight.STEPS` steps a pixel, each a read of the tile height first, so that open land is cheap), dust when building and disaster effects, the calm zoomed-out map, the blend of the animations, heat haze, haze and clouds high up, the smooth pixel art, the flow lines along busy roads while the small map shows the traffic map (20 frames a second, only while the game runs; they stand still when paused or with reduced motion, so `animates` is false), the mood colors (one cheap pass; the mood eases at 0.02 saturation a second and asks for frames only on the way, never while paused or hidden). A GPU only improves (`IMPROVES`):
  night look, sprite shadows and smog. Draws extra frames (`animates`, turned off by reduced motion, a paused game, a
  hidden window and battery saving, which also set `CityMapState.particlesRunning`): smooth sprites, water shimmer, shock
  waves, fireworks, flood animation, driving cars, chimney smoke, swaying trees, light of fires, wakes and trails,
  wildlife, dust when building and disaster effects (debris of the tornado, steps of the monster, the pulse of the radiation glow), heat haze; the ripple of the water mirror asks `particlesRunning` too.
  The quality presets (**Low** leaves out what `animates`) and the step down for slow frames (`EffectBudget`, 120 frames
  averaging more than 25 ms; `ParticleLayer` times them, see below) keep a weak computer
  from drawing what it cannot afford; the timing adds no loop, no timer and no frame while nothing draws. Only the time
  between two directly consecutive display frames counts, never a sleep: `FrameProbe` asks for a burst of them when the
  particles start, then for a pair about once a second, and after a slow pair for another burst.
- The ambient effects (loops, particles, driving cars, blinking windows) share one time grid of 20 Hz (`EffectBeat`), so
  that their ticks fall into the same frame and the map is drawn once for all of them; every rate divides 20. A clock
  sleeps up to its next point on the grid and advances its effect by the time that really passed. What follows the player
  or a moving sprite (glides, shock wave, fireworks, mood colors) keeps the full frame rate.
- New effects (lighting, weather, particles; milestone
  [Modern rendering](https://github.com/dheid/micropolis/milestone/30)) run on the GPU as shaders or layers and stay
  inside the frame budget; each has a fallback or is switched off with a software renderer, so that the game stays
  playable without a GPU.
- The ambience of the modern mode counts the tiles in view twice a second, never per frame, without allocating anything
  per tile (`ViewSurvey`): about 0.03 ms for the whole map of 120 x 100 tiles, 0.04 ms with everything it decides from
  them, on a Ryzen 7 5800X. The traffic (roads beyond the view, crossings for the horn, cars close up) reads some more
  tiles; a search that finds no place waits 5 seconds, because it reads the whole view.
- Load resources once (tiles, sounds, bundles) and reuse them; release audio resources after
  playback.
- Big-O matters: no O(n²) scans over the whole map inside per-tile processing.
- Do not trade readability for micro-optimizations that were not measured to matter.
- Whole copies of a city may run in parallel (`ToolForecast`), one city never does, because of determinism (AGENTS.md 6.1).

