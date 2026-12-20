# Energy and sustainability

What Micropolis takes from game industry guidance on energy use and environmental design. The binding rules are in
[Rules](#rules). Nothing here claims a measured saving or compliance with a program.

## Rules

The game runs for hours, often paused or in the background, so idle work costs most. AGENTS.md section 6.8 points here.

- No new periodic timer, animation or repaint that runs while nothing changes, the game is paused or the window is
  minimized.
- Saving energy that the player can notice, such as pausing in the background, is a persisted option.
- A change to the game loop or painting reports CPU load running, paused and minimized in the PR.
- New content about ecology, economy or technology is checked against the [pitfalls](#pitfalls-to-check-new-content-against-guide) below, and no
  problem is shown without something the player can do about it, because hopelessness makes players turn away.

## Sources

|                                                                                      Source                                                                                       |                              State                              |                                                                     How we use it                                                                      |
|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------|
| Microsoft, [Energy efficiency essentials](https://learn.microsoft.com/en-us/gaming/sustainability/xbox-game-energy-efficiency-essentials) (Xbox Developer Sustainability Toolkit) | Read; the page is archived, current copies are on docs.xbox.com | Main source of the rules below. GPU advice applies only with a GPU renderer; DirectX and console telemetry advice does not apply                       |
| IGDA Climate SIG, [Environmental Game Design Playbook](https://igda.org/sigs/climate/) (alpha, 2022)                                                                              | Contents, predictors and selected tactics read                  | Design of optional environmental mechanics                                                                                                             |
| IGDA Climate SIG, [The Game Developer's Guide to Sustainable Futures](https://igda.org/sigs/climate/) (version 1, 2026)                                                           | Read                                                            | Pitfalls to avoid when content touches ecology, economy or technology                                                                                  |
| Unity, [Ultimate guide to profiling](https://unity.com/resources/ultimate-guide-to-profiling-unity-games) and similar engine papers                                               | Only summaries seen                                             | Their general advice (set budgets, profile early and often) is already in [docs/PERFORMANCE.md](PERFORMANCE.md); engine-specific advice does not apply |

## Where a desktop city builder spends energy

A city builder runs for hours, often paused or in the background. The work that matters is the work done while nothing
needs to change on screen:

- Do not repaint what did not change, and do not repaint at all while the window is minimized.
- Timers run only while they have something to do.
- A paused game should be close to 0 % CPU.
- Faster simulation speeds are the player's choice; the default stays moderate.

State today: **Paused** stops the simulation timer and the blink timer of the map. A window that is out of sight
(minimized, or the screen locked or off) stops the blink timer, and by default the game halts the simulation while it
is out of sight or another application is in front (`IdlePause`). While the game runs at Normal speed or faster, the
blinking follows the tick of the simulation loop (`MotionTickListener`) and has no timer of its own, so the processor wakes
once per tick; at Slow and Super Slow the loop ticks less often than the bolt blinks (every 500 ms), so the blinker keeps
its own timer there and the blink rate stays the same. The loop can also tick less often with more steps per tick
(`SimulationLoop.minimumTickMillis`, `LoopTick`): the simulation keeps its speed and results, but every view draws
fewer frames, which is the largest saving left at Fast and Super Fast; nothing sets it yet (battery saver, #924).

What the game notices, by system ("focus": another window takes it, so the game counts as in the background):

|              State               |            macOS            |           Windows           |        Linux        |
|----------------------------------|-----------------------------|-----------------------------|---------------------|
| Minimized, another application   | window state, focus         | window state, focus         | window state, focus |
| Locked screen                    | focus (measured)            | session event, not verified | focus, not verified |
| Another user's session           | session event, not verified | session event, not verified | not verified        |
| Display off, not locked          | screen event (measured)     | not reported                | not reported        |
| Screen saver, virtual desktop    | not verified                | not verified                | not verified        |
| Covered without losing the focus | not noticed                 | not noticed                 | not noticed         |

`ScreenPresence` uses the JDK only, which reports no session or screen events on Linux; a lock there counts only if it
takes the focus of the window.

Pausing changes what the player experiences, so it is an option that players can switch off, not a silent change of
behavior. It does not affect determinism: a paused game takes no simulation steps.

## Power state

`PowerSource` (client) tells whether the device drains its battery and whether the power saver of the system is on;
what the game does with it is [#924](https://github.com/dheid/micropolis/issues/924). The desktop asks in the
background (`PolledPowerSource`), at most once a minute and without a timer of its own: the simulation loop looks at
the clock when it starts and on each tick (`PowerTickListener`), so the answer is asked for right away when the game
goes on and the last one is out of date (after a halt in the background, with the first tick). Nothing is asked while
the game is paused, or while nobody watches it (`IdlePause`), even if the player lets it go on simulating then; so the
state may be out of date until the game goes on. A change is logged.
An Android app implements `PowerSource` with `BatteryManager` and `PowerManager`.

| System  |          On battery          |                   Power saver                    |             Checked             |
|---------|------------------------------|--------------------------------------------------|---------------------------------|
| Linux   | `/sys/class/power_supply`    | power profiles daemon or tuned, through `busctl` | with test files only            |
| macOS   | `pmset -g batt`              | `lowpowermode` or `powermode` of `pmset -g`      | unplugging noticed after 55 s   |
| Windows | `GetSystemPowerStatus` (JNA) | its battery saver flag                           | the call in CI; no notebook yet |

Where the system says nothing, the game assumes mains power without saving. In the snap, the confinement lets the game
read the `uevent` files of the batteries, but not ask the power profiles daemon, so the power saver is not seen there
(both read from the rules of snapd, not verified in a snap).

On macOS a question costs about 20 ms of CPU time (two runs of `pmset`, M1, 2026-12-19), against 0.3 s per minute of a
paused game in the [baseline](#baseline).

## GPU

On notebooks with two GPUs the game asks for the integrated one, because waking the discrete GPU for a 2D tile map costs
power. `IntegratedGraphics` sets Skiko's `skiko.gpu.priority` to `integrated` in the launcher, so that `java -jar` and the
packages behave alike; it applies to Metal and Direct3D, not to OpenGL on Linux. A player who wants the other GPU starts
with `-Dskiko.gpu.priority=discrete`. Not yet verified on a machine with two GPUs: which GPU the OS tools show, frame
rate and power. On macOS the system may also need `NSSupportsAutomaticGraphicsSwitching` in the `Info.plist`, which the
jpackage template lacks.

## Measuring

Measure the same way before and after a change and put both tables into the PR. CPU time says what the game costs; the
power tools of the system add what the whole machine draws.

### The script

[`energy.sh`](../.claude/skills/play-check/energy/energy.sh) starts the player JAR once per state with the sample city
`haight.cty`, in the default window at 100 %, English, without sound and autosave, with settings of its own, so that
the player's settings stay untouched. After 15 s to settle it measures 60 s (`SETTLE` and `MEASURE` change that) and
prints one row per state; all states take about 18 minutes, single states can be named. `JAVA_FLAGS` adds options for
the JVM of the game, a Flight Recorder for example ([PERFORMANCE.md](PERFORMANCE.md)).

```bash
./gradlew shadowJar
.claude/skills/play-check/energy/energy.sh build/libs/micropolis-<version>.jar
```

The states are the six speeds in front (`SUPER_SLOW` to `SUPER_FAST`, `PAUSED`), `MINIMIZED`, `BACKGROUND` (another
window has the focus), `COVERED` (another window lies over the game), each of the last three also with "Pause in the
Background and When Minimized" switched off (`_NO_PAUSE`), and `DIALOG` (the yearly budget dialog stays open). The
column "In state" says how much of the time the game really was in the state; repeat a row below 100 %. Do not use the
machine during a run, keep it on battery and close other programs. Numbers of different machines cannot be compared,
and two runs on one machine differ by some percent, more while the just-in-time compiler still works.

### Linux

Needs a JDK and, without a display, `xvfb-run`. A virtual display has no window manager, so `MINIMIZED` needs a real
desktop session. The column "Package W" is filled where `/sys/class/powercap/intel-rapl:0/energy_uj` is readable;
otherwise measure the whole machine next to a run with `sudo powerstat -R 1 60`, or one state with
`sudo perf stat -a -e power/energy-pkg/ -- sleep 60`. The CPU time of a game started by hand is in the fields 14 and 15
of `/proc/<pid>/stat`.

### macOS

The script keeps the display awake and reads context switches and "Energy Impact" from `top`, as Activity Monitor
shows them. Package and GPU power need root; run this next to a state:

```bash
sudo powermetrics --samplers tasks,cpu_power,gpu_power -i 60000 -n 1
```

### Windows

Run the script in Git Bash with the classpath separator `;` in its two `-cp` arguments, or compile
`.claude/skills/play-check/energy/*.java` against the JAR and run `EnergyProbe <state> 15 60` with the properties the
script sets. For the energy of the process use `powercfg /srumutil /output srum.csv /csv` (as administrator), or record
a trace with Windows Performance Recorder (profile "Power usage").

## Baseline

2026-12-19, commit `855daeff`, MacBook Pro (M1, 8 GB, built-in 2880 × 1800 display), macOS 27.3, on battery without
low power mode, JDK 25.0.5.1, `energy.sh` with 15 s settling and 60 s measuring. Package power was not measured,
because it needs root.

|        State        | CPU s per minute | % of one core | Context switches/s | Energy impact |
|---------------------|-----------------:|--------------:|-------------------:|--------------:|
| SUPER_SLOW          |              1.4 |           2.3 |                179 |           2.3 |
| SLOW                |              2.8 |           4.6 |                183 |           4.6 |
| NORMAL              |             10.4 |          17.4 |                384 |          17.3 |
| FAST                |             23.9 |          39.8 |               1200 |          39.7 |
| SUPER_FAST          |             37.3 |          62.2 |                856 |          61.8 |
| PAUSED              |              0.3 |           0.4 |                 88 |           0.4 |
| MINIMIZED           |              0.3 |           0.4 |                 87 |           0.4 |
| MINIMIZED_NO_PAUSE  |              7.8 |          12.9 |                260 |          12.9 |
| BACKGROUND          |              0.3 |           0.6 |                108 |           0.6 |
| BACKGROUND_NO_PAUSE |             12.3 |          20.5 |                334 |          20.5 |
| COVERED             |              0.3 |           0.5 |                 86 |           0.5 |
| COVERED_NO_PAUSE    |              9.8 |          16.4 |                351 |          16.4 |
| DIALOG              |              0.4 |           0.7 |                174 |           0.6 |

Idle states cost almost nothing; a running city is what drains the battery. With the pause in the background switched off,
a minimized game still costs most of what a visible one does.

### Largest consumers

From two JDK Flight Recorder profiles of 30 s on the same machine and day (`NORMAL` and `SUPER_FAST`, only some
hundred samples at most, GPU work not included):

1. **Redrawing the mini map** (`MiniMapBitmap.makeImage`, `MiniMapScene.cellAt`): the most frequent methods in both
   profiles – [#920](https://github.com/dheid/micropolis/issues/920).
2. **The work of each simulation step on the event thread**, which grows with the speed. It was not the simulation: the
   large map drew every looping tile of the whole map for each step, five times a frame at `SUPER_FAST`. Since
   [#928](https://github.com/dheid/micropolis/issues/928) it draws the loops of the chunks in view once a frame, and a
   step fell from 7.2 ms to 0.2 ms on the event thread (Linux desktop, virtual display, `haight.cty`); the engine
   itself takes 20 µs of that ([PERFORMANCE.md](PERFORMANCE.md)). The listeners of both maps now only note a changed
   tile and the next images of the loops, and the frame draws them once, the large map only in the chunks in view: a
   step takes 0.05 ms instead of 0.19 ms. Most of that work moved into the frame, which does it once: the event thread
   needs 3.8 ms instead of 4.1 ms for a tick with its frame, and the whole game 43.5 instead of 44.8 CPU seconds per
   minute, little more than the runs differ. Drawing the frame, 3 ms without a GPU, is what a running city costs. The
   table above is older than these changes.
3. **The just-in-time compiler** (C1 and C2 threads), at `NORMAL` more than the event thread in the first minute –
   [#927](https://github.com/dheid/micropolis/issues/927): fewer threads or other collectors saved nothing, and what
   saves is the start from a class archive ([JVM options](#jvm-options)).

## JVM options

Every launcher starts the game with the options of [`packaging/jvm-options.sh`](../packaging/jvm-options.sh), which
`package.sh` (installers, portable archive, AppImage, snap) and the wrapper of the AUR package source, so that all
packages start alike ([#927](https://github.com/dheid/micropolis/issues/927)). Besides the heap
(`-Xmx1g`) and `--enable-native-access=ALL-UNNAMED` it holds `-XX:+AutoCreateSharedArchive` with
`-XX:SharedArchiveFile=~/.micropolis/micropolis.jsa` (in the snap `${SNAP_USER_DATA}/.micropolis/`): the first run
writes the classes it loaded to that file when it ends, and later runs map them instead of loading, linking and
verifying them again. A new JAR or JVM makes the JVM write the archive again by itself. The game creates the folder
(`PlayerFolder.ensureExists`), because the JVM does not. The runtime that jpackage bundles also gets the CDS archive
of the JDK classes (`--generate-cds-archive`), which a runtime made by jlink lacks and the archive of the game builds on.

Measured on 2026-12-20: AMD Ryzen 7 5800X, Linux, JDK 25.0.5.1, a virtual display with software rendering, game 3.1.0,
CPU time of the JVM (user + system). Runs of different options alternate, because the same configuration read between 2.1
and 4.3 s in a few runs for a reason that was not found (other builds on the machine).

| Option (start with the sample city paused, first 25 s) | CPU s of the start | Idle CPU s/min | Idle wake-ups/s | RSS MB | Kept |
|--------------------------------------------------------|-------------------:|---------------:|----------------:|-------:|------|
| none (before)                                          |          3.9 – 4.3 |           0.01 |               9 |    320 | –    |
| `-XX:-UsePerfData`                                     |          4.0 – 4.1 |           0.01 |               9 |    325 | no   |
| `-XX:+UseSerialGC`                                     |          3.9 – 4.6 |           0.01 |               8 |    395 | no   |
| `-XX:+UseParallelGC`                                   |          3.9 – 4.8 |      0.01–0.03 |               8 |    396 | no   |
| `-XX:G1PeriodicGCInterval=60000`                       |          3.9 – 4.0 |           0.03 |               8 |    322 | no   |
| `-XX:CICompilerCount=2`                                |                3.2 |           0.01 |               9 |    285 | no   |
| `-XX:TieredStopAtLevel=1` (C1 only)                    |          2.0 – 2.1 |           0.01 |               9 |    258 | no   |

A paused game is already at its floor: 0.01 CPU s/min and 8 to 9 wake-ups per second (the GC threads, the monitor
deflation and the event thread), which no collector or periodic setting lowered, so none is kept. Fewer compiler threads
cost nothing but gain nothing over a minute at `NORMAL` either (7.8 CPU s/min with and without
`-XX:CICompilerCount=2`). C1 alone halves the start, but it leaves out the optimizing compiler that the fast speeds
need; the one run at `NORMAL` and `SUPER_FAST` that should have shown that was not in its state (40 % and 0 %), so it is
not kept without that evidence.

A static AOT cache (JEP 483, `-XX:AOTCacheOutput`) made by a training run of the release workflow saved about the same
as the archive of the first run (4.0 → 2.3 s of the paused start), but it checks the modification time of the JAR, and
jpackage resets that time on every copy, also from a finished app image into a deb, so the cache would never match the
installed JAR (`This file is not the one used while building the AOT cache … timestamp has changed`). The archive that
the first run writes has no such problem.

The packaged game (`package.sh deb`, portable archive, 12 s from the start with fresh settings, three alternating runs):

|            Runtime and options             | CPU s of the start |
|--------------------------------------------|-------------------:|
| before: jlink runtime without CDS archive  |          4.1 – 4.2 |
| with the CDS archive of the JDK            |                4.0 |
| plus the archive of the game, later starts |          2.5 – 2.6 |
| the first start, which writes the archive  |                5.1 |

The archive of the game is 47 MB in the folder of the player; the CDS archives of the JDK add 28 MB to the runtime (about
7 MB compressed). macOS and Windows were not measured: the launcher has to expand `${USERPROFILE}` there, which only
Linux (`${HOME}`, `${SNAP_USER_DATA}`) has been checked for; where it does not, the archive is not written and the
start stays as before.

## Project footprint

Short CI pipelines, cached dependencies, cancelled superseded runs ([SUPPLY_CHAIN.md](SUPPLY_CHAIN.md)) save
energy as well as time. The size of the JAR is not a concern in general, so it
is no reason against a library or an asset.

## Environmental themes in the game

The classic simulation already models pollution, power plants and taxes. Its behavior stays as it is (AGENTS.md
section 6.1). New environmental content is a gameplay change: optional, documented and agreed in an issue first.
Neither IGDA document asks every game to take up these themes. The points below are our own summary of them.

### Design (Playbook)

The Playbook names four predictors of pro-environmental behavior: knowledge, attitude, perceived self-efficacy and
hope. What that means for a city builder:

- Show causes: a player should be able to see why a place is polluted and what follows from it (the query card names the
  causes of a place and what to do about them; advisors are planned, [ROADMAP.md](ROADMAP.md)).
- Never present a problem without something the player can do about it ([Rules](#rules)).
- Let trade-offs come from the rules and conflicting goals rather than from lecturing text.
- Important information belongs in the game itself, not in a text overlay that is easy to skip.
- Rewards must not be exploitative. Deliberate discomfort and scenarios that cannot be won need special care; we use
  neither to push a message.

### Pitfalls to check new content against (Guide)

- Nature or resources shown as endless, or nature only as an enemy.
- Power or technology that solves a problem at no cost.
- Replacing whole districts with new "green" buildings at no material cost.
- Sustainability shown as individual duty, as a step back into the past, or as a problem-free utopia.
- Sustainable futures that only work under a strong leader or after a collapse has removed most people and rules.

### Reuse

The Playbook may be reproduced for non-profit purposes with acknowledgement of the source, but not sold: Whittle et
al., *The Environmental Game Design Playbook*, IGDA Climate SIG, 2022. We found no license statement in the Guide.
Do not copy text or artwork of either into the game.
