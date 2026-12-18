Start the game in a virtual display, load a sample city, drive it with the Swing MCP tools and take screenshots, to
see a UI change working in the real game. Use after a change to the window, panels, dialogs or menus, when asked to
start, try out or screenshot the game, and before reporting a UI change as done; the argument says what to look at.

<!-- No YAML front matter: Spotless' Markdown formatter (flexmark) breaks it, so Claude Code takes the name from the
directory and the description from the first paragraph. -->

# Check a change in the game

Look at: `$ARGUMENTS`

Headless tests come first ([AGENTS.md 5.4a](../../../AGENTS.md#54a-design-for-testability-headless-first)); this
check shows what they cannot: the real look, fonts, interface sizes and the layout of the whole window
([section 10, step 5](../../../AGENTS.md#10-agent-workflow)). It needs the Swing MCP server (`mcp__Swing_MCP__*`
tools) and, on Linux, `xvfb-run`. Without the server, start the game for the user instead (step 6) and say what was
not checked.

## 1. Build the jar

The jar must contain the change, so build it after the last edit (the checks of the change already did, if they ran
`build` or `shadowJar` of the whole game):

```bash
./gradlew shadowJar
```

## 2. Launch

Launch with `mcp__Swing_MCP__launch_app`, a fresh session id each time. The settings and the home directory go into the
scratchpad, so that the check neither reads nor changes the player's settings, recent cities or autosaves:

```text
xvfb-run -a -s "-screen 0 1600x1000x24" java -Duser.language=en -Duser.country=US
  -Djava.util.prefs.userRoot=<scratchpad>/prefs-<id> -Duser.home=<scratchpad>/home-<id>
  -jar <newest jar>
```

The newest jar is `ls -t <worktree>/build/libs/micropolis-*.jar | head -1`; `build/libs/` keeps the jars of older versions,
because builds do not clean it.

- Another language: `-Duser.language=de -Duser.country=DE`; menu paths and button texts then change with it.
- A larger interface, as on a HiDPI screen: add `-Dsun.java2d.uiScale=1.5` (bugs in widths and wrapping often only
  show there).
- On macOS and Windows leave out `xvfb-run`; the window then opens on the real screen.
- No window in `list_windows` (and no screenshot target): the game crashed at start; read `get_app_output`
  for the stack trace (a `ComposePanel` without preferred size failed in `pack()` once, #906).
- No `xvfb-run` (it vanished from the maintainer machine once): `Xvnc :77 -geometry 1200x800 -depth 24 &` (TightVNC,
  without `-SecurityTypes`), start the game with `DISPLAY=:77`, take the picture with `DISPLAY=:77 import -window root
  <file>.png`; `java.awt.Robot` screen capture is refused there.

## 3. Open a city

1. The welcome dialog and the list of sample cities are Compose, which `find_component` by `TEXT` and
   `handle_dialog` do not see: `select_window` 1, take a screenshot of it, then `find_component` with query
   `ComposePanel` by `CLASS` and `click` the panel of the dialog (its bounds match the dialog) at the `x`/`y` of the
   button in the screenshot ("Sample Cities…" and then "Open", or "Found City on This Map" for a generated map).
2. `select_window` 0, `move_window` to 0, 0 and `resize_window` to the size to check (1280 × 800 is the smallest the
   interface is designed for, 1600 × 1000 fits the virtual screen).

## 4. Act

- Menus: `select_menu_item` with a path such as `Overlays > Population Density` or `Disasters > Monster`. An item that
  asks first answers `pending` with the dialog; it is a Compose prompt, so click its `ComposePanel` at the button
  (screenshot of `select_window` 1 first) instead of `handle_dialog`.
- Components: `find_component` by `TEXT`, `TOOLTIP` or `CLASS` (`SplitPaneDivider` finds the dividers), then `click`.
  The map, the tool palette, the side panel and the status bar are `ComposePanel`s (query `ComposePanel` by `CLASS`,
  the bounds tell them apart): `click`, `drag` and `mouse_wheel` on them with `x`/`y` relative to the panel.
- Dividers: `drag` from the divider (`fromX` 2) to a point in another component (`toUid`, for example the map's
  `ComposePanel`); `toX`/`toY` are relative to the target and must lie inside it.
- Keys: `press_key`, for example `F8` for the dividers or `ESCAPE` for the notification.
- After closing a modal dialog (budget, settings, a prompt), call `select_window` 0 before you look at the simulation:
  `xvfb-run` has no window manager, which would activate the main window again, and the clicks of the tools do not
  either, so the setting "Pause in the Background and When Minimized" (on by default) keeps the game halted and the
  speed controls show the pause, whatever speed is chosen. That is the virtual display, not a bug of the game.

## 5. Look

`take_screenshot` with `mode` `SCREEN` (the default `PAINT` leaves out what only the screen shows), then read the PNG.
Check what the arguments asked for and what the change could have broken nearby: cut-off or overlapping parts, text
wrapped too narrow, sizes after resizing the window or a divider, focus and keyboard. Copy the screenshots worth
keeping into the scratchpad and send the important ones to the user with `SendUserFile`.

## Shortcut: one look per picture

`.claude/skills/play-check/pref-shot.sh <jar> <out.png> theme=DARK ui_scale=200` starts the jar in an Xvfb of its own with
those stored settings (keys of `StoredOptions`) and saves the screen; several calls can run at the same time. Use it to
compare themes and interface sizes (a window wider than the virtual screen cuts off the right end at 200 %).

## Shortcut: a dialog from the menu bar

Without the Swing MCP server, `.claude/skills/play-check/menu-shot.sh <jar> <menu x> "Up Return" <out.png>` starts the
jar in Xvfb, opens the menu at that x position (Help is at 423) and takes the screenshot (the Help menu holds only About).

## 6. Finish

First copy the output of the game, because `stop_app` deletes it: `cp <outputFile of launch_app> <scratchpad>/`,
then `grep -E "Exception|Error" | grep -v "Linux GL context"` on the copy (`LineUnavailableException` is the missing
sound device of Xvfb). Then `stop_app` with the session id. If the user wants to try the game themself, start it on their screen in the
background:

```bash
java -jar "$(ls -t build/libs/micropolis-*.jar | head -1)"
```

Report what was checked, with screenshots, and what could not be (other systems, a real screen reader, sound).
