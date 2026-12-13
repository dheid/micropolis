# UI and accessibility guidelines

What Micropolis takes from established game UX, accessibility and store quality guidelines. The binding rules are in
[AGENTS.md](../AGENTS.md) sections 6.3 to 6.7; this guide gives the background, the thresholds and the sources.

Micropolis is an offline desktop game for mouse and keyboard. Parts of a guide that only concern consoles, touch,
online play, voice chat, subtitled dialogue or purchases are left out. Nothing here claims certification or
compliance. Guidelines change, so check the source before relying on a number.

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

## Color, contrast and motion

- Text contrast at least 4.5:1; large text (36 px and up at 1080p) and inactive elements 3:1; a high-contrast
  mode 7:1 (XAG 102). Over the map, measure against the least contrasting area.
- Icons, focus rings and chart lines that carry meaning: 3:1 against their surroundings (WCAG 2.2, 1.4.11).
- Never color alone: add a shape, pattern, icon or label, or let players choose the colors (XAG 103,
  APX *Distinguish This From That*).
- No more than three flashes per second; no large saturated red flashes; no high-contrast stripe patterns over
  about 20 % of the screen (XAG 118).
- Blinking, moving and shaking elements (for example the earthquake shake) need an off switch (XAG 117).

## Input and navigation

- Everything works with the keyboard alone and with the mouse alone, without holding or pressing keys at the same
  time where avoidable (XAG 107, 112; APX *Same Controls But Different*).
- Key bindings can be changed (XAG 107, GAG basic).
- Clicks act on release, so that moving off the target cancels them (XAG 107). Map painting previews the result
  first.
- Targets are large and well spaced; no action depends on hitting a moving object (GAG; APX *Improved Precision*).
- The focus is always visible, never goes off screen, and moves into a dialog when it opens; Esc leaves every
  dialog and returns the focus (XAG 112, 113).

## Sound

- No information by sound alone: every warning also appears as text or icon (XAG 103, APX *Second Channel*).
- Separate volume controls for each kind of audio as soon as there is more than one, for example music and effects
  (XAG 105).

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

- Every control has an accessible name and role (in Swing: `AccessibleContext`, `JLabel.setLabelFor`); icon-only tool
  buttons too.
- Core information (funds, date, population, demand, warnings, map queries) is reachable as text (XAG 106).
- Narration order: name, role, value, position.

## Where information lives: the four-level model

Fagerholt and Lorentzon sort UI elements by two questions: is it part of the game world's fiction, and is it placed
in the game world's space?

|    Level     | Fiction | Spatial |                     In Micropolis                      |
|--------------|---------|---------|--------------------------------------------------------|
| Diegetic     | yes     | yes     | Traffic on roads, fire, smoke, growing buildings       |
| Spatial      | no      | yes     | Tool preview, unpowered-zone bolt, map overlays        |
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
visual design (hierarchy, spacing, grouping) are used; their artwork, icons and fonts are not copied.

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

Never give one of these keys another meaning. Shortcuts are defined in the resource bundles (the additional zoom keys
in `MainWindow` are still hard-coded).

|     Command     |          Key           |
|-----------------|------------------------|
| New, open, save | Ctrl+N, Ctrl+O, Ctrl+S |
| Save as         | Ctrl+Shift+S           |
| Undo, redo      | Ctrl+Z, Ctrl+Y         |
| Settings        | Ctrl+,                 |
| Help            | F1                     |
| Quit            | Ctrl+Q                 |
| Cancel a dialog | Esc                    |

### Menus

- Keep menu items visible and disable those that do not apply; do not hide them (HIG).
- A label ends in an ellipsis (…) only if the command needs more input before it acts: *Save City As…*, but not
  *About* or *Settings* (GNOME).
- A toggle shows its state with a check mark or changes its label.

### Dialogs

- Prefer undo to a confirmation; do not show a dialog for information alone (HIG, GNOME). Until an action can be
  undone, the confirmation rule in AGENTS.md section 6.3 applies.
- Buttons name the action (*Save*, *Don't Save*, *Demolish*), not *Yes*, *No* or *OK*.
- Every dialog has a safe way out; Esc takes it. Enter never triggers a destructive action.
- Button order is the same everywhere, as in the HIG: the primary action at the far right, secondary actions to its
  left, and the action that cancels, leaves or destroys (*Cancel*, *Quit*, *Don't Save*) at the far left, set apart
  by a gap so it is not hit by accident.
- Show input errors next to the field, not in a second dialog; never stack dialogs.

### Dialog layout and visual hierarchy

Players should see at a glance what a dialog is for and what the expected next step is. These rules come from the
HIG sections on [layout](https://developer.apple.com/design/human-interface-guidelines/layout),
[buttons](https://developer.apple.com/design/human-interface-guidelines/buttons) and
[alerts](https://developer.apple.com/design/human-interface-guidelines/alerts) and apply to every Swing window and
dialog.

**One primary action.** Every dialog that asks for a decision has exactly one primary action: the step most players
take next (*Play*, *Save*). Make it the default button (`getRootPane().setDefaultButton(…)`), so that Enter triggers
it, and make it the most prominent control, filled with the accent color of the central palette (see
[Appearance](#appearance)); its label keeps a contrast of at least 4.5:1 to that fill. All other buttons stay plain
and look alike. Navigation inside the dialog (previous or next item) is never styled like a dialog action. A
destructive primary action gets no default button (see [Dialogs](#dialogs)).

**Margins and spacing.** Use the same window margin on all four sides of every window and dialog: 16 px (two grid
units) at 100 % scaling, scaled with the UI. Inside, 8 px between related controls, 16 px between groups and 24 px
above the button row. Keep these values as named constants in one place of the `gui` package instead of literals
in each panel, so that all dialogs share the same rhythm. Size the window from its content (`pack()`); the dominant
element (map preview, list, text) sets the width, and the other groups line up with its edges instead of leaving a
large empty area beside them.

**Grouping (proximity).** Controls that belong together stand close together and apart from the rest:

- A group of options gets a label above it that names the setting (*Difficulty*), so the meaning is clear before
  the options are read. Prefer a heading label and spacing to an etched `TitledBorder` box, which adds visual noise.
- Controls that act on one element sit at that element: navigation for a preview goes directly below it, centered,
  or at its sides.
- The button row at the bottom contains only the dialog's own actions, in the order given under [Dialogs](#dialogs).

**Choosing controls.**

- Radio buttons for two to five mutually exclusive options: always with a group label, stacked and left-aligned
  under it, top-aligned with the content next to them – never floating vertically centered in free space.
- A segmented control (a row of adjacent `JToggleButton`s in one `ButtonGroup`, with the group label) suits two to
  five short options next to the content they change, and takes less room than radio buttons. Every segment stays
  reachable by keyboard and has a mnemonic or arrow-key navigation.
- Compact arrow buttons (‹ and ›) instead of wide text buttons for stepping through items next to a preview; as
  icon-only controls they need a tooltip and a localized accessible name (*Previous map*, *Next map*) and the
  minimum target size ([Targets, spacing and icons](#targets-spacing-and-icons)).
- Buttons get enough padding that their label never looks squeezed: at least 16 px left and right and 8 px above
  and below at 100 % scaling; buttons in one row share the same height.

**Image wells.** A preview (map, graph, picture) sits in a calm frame: a 1 px hairline border in a neutral color,
slightly rounded corners (about 4 px) and at most a faint shadow, drawn by one shared `Border` of ours. No lowered
bevel or other double, hard-edged 3D frames. The frame belongs to the interface around the map; the pixel art
inside keeps its classic look and is never smoothed.

**Worked example: the start dialog.** The welcome dialog showed a map preview with *Previous Map* and *Next Map*
below it, three difficulty radio buttons floating in the middle of a wide empty area at the right, and *Quit*,
*Play This Map* and *Load City…* at the bottom, all buttons looking the same. Following the rules above it becomes:
one window margin all around; the preview in a hairline frame with compact ‹ › buttons centered below it; a
*Difficulty* label with the options left-aligned under it, top-aligned with the preview (or a segmented control
directly above or below the preview); and the button row *Quit* at the far left, then *Load City…*, then the
accent-colored default button *Play* at the far right.

### Writing

- English: title case for menu items, buttons, titles and tooltips; sentence case for check boxes, radio buttons,
  field labels, messages and dialog text (HIG, GNOME). Other languages follow their own capitalization.
- Headings, labels and single sentences take no final period. Write "for example", not "e.g.".
- Never build a sentence out of two controls or concatenated strings; translations need the whole sentence.
- Labels are short and action-oriented, usually a verb and at most one more word: *Play* instead of *Play This
  Map*, *Previous* and *Next* instead of *Previous Map* and *Next Map* when the context (a map preview) already says
  what they act on. The accessible name and tooltip may add the object (*Next map*) for screen readers.

### Targets, spacing and icons

- Clickable controls are at least 24×24 px at 100 % scaling (WCAG 2.2, 2.5.8), 28×28 where space allows
  (HIG). Material asks for 48×48 dp on touch screens, which Micropolis does not target.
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
([GAME_DESIGN.md](GAME_DESIGN.md#three-principles-first)).

## Quality requirements from stores

Micropolis will not be published in any store. The store rules are still a useful checklist of what players may
expect from a program. The binding list is in AGENTS.md section 6.6; this is where it comes from.

|                                                       Source                                                        |                                                           Taken over                                                            |
|---------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------|
| [Steam release review](https://partner.steamgames.com/doc/store/review_process)                                     | Starts on a clean machine, no crashes, quit from a menu, listed features work, description matches the build, no review prompts |
| [Steam Deck compatibility](https://partner.steamgames.com/doc/steamdeck/compat)                                     | 1280×800 is usable, 30 fps at default settings, only working accessibility features are declared                                |
| [Microsoft Store Policies](https://learn.microsoft.com/en-us/windows/apps/publish/store-policies)                   | Prompt start, responsiveness, exception handling, unsupported systems, input devices, clean uninstall, no setting changes       |
| [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/) (Apple)                           | Power efficiency, no auto-start, nothing running after quit, screenshots show the game in use                                   |
| Console certification (Xbox Requirements; PlayStation TRC and Nintendo Lotcheck are confidential and were not read) | Only the common subjects: stability through sleep and resume, safe saving, understandable errors                                |

Not taken over, because they only serve a store listing or other devices: controller support, age ratings,
achievements, sandboxing, store packaging and updates, mobile rules.
