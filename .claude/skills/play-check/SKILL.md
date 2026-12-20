Start the game in a virtual display, load a sample city, drive it with xdotool and take screenshots, to
see a UI change working in the real game. Use after a change to the window, panels, dialogs or menus, when asked to
start, try out or screenshot the game, and before reporting a UI change as done; the argument says what to look at.

<!-- No YAML front matter: Spotless' Markdown formatter (flexmark) breaks it, so Claude Code takes the name from the
directory and the description from the first paragraph. -->

# Check a change in the game

Look at: `$ARGUMENTS`

Headless tests come first ([AGENTS.md 5.4a](../../../AGENTS.md#54a-design-for-testability-headless-first)); this
check shows what they cannot: the real look, fonts, interface sizes and the layout of the whole window
([section 10, step 5](../../../AGENTS.md#10-agent-workflow)). The game is a Compose application without a Swing
component (#842), so the Swing MCP server (`mcp__Swing_MCP__*`) cannot see it: drive it with `xdotool` (mouse and keys by
screen coordinate) and take the pictures with `import -window root` (ImageMagick), under `xvfb-run` or `Xvfb` on Linux.
Without these tools, look at dialogs as described below; for anything else start the game for the user instead (step 6) and
say what was not checked.

## Dialogs without a display (the way on macOS)

The dialogs (prompts, sample city, scenario, settings, budget, About, new city) need no game, display, Xvfb or xdotool to
be looked at, so use this on macOS, where those tools are missing:

```bash
./gradlew :micropolis-presentation-compose:jvmTest --tests '*DialogShotsTest' --rerun
```

It writes `micropolis-presentation-compose/build/reports/compose-shots/dialog-*.png` (`DialogShotsTest`): each dialog as
its host function opens it, so at its real size at 100 %, in the light theme, without the title bar of the system.
`--rerun` is needed, because a test result from the build cache writes no pictures. For another theme, language or
interface size change the values in the test for the time of the check; a new dialog gets a test method there. Read the
PNGs; a transparent area is one that the content of the dialog does not paint. They show no window behavior (focus, keys, resizing); cover that with Compose UI tests.

## 1. Build the jar

The jar must contain the change, so build it after the last edit (the checks of the change already did, if they ran
`build` or `shadowJar` of the whole game):

```bash
./gradlew shadowJar
```

## 2. Launch

Start the jar in a virtual display of its own, with the settings and the home directory in the scratchpad, so that the
check neither reads nor changes the player's settings, recent cities or autosaves, and with software rendering
(`SKIKO_RENDER_API=SOFTWARE`; the Skia layer logs "Cannot create Linux GL context" under Xvfb, which is harmless):

```text
SKIKO_RENDER_API=SOFTWARE xvfb-run -a -s "-screen 0 1600x1000x24" java -Duser.language=en -Duser.country=US
  -Djava.util.prefs.userRoot=<scratchpad>/prefs-<id> -Duser.home=<scratchpad>/home-<id>
  -jar <newest jar> > <scratchpad>/game-<id>.log 2>&1
```

The newest jar is `ls -t <worktree>/build/libs/micropolis-*.jar | head -1`; `build/libs/` keeps the jars of older versions,
because builds do not clean it. Run it in the background, wait about 15 s for the window and read the log for the stack
trace if no window appears: `application { }` of Compose exits at once when no window is shown in its first composition,
so a game that ends right after the start is such a crash.

- Another language: `-Duser.language=de -Duser.country=DE`; menu paths and button texts then change with it.
- A larger interface, as on a HiDPI screen: add `-Dsun.java2d.uiScale=1.5` (bugs in widths and wrapping often only
  show there).
- On macOS and Windows leave out `xvfb-run`; the window then opens on the real screen.
- No `xvfb-run` (it vanished from the maintainer machine once): `Xvnc :77 -geometry 1200x800 -depth 24 &` (TightVNC,
  without `-SecurityTypes`), start the game with `DISPLAY=:77`, take the picture with `DISPLAY=:77 import -window root
  <file>.png`; `java.awt.Robot` screen capture is refused there.

## 3. Open a city

The welcome dialog and the list of sample cities are windows of the Compose application. Take a screenshot, then press
the buttons with `xdotool mousemove <x> <y> click 1` at the position in the picture ("Sample Cities…" and then "Open", or
"Found City on This Map" for a generated map). 1280 × 800 is the smallest window size the interface is designed for,
1600 × 1000 fits the virtual screen.

## 4. Act

- Everything is one Compose canvas per window: click, drag and wheel with `xdotool` at positions taken from a screenshot.
  The dividers beside the map are part of it too; their arrows fold the parts.
- Keys: `xdotool key F8` for the dividers or `Escape` for the notification. `xvfb-run` has no window manager, and
  xdotool then delivers keys unreliably and cannot press number pad keys; use the plain Minus key to check zooming and,
  for a shortcut that matters, a Compose UI test.
- A dialog (budget, settings, a prompt) is a window of its own on top of the main window; the simulation stays paused
  until it is answered (`SimulationPause.pausedUntil`). Without a window manager the setting "Pause in the Background
  and When Minimized" (on by default) can keep the game halted after the dialog closed, and the speed controls show the
  pause, whatever speed is chosen. That is the virtual display, not a bug of the game.

## 5. Look

`import -window root <file>.png`, then read the PNG. Check what the arguments asked for and what the change could have
broken nearby: cut-off or overlapping parts, text wrapped too narrow, sizes after resizing the window or a divider,
focus and keyboard. Copy the screenshots worth keeping into the scratchpad and send the important ones to the user with
`SendUserFile`.

## Shortcut: one look per picture

`.claude/skills/play-check/pref-shot.sh <jar> <out.png> theme=DARK ui_scale=200` starts the jar in an Xvfb of its own with
those stored settings (keys of `StoredOptions`) and saves the screen; several calls can run at the same time. Use it to
compare themes and interface sizes (a window wider than the virtual screen cuts off the right end at 200 %).

Further options (all optional, existing calls work as before):

- `--recent <city file>` (repeatable, most recent first) seeds the recent cities (`recent.cities.count`, `recent.city.N`),
  so the start dialog lists them with previews. Use a `.cty` from `micropolis-presentation-client/src/main/resources/cities/`.
- The "look for a newer version" question is suppressed by every run: the script sets `update_check_asked=true`
  (`UpdateAtStart` asks only while that preference is missing; `update_check` itself does not suppress it). Pass
  `update_check_asked=false` to see the question.
- `--steps <file>` runs one xdotool action per line (its arguments, for example `mousemove 700 400 click 1`, `key Escape`,
  or `wait 2` for a pause) and saves a screenshot after each line as `<out>-step-NN.png`. Without `--steps` the start
  dialog is closed by a click and Escape, as before; with `--steps` the start screen is left alone, so the steps decide.
- `--wait <seconds>` (default 14) sets how long the game gets to start before the first action.

Example, the start dialog with two recent cities and the first city opened:

```bash
printf 'wait 1\nmousemove 700 400 click 1\nwait 1\nkey Escape\n' > "$scratch/steps.txt"
.claude/skills/play-check/pref-shot.sh build/libs/micropolis-<version>.jar "$scratch/start.png" \
  --recent micropolis-presentation-client/src/main/resources/cities/bluebird.cty \
  --recent micropolis-presentation-client/src/main/resources/cities/bruce.cty --steps "$scratch/steps.txt" theme=DARK
```

It writes `$scratch/start-step-01.png` and so on, one per line of the steps file. Check the coordinates in the first
screenshot before writing the clicks.

## Shortcut: a dialog from the menu bar

`.claude/skills/play-check/menu-shot.sh <jar> <menu x> "Up Return" <out.png>` starts the jar in Xvfb, opens the menu at
that x position (Help is at 311) and takes the screenshot (the Help menu holds Manual and About).

## Shortcut: energy use per state

`.claude/skills/play-check/energy/energy.sh <jar> [state ...]` (on Windows `energy.ps1`) prints what the game costs
running, paused, minimized, covered and so on ([docs/SUSTAINABILITY.md](../../../docs/SUSTAINABILITY.md#measuring)).

## 6. Finish

Read the log of the game for `Exception|Error` (`grep -E "Exception|Error" | grep -v "Linux GL context"`;
`LineUnavailableException` is the missing sound device of Xvfb), then stop the game and its Xvfb. If the user wants to try
the game themself, start it on their screen in the background:

```bash
java -jar "$(ls -t build/libs/micropolis-*.jar | head -1)"
```

Report what was checked, with screenshots, and what could not be (other systems, a real screen reader, sound).
