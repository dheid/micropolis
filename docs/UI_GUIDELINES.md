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
set of conventions for menus, keys, dialogs and wording, and no platform variants. Their visual design is not used:
their artwork, icons and fonts are not copied.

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

Never give one of these keys another meaning. Shortcuts stay in the resource bundles.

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
- Button order is the same everywhere: confirming button first, Cancel last.
- Show input errors next to the field, not in a second dialog; never stack dialogs.

### Writing

- English: title case for menu items, buttons, titles and tooltips; sentence case for check boxes, radio buttons,
  field labels, messages and dialog text (HIG, GNOME). Other languages follow their own capitalization.
- Headings, labels and single sentences take no final period. Write "for example", not "e.g.".
- Never build a sentence out of two controls or concatenated strings; translations need the whole sentence.

### Targets, spacing and icons

- Clickable controls are at least 24×24 px at 100 % scaling (WCAG 2.2, 2.5.8), 28×28 where space allows
  (HIG). Material asks for 48×48 dp on touch screens, which Micropolis does not target.
- Space controls on an 8 px grid (4 px for small offsets), scaled with the UI (Material).
- One icon style for the whole toolbar, a tooltip and an accessible name for every icon-only control, and the
  shortcut in the tooltip if there is one (Fluent).

### Appearance

Keep colors in one place, so that a dark or high-contrast palette can be added without searching the code. Vendor
accent colors, translucency, elevation shadows and motion systems are not used.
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
