# UI and accessibility guidelines

What Micropolis takes from established game UX, accessibility and store guidelines. The binding rules are in
[AGENTS.md](../AGENTS.md) sections 6.3 to 6.6; this guide gives the background, the thresholds and the sources.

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
| [Steam Deck compatibility](https://partner.steamgames.com/doc/steamdeck/compat) and [Steam accessibility features](https://partner.steamgames.com/doc/accessibility_features) | Requirements if Micropolis is ever published on Steam                                                                                     |
| [Microsoft Store Policies](https://learn.microsoft.com/en-us/windows/apps/publish/store-policies)                                                                             | Requirements if Micropolis is ever published in the Microsoft Store                                                                       |
| Fagerholt & Lorentzon, [Beyond the HUD](https://publications.lib.chalmers.se/records/fulltext/111921.pdf) (2009)                                                              | Vocabulary for where information is shown                                                                                                 |
| Celia Hodent, *The Gamer's Brain*                                                                                                                                             | Framework for usability and engagement reviews                                                                                            |
| [Game UI Database](https://www.gameuidatabase.com), [Interface In Game](https://interfaceingame.com)                                                                          | Reference galleries, not guidelines                                                                                                       |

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

- Every control has an accessible name and role (Swing `AccessibleContext`, `JLabel.setLabelFor`); icon-only tool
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

## If Micropolis is published in a store

No store release is planned or decided. These are the points to clear first.

**Steam and Steam Deck**

- Verified requires full access with a controller in the default configuration, on-screen prompts matching the
  active input, and controller text entry. Micropolis is mouse and keyboard only today.
- Default settings reach 30 fps at 800p; 1280×800 or 1280×720 is supported.
- On-screen text is never smaller than 9 px high at 1280×800 (12 px recommended).
- No compatibility warnings; any launcher is fully controller-navigable.
- Declare only accessibility features that really work.

**Microsoft Store (and PC Game Pass)**

- The listing names required and supported input devices (10.1.1); age rating from Partner Center (11.11.1).
- A privacy policy is mandatory for Win32 products (10.5.1).
- Supported package type, updates only through the Store (10.2.5), clean uninstall (10.2.7).
- Start promptly, stay responsive, shut down cleanly, handle exceptions; tell the player if the system is
  unsupported (10.4).
- Xbox Requirements (XR) are console certification rules and do not apply to this PC-only Java game. Game Pass
  inclusion is a business agreement with its own requirements that we have not reviewed.

Both stores: the GPL with its additional terms must be compatible with the distribution terms, and the listing must
not use the original commercial title or its trademarks.
