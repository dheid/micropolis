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

Rules:

- **Measure first.** Optimize only with evidence: JDK Flight Recorder (`-XX:StartFlightRecording`),
  `jcmd`, or a JMH benchmark in a dedicated source set. Put numbers before/after into the PR.
- Hot paths (map scan, `TileBehavior` and its subclasses, power scan, traffic generation, `animate()`, tile
  painting): primitive arrays, no boxing, no streams/lambdas/iterators allocating per call, no
  string concatenation, no logging, no exceptions for control flow.
- Prefer flat or row-major arrays and cache-friendly iteration order; avoid recomputation by
  maintaining incremental state (dirty flags, counters) – but keep it testable.
- Rendering: repaint only dirty regions (`repaint(Rectangle)`), cache tile images as
  compatible/accelerated images, never decode or scale images inside `paintComponent`, never
  allocate large objects per frame.
- Load resources once (tiles, sounds, bundles) and reuse them; release audio resources after
  playback.
- Big-O matters: no O(n²) scans over the whole map inside per-tile processing.
- Do not trade readability for micro-optimizations that were not measured to matter.

