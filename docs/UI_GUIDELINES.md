# UI and accessibility guidelines

What Micropolis takes from established game UX, accessibility and store quality guidelines. The binding rules are in
[Rules](#rules); the other sections give the background, the thresholds and the sources.

Micropolis is an offline game; its current front end is made for the desktop with mouse and keyboard. Touch screens
count for reachability and target size ([Input and navigation](#input-and-navigation)), because an Android app is a
long-term target ([ROADMAP.md](ROADMAP.md#platforms)). Parts of a guide that only concern consoles,
online play, voice chat, subtitled dialogue or purchases are left out. Nothing here claims certification or
compliance. Guidelines change, so check the source before relying on a number.

## Rules

The binding rules for every new or changed piece of UI; [AGENTS.md](../AGENTS.md) sections 6.4 to 6.7 point here, and
section 6.3 there holds the basics of the GUI thread and player feedback. Existing gaps are roadmap items
([ROADMAP.md](ROADMAP.md)), not a reason to add new ones.

### Accessibility rules

Required for every new or changed piece of UI, so that more people can play; thresholds, background and sources
(Xbox, Game Accessibility Guidelines, AbleGamers APX) are in the sections below.

- **Text**: body height ≥ 18 px at 1080p (`MicropolisTheme` has no style below 16 sp), scalable to 200 %; no text in images; layouts grow with longer
  translations.
- **Contrast**: text ≥ 4.5:1, large text and inactive elements ≥ 3:1, meaningful icons and lines ≥ 3:1. Test
  color constants for contrast in unit tests.
- **Color and sound** are never the only channel: add a label, shape or pattern (overlays, graphs and the demand
  indicator need legends or patterns usable for color-blind players), and show every audible warning.
- **Input**: everything works with keyboard only and mouse only, without held or simultaneous keys where
  avoidable; menus have mnemonics and accelerators, focus order is logical; new shortcuts are defined in the bundles
  like existing ones, never hard-coded.
- **Focus** is visible, moves into opened dialogs and returns afterwards; Esc closes every dialog.
- **Screen readers**: every control, icon-only buttons included, has a localized accessible name.
- **Motion**: no more than 3 flashes per second; new blinking, shaking or moving effects can be switched off.
- **Time**: nothing the player must read or act on disappears on a timer without a way to read it again.
- **Settings** are persisted; assistance never locks a player out of content.

### Interface rules

- **Place information by the four-level model** (Fagerholt & Lorentzon): the state of one place belongs on the map
  (diegetic or spatial), city-wide numbers in panels (non-diegetic), meta screen effects only as an optional extra.
- **Review UI changes against Hodent's usability pillars**: signs and feedback, clarity, form follows function,
  consistency, minimum workload, error prevention and recovery, flexibility.
- **The panel of the tutorial** is a card in the bottom left corner of the map, away from the notice in the top right
  one. It never stops the game, moves the map or blocks a tool, hides while the player draws and lets clicks beside it
  reach the map, because a lesson is followed by playing. After *Next* the map gets the keyboard focus, because the
  player acts there next and the button under the focus would then be *Skip Step*; a step that is done already keeps
  it on *Next*. The tool a step asks for carries a still arrow badge at its
  corner, which differs by its shape from the rings of the chosen and the focused tool, and a screen reader says it
  with the tool. A new step and a finished one are announced once; a finished step shows a check mark with words and
  stays until the player goes on. Beside a notice the card takes at most half of the height of the map; its text
  scrolls and its buttons stay in sight. A low card puts End Tutorial beside the number of the step and drops the room
  above and below its parts, so that two lines of the instruction show without scrolling; a low notice above the card
  leaves its preview of the map out, and without the card keeps it.
- **The words of a lesson** name tools and panels as the game does, say what to do before why, and how to do it with the
  keyboard too; at the full width of the card a title takes one line and an instruction five at most
  (`LessonTextsTest`), because the card scrolls on a small window.
- **A choice that shows elsewhere** scrolls there: a map chosen in the View menu scrolls the side panel back to the
  small map, as the demand meter does for the evaluation, so that the choice has a visible answer.
- **A hint** explains a situation the first time it happens (`client.hint`): a notice and a line of the message list,
  which pause nothing. It never replaces or covers an open notice, a month passes between a closed notice and the next
  hint, and a situation that a notice already explains gets none, so that nothing is said twice. A running lesson keeps
  the hints about what it explains, and a finished one counts them as read.
- **Engagement** comes from visible goals and progress and from difficulty the player controls, not from
  interruptions, pressure or forced effects (more in [GAME_DESIGN.md](GAME_DESIGN.md#rules)).
- **References** such as Game UI Database and Interface In Game are for studying patterns only; never copy their
  artwork or layouts, because it is third-party work (AGENTS.md section 8).

### Store quality rules

The desktop game is published in the Snap Store, from which the Ubuntu App Center installs it (maintainer
decision, [#677](https://github.com/dheid/micropolis/issues/677); `snap/snapcraft.yaml`), and on [itch.io](https://dheid.itch.io/micropolis). Flathub is its second Linux store
([#712](https://github.com/dheid/micropolis/issues/712); `packaging/flatpak/`), where it is not published yet
([#692](https://github.com/dheid/micropolis/issues/692)); where the Android app is
published is open ([#586](https://github.com/dheid/micropolis/issues/586)). The quality requirements of stores and console
certification that make sense for the game apply to every change, because they describe what players may
expect; sources are in [Quality requirements from stores](#quality-requirements-from-stores).

- **Start**: a fresh installation starts on a clean machine without further downloads; an unsupported system gets a
  message that says so.
- **Stability**: the game never crashes or freezes, also not after the computer sleeps and resumes; it stays
  responsive and handles exceptions.
- **Saves**: a save is never lost or damaged, and overwriting one needs the player's consent.
- **Exit**: the player can quit from a menu, the game shuts down cleanly, and nothing keeps running afterwards.
- **System**: no auto-start, no change to operating system settings without consent, no self-updater, and
  uninstalling removes the program cleanly.
- **Errors**: messages say in the player's language what happened and what to do; stack traces are optional details.
- **Honesty**: README, release notes and screenshots match the build; only features and accessibility support that
  really work are claimed; supported input devices and system requirements are named.
- **Languages**: every language offered is complete (`BundleCompletenessTest`).
- **Display**: windows and dialogs fit on 1280 × 800.
- **Privacy**: no data leaves the computer unasked, no advertisements, no rating prompts (network rules in AGENTS.md section 8). Sharing that the
  player explicitly starts or opts into (highscores, problem reports, update checks) is allowed; README says so as soon
  as such a feature exists.

Do not add store SDKs or requirements that only serve a listing (age ratings, achievements, controller
certification) without a maintainer decision; the Android app will bring the requirements of its store with it. The snap and the Flatpak are the sandboxed
packages: what they need from the game (another place for hidden folders, for Skiko's library) stays a setting of the
package, which the game reads like any other system property (`AutosaveFolder`).

### Desktop convention rules

From the Apple HIG, Microsoft Fluent / Windows, GNOME HIG and Material Design, so that the game behaves as players
expect; details, the shortcut table and a worked example are in [Desktop style guides](#desktop-style-guides). One
behavior on all operating systems, without platform variants, so there is only one interface to build and test. Vendor
visual styles, icons and fonts are not copied (AGENTS.md section 8). These rules apply to new and changed UI.

- **Shortcuts**: the standard keys for standard commands (Ctrl-based); never reassign them.
- **Menus**: disable items that do not apply instead of hiding them; an ellipsis (…, one character) only when more
  input is needed; frequent commands on top, groups set apart by separators.
- **Dialogs**: buttons name the action instead of Yes/No/OK; primary action at the far right, secondary actions to
  its left, Cancel/Quit or a destructive alternative at the far left, set apart; Esc cancels; Enter never confirms
  something destructive; no dialog only to inform and no stacked dialogs. A new dialog opens through `DialogHost`
  (`ask`) and returns its answer as a `CompletionStage`, so that nothing waits on the UI thread and the simulation
  pauses meanwhile (AGENTS.md 6.3).
- **Starting the game**: a change to a window, a dialog at the start or the start itself is started under Xvfb
  (`/play-check`) before it is pushed, because the headless tests do not run the application, and Compose's
  `application { }` exits at once when its first composition shows no window.
- **Visual hierarchy**: exactly one primary action per dialog, set as default button (Enter) and filled with the
  palette's accent color; all other buttons plain and alike, so the next step is obvious at a glance.
- **Layout**: the same window margin on all sides (16 px), 8 px between related controls, 16 px between groups, from
  shared constants; window sized from its content, no large empty areas; controls sit next to what they act on
  (preview navigation under the preview), and every group of options has a label naming the setting.
- **Labels**: a label is linked to its field (merged semantics, so that a screen reader reads both, and a mnemonic), and combo boxes show the current value.
- **Controls**: check boxes name the state they switch, without double negation; radio buttons always form a group
  for exactly one of several options, phrased in parallel, with a sensible preselection; radio buttons (2–5 options)
  left-aligned under their label, or a segmented control (2–4 options); switches for settings that are on or off; arrow
  buttons with tooltip and accessible name for stepping through items; generous button padding; previews in a
  hairline frame with slightly rounded corners instead of bevel borders.
- **Wording**: in English, title case for all UI elements and sentence case for full sentences; labels short and
  action-oriented (*Play*, *Next*), without words the context already gives; one verb per action (*Close*, *Quit*);
  never assemble sentences from fragments ([Writing](#writing)).
- **Targets and spacing**: controls at least 24 × 24 px at 100 % scaling, spacing on an 8 px grid, a tooltip on every
  icon-only control.

## Sources

|                                                                                     Guide                                                                                     |                                                               How we use it                                                               |
|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------|
| [Xbox Accessibility Guidelines](https://learn.microsoft.com/en-us/gaming/accessibility/guidelines) (XAG, version 3.2)                                                         | Main source of measurable thresholds. The Microsoft Learn pages are archived; current copies are on docs.xbox.com                         |
| [Game Accessibility Guidelines](https://gameaccessibilityguidelines.com/full-list/) (GAG)                                                                                     | Checklist: all "basic" items, "intermediate" where they fit a city builder                                                                |
| [AbleGamers Accessible Player Experiences](https://accessible.games/accessible-player-experiences/) (APX)                                                                     | Design patterns for access and challenge                                                                                                  |
| [PlayStation accessibility](https://www.playstation.com/accessibility/)                                                                                                       | We know of no public developer guideline. Sony offers accessibility tags in the PlayStation Store; Micropolis does not target PlayStation |
| [Steam Deck compatibility](https://partner.steamgames.com/doc/steamdeck/compat) and [Steam accessibility features](https://partner.steamgames.com/doc/accessibility_features) | Source of quality requirements; Micropolis is not published on Steam                                                                      |
| [Microsoft Store Policies](https://learn.microsoft.com/en-us/windows/apps/publish/store-policies)                                                                             | Source of quality requirements; Micropolis is not published there                                                                         |
| Fagerholt & Lorentzon, [Beyond the HUD](https://publications.lib.chalmers.se/records/fulltext/111921.pdf) (2009)                                                              | Vocabulary for where information is shown                                                                                                 |
| Celia Hodent, *The Gamer's Brain*                                                                                                                                             | Framework for usability and engagement reviews                                                                                            |
| [Game UI Database](https://www.gameuidatabase.com), [Interface In Game](https://interfaceingame.com)                                                                          | Reference galleries, not guidelines                                                                                                       |

The vendor style guides are listed under [Desktop style guides](#desktop-style-guides).

## Text and layout

- Default text body height (ascender to descender) at least 18 px at 1080p; scalable to 200 % without losing
  content or function (XAG 101).
- Sans-serif, sentence case, aligned to the reading direction, no more than about 80 characters per line (XAG 101).
- Plain language that a reader with seven to nine years of schooling understands (XAG 114).
- Scaled text reflows without scrolling in two directions (XAG 112).
- Do not bake text into images (XAG 102).
- Translations are often much longer than English: size components from their content, never from the English string.
- Resizable windows and panels, and a windowed mode (GAG intermediate, APX *Flexible Displays*).

## Interface size

The size chosen in the settings is split, because the display scale of Java (`sun.java2d.uiScale`) enlarges everything, the
map included, while `InterfaceScale` enlarges only text and controls (it multiplies the Compose density):

|     System     | Display scale (`sun.java2d.uiScale`) |             `InterfaceScale` (`interfaceZoom`)             |
|----------------|--------------------------------------|------------------------------------------------------------|
| Windows, Linux | whole part of the size (1 – 3)       | the rest, e.g. 1.5 for 150 % and 1.25 for 250 %            |
| macOS          | set by the system                    | the whole chosen size, on top of the scaling of the screen |

- The map, its tiles and sprites are enlarged by the display scale only, so they stay sharp; players zoom them on their own.
- The pixel art around the map (mini map with its overlays and legend, tool icons) follows both
  parts (`PixelImage`): nearest neighbor, never redrawn. At a size that is no whole number of device pixels, for example
  150 %, some pixels are one device pixel wider than others.
- All tools fit on 1280 × 800 up to 175 %; larger sizes need a larger screen, as the rest of the
  window does.
- The side panel right of the map is 340 dp wide (`SIDE_PANEL_WIDTH`), enlarged with the interface, so that the map
  keeps most of the window and the whole panel fits a window of 1920 × 1080 without scrolling. Its parts (mini map,
  messages, evaluation, the card of a running scenario) sit on cards one below the other (`SidePanelScreen`, folding state in `SidePanelState`), and
  the panel scrolls as a whole where the window is lower; the messages are a list of their own, at most 150 dp high
  with their own scroll bar (`MESSAGES_MAX_HEIGHT`). Each card starts with the same `SectionHeader`, which names it,
  is a heading for screen readers and folds it, and may hold controls or values at its end (the map groups of the
  mini map, the score of the evaluation). Whatever shows in it fits that width in every language: tables keep a label
  and a value column, and longer texts wrap. A bar towards a target draws the target as a mark and brackets the side of
  it on which the bar has to end, so that a full bar does not pass for success where less is wanted
  (`ScenarioGoalContent`).
- Parts beside the map fold away on a divider of their own (`FoldingSplit` in the compose module, `FoldingPart` in
  the client), whose arrow folds, instead of a close button, so that the player gets the room back and finds the part
  where it was. The tools keep their width (`FoldingPart.fixedSize`), because their icons are drawn for it; dragging
  their divider past half their width folds them. The arrow is a 24 dp target, wider than its divider, that reaches
  into the part and not into the map, and into the main content when the part is folded away; dragging it resizes the
  part, too.
- The main window cannot be made smaller than its parts need (`WindowLayout` in the client, capped at the usable screen);
  the status bar decides the width (`STATUS_BAR_WIDTH`, checked in every language by `StatusBarWidthTest`); a narrower
  status bar leaves out the cash flow of the last year, which the budget shows, so that no other value is cut; the progress to the next city class shows only from that width on. The segments for the light of the map give way to all
  else, as the settings have the same switches: they show from 1200 dp, plus 190 dp while the bar says that the game
  saves battery, plus 175 dp while it shows the progress (`StatusBarLightWidthTest`). In a window
  that is smaller anyway, because the screen is, first the side panel and then the graphs fold to make room, never the
  tools (`FoldingPart.fitWindow`).
- Composables apply the second part through `InterfaceScale`, which multiplies `LocalDensity`; the window already has
  the display scale, so it is not applied twice.
- "Automatic" leaves `interfaceZoom` at 1: Windows and macOS scale as the system is set up, Linux by a whole factor
  (`DisplayScaling`).
- A change takes effect after a restart: Java reads its factor once at startup, and applying only the `InterfaceScale` part
  at once would make some steps live and others not.
- On Linux Java ignores the desktop scaling except `GDK_SCALE`, so the factor is set before the first use of AWT.

## Color, contrast and motion

The colors of the interface are defined once per theme (`InterfaceColors` in the foundation) and reach the composables
through the color scheme of `MicropolisTheme`, so that a theme switched at runtime reaches them, and no translation holds
a color. The surfaces have one role each, mapped onto the Material 3 roles: the window chrome
(`surfaceContainer`), panels and dialogs (`surface`), cards and tables (`surfaceContainerLowest`), dividers
(`outlineVariant`), text (`onSurface`) and muted text (`onSurfaceVariant`); use the role, not a color of your own.
`ThemeContrastTest` (compose module) checks the contrast of the color pairs of each scheme; a new pair of colors
is added there. The colors of the map, its overlays and the tool cursor are not part of a theme. The text
is in the system font.

Style the controls through the Material 3 components and the typography of `MicropolisTheme` instead of by hand. A control that is no
Material button, or shows the focus too faintly, takes `Modifier.focusRing()`; the ring shows only while the keyboard
is used, from a key press to the next click (`KeyboardFocusIndication` in `MicropolisTheme`), so that mouse users see no
double frame. The arrow of a folding divider takes the focus and the
arrow keys resize the part. A selected state differs from the unselected one by at least 3:1 and by shape, so that it
shows in grayscale: a fill in the accent color, a check mark or a `SelectionBar` (`compose.selection`), with a test in
`ThemeContrastTest` or on the drawn pixels. A control filled with the accent color insets its fill with
`Modifier.insideFocusRing()`, because the ring of the same color would not show on it. A button that is a picture, whose frame could hide the ring, draws it outside the picture with a gap, as the tool buttons do (`ToolButton`). Scroll bars are 6 dp thin, rounded and translucent, but keep 3:1 against their track (`micropolisScrollbarStyle`, provided by `MicropolisTheme`); those of the map sit beside it. "Turn Off Shaking and Blinking" stops the motion of the map (`MapMotion`). On the map, `MapWheel` pans with two fingers and
zooms with the wheel; the setting decides where the system cannot tell them apart. Java delivers no pinch gestures,
except where the system reports them as the wheel with Control. `DragPan` drags the map with the middle button, or
with the left one while Space is held; `MapDragKey` (client) takes Space from the focused control only while the
pointer is over the map, so that it still presses buttons elsewhere. The letter keys of the original (B, R, P, T, Q held, X, Z) belong to
`ToolKeys` (client); they are additional shortcuts only, every tool stays selectable without holding a key. Tab and Enter apply
the tool while the map has the focus (a click gives it too), so Ctrl+Tab and Shift+Tab leave the map. Space stays the
drag key of the mouse and applies nothing, because it would mean two things over the map.

`MapCursor` is the tile the keyboard builds on: the arrow keys move it (with Shift by a screenful), the view follows it
and the map frames it with the tool cursor, also for the query tool and without a tool. It mirrors the
mouse through `CursorTools`, which `ToolController` implements: the apply key presses, the arrows drag and the apply key
releases again, so a line needs no key held; Esc cancels the stroke. The cursor appears in the middle of the view when
the map takes the focus, and follows the pointer while the mouse is used, so that both ways of playing agree. The mini
map takes the focus too (it shows a focus ring of its own, as it has no border) and moves the view with the same arrow
keys.

- Text contrast at least 4.5:1; large text (36 px and up at 1080p) and inactive elements 3:1; a high-contrast
  mode 7:1 (XAG 102). Over the map, measure against the least contrasting area.
- Icons, focus rings and chart lines that carry meaning: 3:1 against their surroundings (WCAG 2.2, 1.4.11).
- Never color alone: add a shape, pattern, icon or label, or let players choose the colors (XAG 103,
  APX *Distinguish This From That*).
- No more than three flashes per second; no large saturated red flashes; no high-contrast stripe patterns over
  about 20 % of the screen (XAG 118).
- Blinking, moving and shaking elements (for example the earthquake shake) need an off switch (XAG 117).
- A color grade over the map (the mood colors, `COLOR_GRADE_EFFECT`) stays within 15 % saturation and 3 % warmth, moves
  at most 0.02 saturation a second and never changes a hue. It grades the large map only: the mini map and its
  overlays are drawn without it, because their legends name exact colors, and the cursor, the preview and the chalk lie
  above it. Colors that carry meaning are told apart by shape or label as before (XAG 103).

## Input and navigation

- Everything works with the keyboard alone and with the mouse alone, without holding or pressing keys at the same
  time where avoidable (XAG 107, 112; APX *Same Controls But Different*).
- Key bindings can be changed (XAG 107, GAG basic).
- Clicks act on release, so that moving off the target cancels them (XAG 107). Map painting previews the result
  first.
- Targets are large and well spaced; no action depends on hitting a moving object (GAG; APX *Improved Precision*).
- Every action is reachable without hovering, without the right mouse button and without a keyboard shortcut as its
  only path; a shortcut or a context menu is an extra way, never the only one (touch screens and single-device
  players, [#584](https://github.com/dheid/micropolis/issues/584)).
- Information shown on hover is also available otherwise, for example by selecting the item or through a panel.
- Touch targets follow Google's [touch target guidance](https://support.google.com/accessibility/android/answer/7101858)
  (48×48 dp where a touch screen is the input); the px sizes in [Targets, spacing and icons](#targets-spacing-and-icons)
  are the desktop minimum.
- The focus is always visible, never goes off screen, and moves into a dialog when it opens; Esc leaves every
  dialog and returns the focus (XAG 112, 113).

## Sound

- No information by sound alone: every warning also appears as text or icon (XAG 103, APX *Second Channel*).
- Separate volume controls for each kind of audio as soon as there is more than one, for example music and effects
  (XAG 105).
- The effects of the modern mode, their loudness and their signals follow the [sound direction](SOUND_DIRECTION.md).
- Whatever is pressed in the interface runs through `clicking` or `toggling` (`InterfaceAudio`), so that it sounds with
  mouse and keyboard alike and one action makes one sound; hovering, the focus, typing, scrolling and sliders are
  silent.
- Music leaves room for the sound effects between 1 and 4 kHz; the limits are in the
  [music direction](MUSIC_DIRECTION.md#rules-for-game-music).
- The ambience tells nothing that is not on the map, steps back 8 dB under a warning or a disaster and 4 dB while a
  dialog is open, and is silent over a view with little in it, because silence makes a busy district stand out.

## Time, difficulty and safety nets

- The game can be paused and slowed down, and difficulty changed during play (APX *Slow It Down*; GAG).
- Disasters can be switched off (APX *House Rules*, *Bypass*).
- Autosave plus manual save; undo for building (APX *Save Early, Save Often*, *Undo Redo*).
- Destructive actions ask for confirmation, never by requiring a held key, and settings can be reset to their
  defaults (XAG 115).
- Messages that disappear can be read again (APX *Total Recall*); their duration is adjustable up to ten times the
  default or unlimited (XAG 116).
- All settings are saved (GAG basic).

## Screen readers

- Every control has an accessible name and role (in Compose: `Modifier.semantics`, `contentDescription`); icon-only tool
  buttons too.
- Core information (funds, date, population, demand, warnings, map queries) is reachable as text (XAG 106): the
  graphs describe each shown curve with its newest value and its course, and the map tells the query answer of the tile
  under the keyboard cursor while it has the focus (`ZoneAnswer.spoken`).
- A picture that is no control, and the map and the mini map, which Compose has no role of their own for, take
  `Role.Image`; the `contentDescription` carries what they show.
- Narration order: name, role, value, position.
- Compose Desktop (1.13.0) does not hand `stateDescription` to screen readers: a value or state belongs in the
  `contentDescription`. A Compose test sees the semantics, not what reaches the system; to check that, walk the
  `AccessibleContext` of the windows of the running game.

## Where information lives: the four-level model

Fagerholt and Lorentzon sort UI elements by two questions: is it part of the game world's fiction, and is it placed
in the game world's space?

|    Level     | Fiction | Spatial |                     In Micropolis                      |
|--------------|---------|---------|--------------------------------------------------------|
| Diegetic     | yes     | yes     | Traffic on roads, fire, smoke, growing buildings       |
| Spatial      | no      | yes     | Tool preview, no-power bolt, no-road sign, overlays    |
| Meta         | yes     | no      | Screen shake during an earthquake                      |
| Non-diegetic | no      | no      | Toolbar, funds, demand indicator, budget, graphs, news |

How to choose: show a condition of one place on the map (diegetic or spatial); show city-wide numbers in panels
(non-diegetic). Use meta effects sparingly, never as the only signal, and make them optional.

## Reviewing with The Gamer's Brain

Hodent builds game UX on the limits of perception, memory and attention, and on two goals.

**Usability** – ask for every UI change:

|            Pillar             |                            Question                             |
|-------------------------------|-----------------------------------------------------------------|
| Signs and feedback            | Does the player see what can be done and what just happened?    |
| Clarity                       | Is each sign readable and distinct at a glance?                 |
| Form follows function         | Does the look of an element tell what it does?                  |
| Consistency                   | Do the same things look and behave the same everywhere?         |
| Minimum workload              | What must the player remember or repeat that the game could do? |
| Error prevention and recovery | Can the mistake be prevented, or undone?                        |
| Flexibility                   | Can players adapt it: keys, size, color, speed?                 |

**Engage-ability** – motivation (goals and progress the player can see), emotion (game feel, without flashing or
forced motion) and game flow (difficulty that grows with the player; teaching by doing, when it is needed).

## Using reference galleries

Game UI Database and Interface In Game are good for comparing how city builders and strategy games solve a screen.
They show third-party work: take ideas and patterns, never copy artwork, icons, fonts, layouts in detail or text,
and do not commit screenshots to this repository (AGENTS.md section 8).

## Desktop style guides

Micropolis looks and behaves the same on every operating system. From the vendors' style guides we take one common
set of conventions for menus, keys, dialogs, layout and wording, and no platform variants. The principles of their
visual design (hierarchy, spacing, grouping) are used; their artwork, icons and fonts are not copied. The one
platform variant is the menu bar ([#941](https://github.com/dheid/micropolis/issues/941)), because every Mac program
puts its menus at the top of the screen: there it is the menu bar of macOS, with About, Settings and Quit in the
application menu, the Command key where the table below says Ctrl, and no mnemonics.

- [Apple Human Interface Guidelines](https://developer.apple.com/design/human-interface-guidelines/) (HIG),
  including [games](https://developer.apple.com/design/human-interface-guidelines/designing-for-games)
- [Microsoft Fluent 2](https://fluent2.microsoft.design/) and
  [Windows app design](https://learn.microsoft.com/en-us/windows/apps/design/)
- [GNOME Human Interface Guidelines](https://developer.gnome.org/hig/)
- [Google Material Design](https://m3.material.io/)

The Material 3 pages could not be read when this was written (they need JavaScript), so the Material numbers come
from [Google's touch target help](https://support.google.com/accessibility/android/answer/7101858) and the
[Material 2 density guide](https://m2.material.io/design/layout/applying-density.html). Check them before relying on
them.

### Keyboard shortcuts

Never give one of these keys another meaning. Shortcuts are defined in the resource bundles.

|          Command           |                Key                 |
|----------------------------|------------------------------------|
| New, open, save            | Ctrl+N, Ctrl+O, Ctrl+S             |
| Save as                    | Ctrl+Shift+S                       |
| Budget, evaluation, graphs | Ctrl+B, Ctrl+E, Ctrl+G             |
| Zone and overlay maps      | Alt+1…5, Alt+Shift+1…0, V, I, P, D |
| Music                      | Ctrl+Shift+F9                      |
| Music in the classic mode  | Ctrl+Shift+F8                      |
| Highscores                 | Ctrl+Shift+0 (no letter left)      |
| Every other item           | Ctrl+Shift+letter, see the menus   |
| Lessons after the first    | Ctrl+Shift+7…9 (no letter left)    |
| Undo, redo                 | Ctrl+Z, Ctrl+Y                     |
| Settings                   | Ctrl+,                             |
| Help                       | F1                                 |
| Pause, resume              | 0, Pause                           |
| Quit                       | Ctrl+Q                             |
| Cancel a dialog            | Esc                                |
| Close side pane            | Esc                                |

Buttons of a dialog have no shortcuts of their own (decision of #426): Tab reaches each, Enter presses the primary one and
Esc cancels, as desktop users expect.

### Menus

- Keep menu items visible and disable those that do not apply; do not hide them (HIG).
- A label ends in an ellipsis (…) only if the command needs more input before it acts: *Save City As…*, *Settings…*
  and *Budget…* (their dialogs wait for a decision), but not *About* or *Graph* (GNOME).
- A toggle shows its state with a check mark or changes its label.
- Order of the menu bar: Game, Edit (only with undo), View, Options, Disasters, Help, so Help is last and About is its last
  item. Game: files (new, load, samples, scenarios, recent), saving, Settings, Quit last; View: what the player sees
  (zoom, scaling, panels); Options: how the game plays, Difficulty first (it is rarely changed). Related items are
  grouped by separators, submenus go from least to most (Difficulty), most recent first (Recent Cities), and
  `MenuOrderTest` pins it.
- The menu bar in the window (Windows, Linux) is flat and in the text color, and underlines the mnemonic letters
  (`menu.*.key`) while Alt is held, as desktop programs do.

### Dialogs

- Prefer undo to a confirmation; do not show a dialog for information alone (HIG, GNOME). Until an action can be
  undone, the confirmation rule in AGENTS.md section 6.3 applies.
- Buttons name the action (*Save*, *Don't Save*, *Demolish*), not *Yes*, *No* or *OK*.
- Every dialog has a safe way out; Esc takes it. Enter never triggers a destructive action.
- A question to the player (`PromptSpec`) names its kind (`PromptKind`: information, question, warning, error), which
  an icon shows, and the button that destroys something, which is drawn in the error color and is never the default
  button. The question stands in bold above a muted explanation.
- Options that hold for the whole dialog (check boxes such as *Auto Budget*) stand at the start of the footer
  (`DialogButtons(footerStart = …)`), and *Cancel* then joins the other buttons.
- Button order is the same everywhere, as in the HIG: the primary action at the far right, secondary actions to its
  left, and the action that cancels, leaves or destroys (*Cancel*, *Quit*, *Don't Save*) at the far left, set apart
  by a gap so it is not hit by accident.
- Show input errors next to the field, not in a second dialog; never stack dialogs.
- At 200 % on 1280 × 800 the buttons stay in place and every other part is reachable: `DialogButtons` keeps its row
  below the content, which scrolls in a `ScrollingForm` with a scroll bar where the window is too low
  (`DialogSizeTest` checks every dialog).

### Dialog layout and visual hierarchy

Players should see at a glance what a dialog is for and what the expected next step is. These rules come from the
HIG sections on [layout](https://developer.apple.com/design/human-interface-guidelines/layout),
[buttons](https://developer.apple.com/design/human-interface-guidelines/buttons) and
[alerts](https://developer.apple.com/design/human-interface-guidelines/alerts) and apply to every window and
dialog.

**One primary action.** Every dialog that asks for a decision has exactly one primary action: the step most players
take next (*Play*, *Save*). Make it the default button: it has the focus and Enter triggers it, which `DialogButtons`
(package `compose.dialog`) does for every dialog, button order and Escape included, and make it the most prominent control, filled with the accent color of the central palette (see
[Appearance](#appearance)); its label keeps a contrast of at least 4.5:1 to that fill. All other buttons stay plain
and look alike. Navigation inside the dialog (previous or next item) is never styled like a dialog action. A
destructive primary action gets no default button (see [Dialogs](#dialogs)).

**Margins and spacing.** Use the same window margin on all four sides of every window and dialog: 16 px (two grid
units) at 100 % scaling, scaled with the UI; dialogs set their content in by 24 px and put their buttons into a
footer bar of the panel color below a divider (`DialogButtons`). A dialog that shows much at once, or opens over such a
one, is wrapped in `CompactDialog` (the highscores and the dialogs around them): 16 px margin, buttons as high as the
other controls and a lower footer, but the same text size. It leaves out what most players do not need: a menu shows its
choice without a label beside it, which a screen reader still hears (`MenuButton`), a `FoldedPart` holds the details, and
a dialog whose question is answered shows only the answer. Inside, 8 px between related controls and 16 px
between groups. These values are the tokens of `MicropolisTheme` (package `compose.theme`), so that all
dialogs share the same rhythm and a change of the design is made in one place; a composable reads them instead of
defining its own constant for a role the theme names:

|           Token           |      Value      |                          Use                          |
|---------------------------|-----------------|-------------------------------------------------------|
| `spacing.xs`              | 4 dp            | between a label and its value, an icon and its text   |
| `spacing.s`               | 8 dp            | between related controls, rows of a table             |
| `spacing.m`               | 16 dp           | window margin, between groups                         |
| `spacing.l`               | 24 dp           | between sections, the margin of a roomy dialog        |
| `spacing.apart`           | 32 dp           | the cancel slot of a dialog's button row              |
| `sizes.target`            | 24 dp           | smallest pointer target (WCAG 2.5.8), dividers        |
| `sizes.control`           | 32 dp           | height of compact controls and of menu items          |
| `sizes.smallIcon`, `icon` | 16 dp, 24 dp    | icons beside text and on their own                    |
| `sizes.divider`           | 1 dp            | the line of a divider, inside a target                |
| `sizes.focusRing`         | 2 dp            | the ring around the control that has the focus        |
| `shapes.control`          | 4 dp corners    | buttons, segmented controls, chips                    |
| `shapes.surface`          | square          | panels and bars, flat like the original               |
| `type.heading`            | title, semibold | the title of a dialog                                 |
| `type.section`            | title, semibold | the header of a section or group                      |
| `type.body`               | body            | running text                                          |
| `type.value`              | tabular figures | numbers in bars and tables                            |
| `type.label`              | label, compact  | the label of a check box, radio button or menu button |
| `type.caption`            | variant color   | hints and empty states                                |

Every spacing token is a multiple of 4 dp, those from `spacing.s` on of 8 dp (`SpacingTest`), and no type role is
smaller than 16 sp (`TypeRolesTest`). A dialog window takes the size of its content (`Dialogs` packs it, no larger
than the screen) and `DialogButtons` scrolls the content where the screen is too small, so a dialog has no fixed size;
its content takes no vertical weights, and a part that scrolls itself gets a maximum height. `DialogFitsTest` checks
every dialog at 200 % on a screen of 1280 x 800 in French. A dialog with pages (`SectionPages` in the settings) is as
tall as its tallest page, so that it does not jump when the player changes the page. The dominant
element (map preview, list, text) sets the width, and the other groups line up with its edges instead of leaving a
large empty area beside them.

**Grouping (proximity).** Controls that belong together stand close together and apart from the rest:

- A group of options gets a label above it that names the setting (*Difficulty*), so the meaning is clear before
  the options are read. Prefer a heading label and spacing to a titled box around the group, which adds visual noise.
- Controls that act on one element sit at that element: navigation for a preview goes directly below it, centered,
  or at its sides.
- The button row at the bottom contains only the dialog's own actions, in the order given under [Dialogs](#dialogs).

**Choosing controls.**

- Radio buttons for two to five mutually exclusive options: always with a group label, stacked and left-aligned
  under it, top-aligned with the content next to them – never floating vertically centered in free space.
- A segmented control (a row of adjacent buttons of which one is selected, with the group label) suits two to
  four short options next to the content they change, and takes less room than radio buttons. Use the shared
  `SegmentedChoice` (`compose.choice`): a track in a faint tint with the chosen segment raised, bold and outlined, so
  that the choice shows without color (high contrast inverts the chosen segment, `invertedChoiceGap`); it is one stop of the Tab key, and the arrow keys move the choice.
  Where its options do not fit one line, it shows them in several lines instead of cutting one off, and a row of the
  settings puts a control below its label where the longest word of the label has no room beside it.
- A list of items to choose from (scenarios, sample cities) is the shared `ChoiceList`
  under a heading, whose chosen item is tinted and bold.
- Round arrow buttons over the edges of a preview instead of wide text buttons for stepping through items (a disabled
  one keeps its outline, so it stays in view, and stays focusable); as
  icon-only controls they need a tooltip (on a disabled one, why it is disabled), a localized accessible name
  (*Previous map*, *Next map*) and the
  minimum target size ([Targets, spacing and icons](#targets-spacing-and-icons)).
- Buttons get enough padding that their label never looks squeezed: at least 16 px left and right and 8 px above
  and below at 100 % scaling; buttons in one row share the same height.

**Image wells.** A preview (map, graph, picture) sits in a calm frame: a 1 px hairline border in a neutral color,
rounded corners (about 8 px) and at most a faint shadow (`MapFrame` in `compose.choice` for maps). No lowered
bevel or other double, hard-edged 3D frames. The frame belongs to the interface around the map; the pixel art
inside keeps its classic look and is never blurred. A map scaled down below its pixel size takes the mean color of the
area each pixel covers (`PixelGrid`), because sampling single pixels turns woods, roofs and roads into noise. The mini
map does the same in the modern mode; in the classic mode it keeps the sampled pixels of the original look
(`MiniMapTileImages`).

**Worked example: the start dialog.** The welcome dialog is a list to choose from on the left and what is chosen on
the right, set apart by a vertical line. Left, each group with a heading: *New Map*, the first entry, and *Tutorial*
below it, which is selected, with *Start Tutorial* as the primary button, only at the very first start (no recent city,
*Getting Started* neither finished nor declined), so that Enter starts the lesson for a new player; *Continue
Playing*, up to five recently played cities whose files still exist (`RecentCityOffer`), each with a thumbnail, its
name, when it was saved and its date in the game, newest first and the newest selected (only if there is one); the
ways to open a city as equally wide buttons with icons; and at the bottom *Manual ↗* and *Settings…* as links side by
side, so that a new player finds help and can set language, size and theme before the first city. A click selects an
entry, a double click or Enter plays it. Right: the new map under the name of its city (`CityNames`), with its number and round arrow
buttons at its edges, and the difficulty as a segmented control, or the map of the chosen city with when it was saved,
both on the same framed card with the text below the map, so that nothing moves between them. Below the number of a
new map, a stacked bar and a legend give its shares of water, forest and land (`MapSharesLegend`): every share has a
text and a number, so that color is never the only signal, and the legend wraps instead of widening the card.
For the tutorial it lists the lessons, each with a picture of its city, its title, what it is about and, once finished, a check mark with the word; the first unfinished one is selected, and the arrow keys move within the list. The same lessons form the submenu *Help → Tutorial*, because the menu bars of all desktop systems have submenus and a lesson then starts in one step, without another window. The footer holds one primary button, *Found City
on This Map*, *Start Tutorial* or *Continue “<name>”*, for what is chosen. Opened from the game, *Cancel* sits at the far left of the footer (maintainer decision). There
is no *Quit* button: at the first start, Esc and closing the window found the city on the shown map, because quitting
there would lose the choice by accident.
The dialog is a composable (`NewCityContent`, hosted by `showNewCityDialog`); its logic is `NewCityChooser`. A map is generated off the UI thread.

### Writing

These rules hold for every player-facing text in all bundles and languages; `TextStyleTest` checks the mechanical
ones.

- English: title case for all UI elements (menus, menu items, buttons, titles, tooltips, check boxes, radio buttons,
  field labels, options and alert headings); sentence case for full sentences (messages, questions, hints). Other
  languages follow their own capitalization. No all capitals.
- Short, precise and unambiguous; no first person (*My settings*), no
  filler words, no articles in labels and menu items. In German, often nominal (*Einstellungen*).
- The tone is friendly, relaxed and a bit witty, like the original game (maintainer decision): event messages keep
  its jokes, congratulations and exclamation marks in every language, with correct spelling and grammar. Labels,
  buttons and menu items stay plain.
- Commands and buttons start with a verb or verb phrase (*Save*, *Export*, *Cancel*). Use the same word for the same
  action everywhere: *Close* for a window or pane, *Quit* for the game.
- Window and dialog titles describe their content or task and fit the question that the buttons answer.
- Headings, labels and single sentences take no final period. Write "for example", not "e.g.", and avoid other Latin
  abbreviations.
- The ellipsis is one character (…), used only if a dialog, choice or further input is needed before the action
  completes (*Save City As…*, *Settings…*), not for windows that only show something, such as *About*.
- Never build a sentence out of two controls or concatenated strings; translations need the whole sentence.
- Labels are usually a verb and at most one more word: *Play* instead of *Play This
  Map*, *Previous* and *Next* instead of *Previous Map* and *Next Map* when the context (a map preview) already says
  what they act on. The accessible name and tooltip may add the object (*Next map*) for screen readers.

### Targets, spacing and icons

- Clickable controls are at least 24×24 px at 100 % scaling (WCAG 2.2, 2.5.8), 28×28 where space allows
  (HIG). Material asks for 48×48 dp on touch screens; the touch rule in [Input and navigation](#input-and-navigation)
  links it.
- Space controls on an 8 px grid (4 px for small offsets), scaled with the UI (Material).
- One icon style for the whole toolbar, a tooltip and an accessible name for every icon-only control, and the
  shortcut in the tooltip if there is one (Fluent).

### Appearance

Keep colors in one place, so that a dark or high-contrast palette can be added without searching the code. The
palette has one accent color of our own, used only to mark the primary action of a dialog and the keyboard focus.
Vendor accent colors, translucency, elevation systems and motion systems are not used; a faint shadow around an
image well is the only shadow.
The user interface around the map may be made somewhat more attractive. Graphics and sounds of the classic mode
stay within the palette, resolution and style of the original; the modern mode has its own graphics and sounds
([GAME_DESIGN.md](GAME_DESIGN.md#rules)).

## Quality requirements from stores

So far Micropolis is published in the Snap Store and on itch.io; the Flatpak for Flathub is prepared. The rules of the other stores are a useful checklist of what players may
expect from a program. The binding list is in [Store quality rules](#store-quality-rules); this is where it comes from.

|                                                       Source                                                        |                                                           Taken over                                                            |
|---------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------|
| [Steam release review](https://partner.steamgames.com/doc/store/review_process)                                     | Starts on a clean machine, no crashes, quit from a menu, listed features work, description matches the build, no review prompts |
| [Steam Deck compatibility](https://partner.steamgames.com/doc/steamdeck/compat)                                     | 1280×800 is usable, 30 fps at default settings, only working accessibility features are declared                                |
| [Microsoft Store Policies](https://learn.microsoft.com/en-us/windows/apps/publish/store-policies)                   | Prompt start, responsiveness, exception handling, unsupported systems, input devices, clean uninstall, no setting changes       |
| [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/) (Apple)                           | Power efficiency, no auto-start, nothing running after quit, screenshots show the game in use                                   |
| Console certification (Xbox Requirements; PlayStation TRC and Nintendo Lotcheck are confidential and were not read) | Only the common subjects: stability through sleep and resume, safe saving, understandable errors                                |

Not taken over, because they only serve a store listing or other devices: controller support, age ratings,
achievements, sandboxing, store packaging and updates (except the snap and the Flatpak), mobile rules.
