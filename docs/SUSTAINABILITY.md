# Energy and sustainability

What Micropolis takes from game industry guidance on energy use and environmental design. The binding rules are in
[Rules](#rules). Nothing here claims a measured saving or compliance with a program.

## Rules

The game runs for hours, often paused or in the background, so idle work costs most. AGENTS.md section 6.8 points here.

- No new periodic timer, animation or repaint that runs while nothing changes, the game is paused or the window is
  minimized.
- A loop never waits for a frame it does not use: it sleeps with `delay` up to its next step and only then asks with
  `withFrameNanos`, because in Compose Multiplatform a coroutine that waits for the frame clock alone already makes the
  window render. Ambient effects tick on the shared beat ([performance](PERFORMANCE.md)), and one with nothing to move
  rests until something changes.
- Saving energy that the player can notice, such as pausing in the background, is a persisted option.
- A change to the game loop or painting says in the PR what it does to the work per step and per frame (a test, a
  profile or reasoning), and names the measurement that is missing. The CPU seconds of [`energy.sh`](#measuring)
  running, paused and minimized come from the maintainer's reference machine, so that the numbers can be compared;
  agents do not start energy or GPU measurements on their own.
- New content about ecology, economy or technology is checked against the [pitfalls](#pitfalls-to-check-new-content-against-guide) below, and no
  problem is shown without something the player can do about it, because hopelessness makes players turn away.

### Android

The Android app follows the rules above and these, which a phone needs more than a desktop does:

- The simulation and every timer stop in `onStop`, not only in `onPause`, because with several windows an activity
  that is paused can still be visible, and one that is stopped never is. `onStart` lets them go on.
- No wake locks, no foreground service and no work in the background (no `WorkManager` job, no alarm): a game that
  is not on the screen does nothing, and the save happens in `onStop`.
- Frames come only from the Compose frame clock (`withFrameNanos`, which follows Choreographer), never from a timer or
  a thread of our own, so that nothing is drawn while the screen is off or the app is out of sight.
- Doze and the battery saver are respected, not worked around: the app asks `PowerManager.isPowerSaveMode` and listens
  to `ACTION_POWER_SAVE_MODE_CHANGED`, and the battery state comes from the sticky broadcast `ACTION_BATTERY_CHANGED`,
  not from polling.
- Before each release the energy use is checked with the Power Profiler of Android Studio or Battery Historian, with
  the game running, paused and in the background, and the result goes into the pull request (the rule on measuring
  above).

How the client modules fit was checked in [#929](https://github.com/dheid/micropolis/issues/929): `IdlePause`,
`PowerTickListener`, `PowerSource` and `PowerState` use no AWT or Compose type, so the lifecycle drives them with
`setInForeground(false)` and `setMinimized(true)` in `onStop` (and the reverse in `onStart`), `followScreen` for
`ACTION_SCREEN_OFF` and `ACTION_SCREEN_ON`, and a `PowerSource` that implements `subscribe` with the broadcasts.
`PolledPowerSource` is a desktop design and is not used. Missing, tracked in [#1053](https://github.com/dheid/micropolis/issues/1053), is only that `IdlePause` halts the simulation just
when the option `pauseInBackground` is on, while an app must always stop in `onStop`.

## Sources

|                                                                                      Source                                                                                       |                              State                              |                                                                     How we use it                                                                      |
|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------|
| Microsoft, [Energy efficiency essentials](https://learn.microsoft.com/en-us/gaming/sustainability/xbox-game-energy-efficiency-essentials) (Xbox Developer Sustainability Toolkit) | Read; the page is archived, current copies are on docs.xbox.com | Main source of the rules below. Its GPU advice applies, because Skia draws with the GPU; DirectX and console telemetry advice does not apply           |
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
fewer frames, which is the largest saving left at Fast and Super Fast; the [battery saver](#battery-saver) sets it.
The ambience of the modern mode looks at the visible tiles every 500 ms and mixes a few loops, but only while it is heard:
it has no timer, and gives the audio device back, while it is switched off or at volume 0 and while the game is in the
classic mode, paused, out of sight or saving battery (`Ambience`).
The light of the day of the map follows the local time of the computer in 24 steps and draws no frame of its own: one
wake-up per hour (`DayLightClock`, through the `Scheduler`) changes the light at the next step, and none is scheduled
while the game is paused or the window is out of sight, after which the light catches up at once.

What the game notices, by system ("focus": another window takes it, so the game counts as in the background):

|              State               |            macOS            |           Windows           |         Linux         |
|----------------------------------|-----------------------------|-----------------------------|-----------------------|
| Minimized, another application   | window state, focus         | window state, focus         | window state, focus   |
| Locked screen                    | focus (measured)            | session event, not verified | logind, hint measured |
| Another user's session           | session event, not verified | session event, not verified | not verified          |
| Display off, not locked          | screen event (measured)     | not reported                | not reported          |
| Screen saver, virtual desktop    | not verified                | not verified                | not verified          |
| Covered without losing the focus | not noticed                 | not noticed                 | not noticed           |

`ScreenPresence` listens to the JDK, which reports no session or screen events on Linux. There `LinuxScreenLock` follows
the `LockedHint` of logind, which GNOME and KDE set when they lock: `gdbus monitor` waits for the signals of logind, so
nothing asks again and again, and `busctl` then reads the state of the own session. A system without one of the two
programs, a locker that does not tell logind, and the snap (no `gdbus`, and confinement keeps logind away) notice a lock
only if it takes the focus of the window.

Checked on GNOME 50 (Wayland, 2026-12-20): `session/auto` resolves to the own session, `gdbus monitor` delivers a
`PropertiesChanged` signal with `LockedHint` for each change, and `busctl` reads the new value (the hint was set by
hand with `SetLockedHint`, the screen was not locked). Not checked: a real lock on X11 or Wayland, KDE, whether a lock
takes the focus there, Windows. No signal is known for a screen saver that does not lock, for a virtual desktop or for
a covered window: neither the JDK nor Compose reports them, so the game counts the window as watched.

Pausing changes what the player experiences, so it is an option that players can switch off, not a silent change of
behavior. It does not affect determinism: a paused game takes no simulation steps.

## Power state

`PowerSource` (client) tells whether the device drains its battery and whether the power saver of the system is on;
what the game does with it is the [battery saver](#battery-saver). The desktop asks in the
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
read the `uevent` files of the batteries, but not ask the power profiles daemon, so the game does not run `busctl` there
(`PowerProbes.busCommands`) and the power saver is not seen: AppArmor denies `busctl` even the socket name it binds,
which fails the smoke test of the snap.

On macOS a question costs about 20 ms of CPU time (two runs of `pmset`, M1, 2026-12-19), against 0.3 s per minute of a
paused game in the [baseline](#baseline).

## Battery saver

The setting **Battery Saver** (`BatterySaver`: *Off*, *On Battery*, *Always*; stored as `battery_saver`; default *On
Battery*, maintainer decision of 2026-12-18) is the player's choice to trade smoothness for battery life, as the rules
[above](#rules) ask. *On Battery* is active while `PowerState` says the device drains its battery or the power saver
of the system is on (`BatterySaver.isActiveOn`), *Always* regardless of the power, *Off* never. `BatterySaving` decides
on the user interface thread, from the choice and the `PowerSource`, and tells these measures when the choice or the
power changes (`reloadOptions` applies it after every change of the settings):

|         Measure          |                                                  What it does                                                   |
|--------------------------|-----------------------------------------------------------------------------------------------------------------|
| Frames (`FrameLimit`)    | `SimulationLoop.minimumTickMillis(50)`: 20 instead of 40 ticks a second at Fast and Super Fast, with more steps |
| Blinking (`IdlePause`)   | the bolt of zones without power shows steadily, as while the game idles, without a timer                        |
| Pause (`IdlePause`)      | the simulation halts in the background and when minimized, whatever "Pause in the Background" says              |
| Smoothing (`MainWindow`) | the map scales with nearest neighbor (`BatterySaving.interpolation`) instead of bilinear                        |
| Note (`StatusBarModel`)  | the status bar says "Battery Saver" in words, not by color                                                      |
| Title (`TitleDrift`)     | the city behind the welcome dialog is a still picture, so its drift draws no frame                              |

Nothing is stored by the measures: the smooth scaling and the pause stay as the player chose them, and the *Animation*
switch of the Options menu (`DisplaySwitch`) is never turned on by the saver. The city advances as fast as before, because
a tick of 50 ms runs two (Fast) or ten (Super Fast) steps, so results and speed stay the same
(`LoopTick`); the slower speeds tick every 125 ms or less often anyway. The loop restarts when the period changes, and only
if it ran (`FrameLimit`). `TileAnimation.showEvery` is not used: in a living city it saves no frame (#1037).

Not measured yet: the saving on a notebook on battery (procedure of [Measuring](#measuring) with `energy.sh` or
`energy.ps1`, `NORMAL` and `SUPER_FAST`, with the saver *Off* and *Always*). The development PC has no battery, so the
measurement has to come from another machine.

## GPU

On notebooks with two GPUs the game asks for the integrated one, because waking the discrete GPU for a 2D tile map costs
power. `IntegratedGraphics` sets Skiko's `skiko.gpu.priority` to `integrated` in the launcher, so that `java -jar` and the
packages behave alike; it applies to Metal and Direct3D, not to OpenGL on Linux. A player who wants the other GPU starts
with `-Dskiko.gpu.priority=discrete`. Effects of the modern mode
([Modern rendering](https://github.com/dheid/micropolis/milestone/30)) are made for the integrated GPU too and are
switched off by the [battery saver](#battery-saver) where they cost frames. Not yet verified on a machine with two GPUs: which GPU the OS tools show, frame
rate and power.

On macOS the packages need no `NSSupportsAutomaticGraphicsSwitching` in the `Info.plist`: the installers and the
portable archive are built only for Apple Silicon, which has one GPU, so there is nothing to choose. Two GPUs exist only
in Intel MacBook Pros (built until 2019); there the game runs as `java -jar`, where the `Info.plist` of the Java
launcher counts, which the game cannot change, so `skiko.gpu.priority=integrated` is all it can do.

The game logs `Renderer: <API>, <details>` after its first frames and shows the API in the "Display" line of a problem
report; a name that starts with `SOFTWARE` means the CPU draws.

### The snap

Checked on 2026-12-20 with the snap built from `main` (`packaging/package.sh snap`, snapcraft in a container, `snap pack`,
`snap install --dangerous`; only the plugs of `snap connections` were connected, no `gpu-2404`), Ubuntu 26.04, a Wayland
session, NVIDIA GeForce RTX 4060 Ti with the proprietary driver:

|               Observation               |                                                Result                                                |
|-----------------------------------------|------------------------------------------------------------------------------------------------------|
| `Renderer: ` line                       | `OPENGL`, `Vendor: NVIDIA Corporation`, `Model: NVIDIA GeForce RTX 4060 Ti/PCIe/SSE2`, 16380 MB VRAM |
| Open render devices of the game process | `/dev/dri/renderD128`, `/dev/nvidia0`, `/dev/nvidiactl`, `/dev/nvidia-modeset`                       |
| Meaning                                 | the GPU draws; neither Mesa's llvmpipe nor Skiko's software renderer is in use                       |

The plug `opengl` is enough on this system, so the snap needs no `gpu-2404` interface. Not checked: a system with Mesa
drivers (AMD, Intel), where the snap's own `libgl1` could meet a driver it cannot use; whoever has one repeats the
steps (`micropolis-java 2>&1 | grep 'Renderer: '`, `ls -l /proc/<pid>/fd | grep -E '/dev/dri/renderD|/dev/nvidia'`).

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

On Windows [`energy.ps1`](../.claude/skills/play-check/energy/energy.ps1) does the same (`SETTLE`, `MEASURE` and
`JAVA_FLAGS` as environment variables; it draws on the real desktop with the renderer Skiko picks). Windows gives Java
neither context switches, energy impact nor package power, so those columns show "-"; compare the CPU seconds per
minute.

```powershell
./gradlew shadowJar
.claude/skills/play-check/energy/energy.ps1 build/libs/micropolis-<version>.jar NORMAL SUPER_FAST
```

The states are the six speeds in front (`SUPER_SLOW` to `SUPER_FAST`, `PAUSED`), `MINIMIZED`, `BACKGROUND` (another
window has the focus), `COVERED` (another window lies over the game), each of the last three also with "Pause in the
Background and When Minimized" switched off (`_NO_PAUSE`), and `DIALOG` (the yearly budget dialog stays open). The
column "In state" says how much of the time the game really was in the state; repeat a row below 100 %. Do not use the
machine during a run, keep it on battery and close other programs. Numbers of different machines cannot be compared,
and two runs on one machine differ by some percent, more while the just-in-time compiler still works.

With a real display the script measures the renderer of that display and prints it after the table;
`SKIKO_RENDER_API=SOFTWARE` in front measures the CPU renderer.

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
because it needs root. The table is older than the changes under [Largest consumers](#largest-consumers); measure it
again before comparing a change with it.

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

#### Drawn by a GPU and by the CPU

2026-12-20, commit `77fbb7f3`, MacBook Pro (M1, 8 GB, GPU Apple M1 with 8 cores, built-in display), macOS 27.3, on AC
power, two runs of `energy.sh PAUSED NORMAL SUPER_FAST` with `METAL` and two with `SKIKO_RENDER_API=SOFTWARE`
(logged as `SOFTWARE_COMPAT`). Every row was 100 % in its state. Not comparable with the table above, which was
measured on battery and at an older commit.

|   State    | Renderer | CPU s per minute (run 1, 2) | % of one core | Context switches/s | Energy impact |
|------------|----------|----------------------------:|--------------:|-------------------:|--------------:|
| PAUSED     | GPU      |                    0.3, 0.3 |      0.6, 0.6 |           110, 107 |      0.6, 0.6 |
| NORMAL     | GPU      |                    7.3, 9.3 |    12.2, 15.4 |           419, 360 |    12.1, 15.5 |
| SUPER_FAST | GPU      |                  23.5, 24.8 |    39.1, 41.4 |         1315, 1185 |    39.0, 41.4 |
| PAUSED     | CPU      |                    0.2, 0.2 |      0.3, 0.4 |             26, 26 |      0.3, 0.3 |
| NORMAL     | CPU      |                  62.3, 62.1 |  103.8, 103.6 |         1042, 1030 |  103.4, 103.4 |
| SUPER_FAST | CPU      |                  63.5, 62.4 |  105.8, 103.9 |         1039, 1030 |  105.5, 103.6 |

Against software rendering the GPU saves about 54 CPU seconds per minute at `NORMAL` and 39 at `SUPER_FAST` on this
machine. The CPU renderer keeps a core busy at both speeds, so it may draw fewer frames than the GPU does. With the
GPU, `MapChunk.copyOf` and `MapLayer.renew` together take 4 % of the event thread's time at `NORMAL` and 10 % at
`SUPER_FAST` (their total time ÷ 40 s).

#### Drawn by the tile shader

2026-12-20, `main` at `05a79c72` against [#1052](https://github.com/dheid/micropolis/issues/1052) at `1c6edace`,
MacBook Pro (M1, 8 GB, GPU Apple M1, built-in display), macOS 27.3, on AC power without low power mode, JDK 25.0.5.1,
`METAL`. Two runs of `energy.sh NORMAL SUPER_FAST` each, alternating, without a CI job or a Gradle test running. Every
row was 100 % in its state. Package power was not measured, because it needs root.

|   State    | Drawn by | CPU s per minute (run 1, 2) | % of one core | Context switches/s | Energy impact |
|------------|----------|----------------------------:|--------------:|-------------------:|--------------:|
| NORMAL     | chunks   |                    8.7, 8.8 |    14.4, 14.6 |           352, 362 |    14.5, 14.7 |
| NORMAL     | shader   |                    6.2, 6.2 |    10.3, 10.4 |           329, 334 |    10.5, 10.6 |
| SUPER_FAST | chunks   |                  22.6, 21.9 |    37.7, 36.5 |         1191, 1143 |    37.7, 36.5 |
| SUPER_FAST | shader   |                  17.8, 18.2 |    29.7, 30.4 |         1238, 1230 |    30.1, 30.8 |

The shader saves 29 % to 30 % of the CPU time at `NORMAL` and 17 % to 21 % at `SUPER_FAST`. A `method-timing`
recording at `SUPER_FAST` (10 s to settle, 30 s measured, the start included) counted 25,920 calls of
`MapChunk.copyOf` with chunks and 15 with the shader.

The same comparison on Windows, 2026-12-20: `main` before [#1069](https://github.com/dheid/micropolis/pull/1069)
(`05a79c72`, chunks) against `main` with it (`8c7fc287`, shader), desktop PC (NVIDIA GeForce RTX 4060 Ti), Windows 11
Pro build 26300, JDK 25.0.5.1, `DIRECT3D`. Two runs of `energy.ps1 NORMAL SUPER_FAST` each, alternating, with 10 s to
settle and 30 s measured. Every row was 100 % in its state. Windows gives Java neither context switches, energy impact
nor package power, so only the CPU time is compared.

|   State    | Drawn by | CPU s per minute (run 1, 2) | % of one core |
|------------|----------|----------------------------:|--------------:|
| NORMAL     | chunks   |                    9.1, 8.4 |    15.2, 13.9 |
| NORMAL     | shader   |                    2.6, 2.7 |      4.3, 4.5 |
| SUPER_FAST | chunks   |                  32.6, 31.9 |    54.3, 53.1 |
| SUPER_FAST | shader   |                    7.7, 7.8 |    12.8, 13.1 |

The shader saves 68 % to 71 % of the CPU time at `NORMAL` and 75 % to 76 % at `SUPER_FAST`, far more than on the
M1 above; the two machines differ in more than the GPU, so do not compare the percentages. The look of the map on a GPU (scrolling, zooming, smooth
scaling, earthquake, blinking bolt) was not checked on this machine.

### Largest consumers

What a running city costs, from JDK Flight Recorder profiles (`NORMAL` and `SUPER_FAST`), and what was done about it.
The first table of the baseline is older than these changes.

|                   Consumer                    |                                                                                                                State                                                                                                                |
|-----------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Redrawing the mini map                        | `MiniMapBitmap.makeImage` fell from 0.45 ms to 0.15 ms ([#920](https://github.com/dheid/micropolis/issues/920), [#1038](https://github.com/dheid/micropolis/issues/1038)); it draws in the frame after a change                     |
| Work of each step on the event thread         | The maps drew every looping tile for each step, five times a frame at `SUPER_FAST`; now listeners only note changes and the frame draws them once: 7.2 ms → 0.05 ms a step ([#928](https://github.com/dheid/micropolis/issues/928)) |
| Uploading changed chunks of the map (GPU)     | Up to 153 MB/s of new textures at `SUPER_FAST`; gone since the [tile shader](#drawn-by-the-tile-shader), which copies chunks only during a shake and at the start ([#1052](https://github.com/dheid/micropolis/issues/1052))        |
| The just-in-time compiler in the first minute | Fewer threads or other collectors saved nothing; the class archive of the first run does ([JVM options](#jvm-options), [#927](https://github.com/dheid/micropolis/issues/927))                                                      |
| Drawing the frame                             | What is left: about 3 ms a frame without a GPU. The engine itself takes 14 µs a step with the classic rules and up to about 140 µs with all modern ones in a dense city ([PERFORMANCE.md](PERFORMANCE.md))                          |

## JVM options

Every launcher starts the game with the options of [`packaging/jvm-options.sh`](../packaging/jvm-options.sh), which
`package.sh` (installers, portable archive, AppImage, snap), the wrappers of the AUR and OBS packages and the launcher
of the Flatpak source, so that all packages start alike ([#927](https://github.com/dheid/micropolis/issues/927)). Besides the heap
(`-Xmx1g`) it holds `-XX:+AutoCreateSharedArchive` with
`-XX:SharedArchiveFile=~/.micropolis/micropolis.jsa` (in the snap `${SNAP_USER_DATA}/.micropolis/`): the first run
writes the classes it loaded to that file when it ends, and later runs map them instead of loading, linking and
verifying them again. A new JAR or JVM makes the JVM write the archive again by itself. The process therefore ends later
after the first run, when the window is closed already: 1.7 s instead of 0.35 s after the signal, 3.8 s on a slowed CPU. The game creates the folder
(`PlayerFolder.ensureExists`), because the JVM does not. The runtime that jpackage bundles also gets the CDS archive
of the JDK classes (`--generate-cds-archive`), which a runtime made by jlink lacks and the archive of the game builds on.

`--enable-native-access=ALL-UNNAMED` is not among the options: the manifest of the JAR holds `Enable-Native-Access`,
which counts in every launcher, because each starts the JAR as one (the jpackage launcher too). With the option on top,
every start that uses the archive logged `[error][cds] Mismatched values for property jdk.module.enable.native.access`
(JDK 25.0.5.1).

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
7 MB compressed).

On macOS (2026-12-20, Apple M1, Metal, the app image of `package.sh`, median of five alternating runs, load average 2 to
4), the launcher expands `${HOME}` and the archive is written and used:

|    App image    | s to the `Renderer: ` line | CPU s, 8 s after that line |
|-----------------|---------------------------:|---------------------------:|
| without archive |                       1.76 |                       3.85 |
| with archive    |                       1.23 |                       2.64 |

Windows was not measured: the launcher has to expand `${USERPROFILE}` there, which has not been checked; where it does
not, the archive is not written and the start stays as before.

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
