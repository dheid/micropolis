<img src="packaging/icons/micropolis.svg" alt="Micropolis logo" width="96" height="96">

# Micropolis

**Build a city. Keep the lights on. Survive the monster.**

<picture>
<source media="(prefers-reduced-motion: reduce)" srcset="docs/images/banner-still.webp">
<img src="docs/images/banner.webp" alt="A city at night seen from above: lit windows, cars on winding roads and a train on its way through the shopping streets" width="960">
</picture>

Micropolis is a free, actively maintained city simulation for Windows, macOS and Linux, based on the GPL release
of the classic city-building game of 1989 ([how it compares with other versions](https://micropolis.daniel-heid.de/versions/)). Zone land, lay roads and
power lines, balance the budget – and hope the taxpayers forgive you for the nuclear plant next to
the suburbs. Fire, flood, earthquake, tornado and a very large lizard are all part of the service.

**[⬇️ Download](#-play)** · **[🎬 Watch the trailer](https://youtu.be/RXcokwQtdDw)** · [📖 Player manual](https://micropolis.daniel-heid.de/manual/) · [🌐 Homepage](https://micropolis.daniel-heid.de) · [💬 Discussions](https://github.com/dheid/micropolis/discussions)

[![Latest release](https://img.shields.io/github/v/release/dheid/micropolis?sort=semver)](https://github.com/dheid/micropolis/releases/latest)
[![Snap Store](https://img.shields.io/snapcraft/v/micropolis-java/latest/stable?label=Snap%20Store)](https://snapcraft.io/micropolis-java)
[![License: GPL v3](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)

⭐ **Do you like the game? Give it a star at the top of this page.** Stars help other players find it, and some package
managers only accept projects that have enough of them.

## ✨ Features

- **Build the city:** zone residential, commercial and industrial land, then lay roads, rails, power lines and
  parks, with the original tools and their costs.
- **Keep it running:** power, water and traffic decide what grows; the evaluation tells you what the citizens
  complain about and, in the modern mode, how each problem changed since last year and what else costs the
  city score the most. In both modes you can choose up to three measures of your own (population, crime,
  traffic, land value, pollution or funds) that it shows first, with their trend since last year.
- **Manage the budget:** set the tax rates and the funding of police, fire, roads and other services.
- **Read the city:** overlays such as population density, a zone filter that shows only the zones whose values lie in
  ranges you choose, and graphs of the history of the city.
- **Look back:** the chronicle lists the important moments of your city with their date, from the founding to
  population milestones, disasters, solved problems and, in the modern mode, changes of the tax rate.
- **Set yourself a goal:** in the modern mode choose none, one or several of five goals for free play, such as ten years with
  a balanced budget, and follow them in the side panel; they have no deadline and change no rule.
- **Survive disasters:** fire, flood, earthquake, tornado and a monster, with a few secrets to find.
- **Start anywhere:** 24 sample cities, seven scenarios of the original plus Berlin, and your own saves.
- **Stay safe:** autosave every 5 minutes, with the last three autosaves kept and restorable, and time travel
  back to a new year or to just before a disaster.
- **Light it up:** the modern mode, on from the start, adds night and dusk light, shadows, water, smoke, fireworks and other map
  effects (see [below](#-the-modern-mode)), each with a switch of its own.
- **Speak your language:** ten languages, and the menus can be reached by keyboard; the settings add a larger interface.

![Happy Isle, a city of towers, power plants and fire stations, seen in the main window](docs/images/screenshot-happy-isle.png)

## 🌆 The modern mode

New cities start in the modern mode, where the city comes alive: night with street lamps and lights mirrored in the water,
the warm light of dusk, shimmering water and surf, fires that glow, smoke, fireworks and more –
[more than forty effects](https://micropolis.daniel-heid.de/manual/modern-mode/), each with a switch of its own. The classic
mode with the look and the rules of the original is one setting away. The modern mode also builds what the original does not have, starting with a
small wind power plant, a solar power plant, a museum, an open-air stage, a large park, a train station, a city hall (query it to open the city evaluation), wide roads and five free landmarks, one for each city class from town to megalopolis.
Every tool sounds like what it builds, steel on a sleeper for rails or a small tree set into earth for a park, and new
explosions, horns and a monster that yawns replace the old sounds. News, wishes, warnings and emergencies are variations of one
melody, each disaster has an entrance of its own, and a till counts the coins of the closed year. A population milestone and
the end of a scenario get a short piece of music of their own, for which the music of the city steps back. What happens at a place comes from there: from the left or the right, and duller and quieter from beyond the edge of
the view.

| ![A harbor city at night: lit gas tanks and factories along the quay, and the water with the reflections of their lights](website/src/screenshots/showcase-harbor-night.webp) | ![Apartment blocks, houses and parks in the warm light of dusk, with cars on winding roads beside a railway](website/src/screenshots/showcase-dusk.webp) |
|:-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------:|:--------------------------------------------------------------------------------------------------------------------------------------------------------:|
|                                                    *Night: lit windows, street lamps and the harbor mirrored in the water*                                                    |                                                 *Dusk: warm light over homes, gardens and busy streets*                                                  |
|                       ![A burning block among homes and roads with a warm glow and sparks around the flames](website/src/screenshots/effect-fire.webp)                        |                    ![A whole city seen from far away with a thin haze and a few clouds](website/src/screenshots/effect-far-out.webp)                     |
|                                                                     *A fire that glows and throws sparks*                                                                     |                                                     *Zoomed far out: haze and clouds over the city*                                                      |

And in motion (or all of it in the [trailer of 55 seconds](https://youtu.be/RXcokwQtdDw)):

| ![Water shimmering in a river with surf at its banks](website/src/clips/water.webp) | ![A burning block whose flames light up the houses around it](website/src/clips/fire.webp) |
|:-----------------------------------------------------------------------------------:|:------------------------------------------------------------------------------------------:|
|                             *Shimmering water and surf*                             |                               *A fire that lights the night*                               |
|            ![A forest with swaying trees](website/src/clips/nature.webp)            |    ![Factories with smoke rising from their chimneys](website/src/clips/industry.webp)     |
|                             *Swaying trees and clouds*                              |                                   *Smoke over industry*                                    |

And if you like an aim, choose goals for your city:

![The dialog with the five goals, three of them checked, and the card in the side panel with the progress of each](docs/images/goals.png)

## 🎮 Play

Grab the file for your system from the **[latest release](https://github.com/dheid/micropolis/releases/latest)**, or from the
[homepage](https://micropolis.daniel-heid.de), which links the same files.
You do **not** need to install Java – the installers bring their own.

|        System         |                                      Download                                      |
|-----------------------|------------------------------------------------------------------------------------|
| Windows               | `Micropolis-<version>.msi`, or the portable `…-windows-portable.zip`               |
| macOS (Apple Silicon) | `Micropolis-<version>.dmg`, the portable `…-macos-portable.zip`, or `brew` (below) |
| Debian / Ubuntu       | `micropolis-java_<version>_amd64.deb`, or install it with `apt` or `snap` (below)  |
| Fedora / openSUSE     | `micropolis-<version>-1.x86_64.rpm`                                                |
| Any other Linux       | `Micropolis-<version>-x86_64.AppImage` (below), or `…-linux-portable.tar.gz`       |
| Java fans             | `micropolis-<version>.jar` with Java 25+: `java -jar micropolis-<version>.jar`     |

**System requirements:** a 64-bit computer with a graphical desktop, a screen of at least 1280 × 800 pixels, and about
1 GB of free memory (right after the start the game takes about 250 MB; its heap is capped at 1 GB). The installers are
tested in CI on Windows Server, macOS and Ubuntu 24.04; they run on Windows 10 or newer, macOS 14 or newer on Apple
Silicon and Linux with glibc 2.39 or newer, the systems the bundled Java 25 supports. The plain JAR needs Java 25 or
newer. The game needs a display and does not start without one.

**Silent install on Windows:** `msiexec /i Micropolis.msi /qn` installs for the current user without dialogs. Scripts and
installers that always want the newest version download it from
<https://github.com/dheid/micropolis/releases/latest/download/Micropolis.msi>, a copy of `Micropolis-<version>.msi`
that releases after 2.6.1 carry.

**Install with apt** (Ubuntu 24.04, Debian 13 or newer), so that `apt upgrade` brings each new release:

```bash
sudo wget -qO /etc/apt/keyrings/micropolis.asc https://micropolis.daniel-heid.de/apt/micropolis.asc
sudo wget -qO /etc/apt/sources.list.d/micropolis.sources https://micropolis.daniel-heid.de/apt/micropolis.sources
sudo apt update && sudo apt install micropolis-java
```

The package is called `micropolis-java`, because Ubuntu already ships the C version of the game as `micropolis`; both can
be installed side by side. It replaces a `micropolis` package of version 2.5 or older downloaded from this project.

**Install from the Snap Store** (Ubuntu App Center): search for *Micropolis* in the App Center, open
[snapcraft.io/micropolis-java](https://snapcraft.io/micropolis-java), or run

```bash
sudo snap install micropolis-java
```

The snap updates itself with each release. It keeps its settings and autosaves in `~/snap/micropolis-java`, and it can
open and save cities anywhere in your home folder except in hidden folders. For cities on USB sticks and other drives,
allow it once: `sudo snap connect micropolis-java:removable-media`. Each release also carries the `.snap` file, which
`sudo snap install --dangerous micropolis-java_<version>_amd64.snap` installs without the store (and without updates).

**AppImage** (any 64-bit Linux, no installation): make the downloaded file executable and start it.

```bash
chmod +x Micropolis-*-x86_64.AppImage
./Micropolis-*-x86_64.AppImage
```

[AppImageUpdate](https://github.com/AppImageCommunity/AppImageUpdate) and tools built on it update it to the newest
release. The portable archive is started with `Micropolis/bin/Micropolis`. The AppImage is also listed on [AppImageHub](https://appimage.github.io/Micropolis/).

**Install with Homebrew** (macOS on Apple Silicon, Linux), so that `brew upgrade` brings each new release:

```bash
brew install dheid/micropolis/micropolis-java
micropolis-java
```

Homebrew builds the game from its source in about a minute and installs Java 25 with it; the command `micropolis-java`
starts it, but there is no app in the Applications folder, which only the `.dmg` brings. The formula lives in the
project's own [tap](https://github.com/dheid/homebrew-micropolis) until Homebrew accepts it into its main repository.

On Linux, GNOME takes the icon in the dock from the menu entry of an installed package, so the game shows a generic
gear there when it is started from the JAR or the portable archive without the `.deb`, the `.rpm` or the snap installed. The same goes for the
AppImage, unless a tool such as AppImageLauncher added it to the menu.

Micropolis is played with mouse and keyboard; as in the original, the funds open the budget and the demand gauge the
evaluation. It works offline. Only what you send or switch on leaves your computer: a problem report that you read and send yourself,
**Help → Check for Updates** (a request to GitHub that sends nothing but the name of the game), and the online highscore lists, which are off until you switch them on ([privacy](https://micropolis.daniel-heid.de/privacy/)). The
game asks once whether it may also look for a newer version when it starts (**Settings → Check for Updates at Start**,
off until you allow it): at most one request a day, in the background, with the same content; GitHub sees your internet
address. A newer version is announced once in the side panel with a button to its page, and offline stays silent. Curious mayors may stumble over
secrets; once you have found one, the Help menu counts how many are still hidden.

The map takes most of the window. The menu bar sits at the top of the window, with the mnemonic letters underlined while Alt is held; on macOS it is the
menu bar at the top of the screen, with About, Settings and Quit in the Micropolis menu. One row below it shows the name of the city with its
category and game level, the date, the funds, their change in the last year (**Last Year**), the population, the demand and the speed; the
tools are on the left. On the right, the side panel holds the mini map, the messages, the evaluation, the goal of a running scenario or the goals you chose (in the modern mode) and the chronicle on cards, one below the other, and
scrolls as a whole when the window is too low for them. A notification appears as a card over the top right corner of the map
until it is closed; its **Show** button leads to the place or the overlay it is about, as does a click or Enter on a message with a pin. The header of each card folds it away and back. The graphs of the history of the city wait
folded below the map. The arrow on a divider folds the tools, the side panel or the
graphs away and back, and dragging it resizes them, except the tools, which keep their width; F8 reaches the dividers
with the keyboard. The window cannot be made smaller than these parts need; on a screen too small for them the side
panel and the graphs fold away by themselves. The demand indicator unfolds the evaluation; in the modern mode it also
tells for each kind of zone what holds its demand back and what to do, or that it is recovering, under the pointer, with
the keyboard focus or after a click (Esc closes it). A click on the funds opens the budget. Esc closes the
notification. In the modern mode, the notification of a fire, flood, tornado, earthquake, monster or meltdown also says
why it happens and what you can do about it.

**Heads-up for the first start:** the installers are not code-signed (yet). Windows SmartScreen
("More info" → "Run anyway") and macOS Gatekeeper (right-click the app → "Open") will ask you once
whether you really trust us. The code is open, so you can also build it yourself – see below.
To check a download, see [verifying a download](SECURITY.md#verifying-a-download). How we plan to
sign the Windows files is described in the [code signing policy](#-code-signing-policy).

The game speaks English, German, Spanish, French, Brazilian Portuguese, Swedish, Japanese, Simplified Chinese, Hindi
and Bengali and picks the language of your system.
Missing yours? [Translating is easy](docs/TRANSLATING.md).

While the city changes, the game saves it automatically every 5 minutes and keeps the last three of these
autosaves in `.micropolis/autosave` in your home folder; **Game → Restore Autosave…** brings one back, with its moments for time travel. Saving never
damages the previous file, even if it fails half way. Autosave can be switched off in the settings. The installed game
also keeps `.micropolis/micropolis.jsa` (about 47 MB), the classes the first run loaded, so that later starts need a third
less CPU time; deleting it only makes the next start write it again.

While you play, the game remembers the city at each new year and just before each disaster. **Game → Time Travel…**
shows these moments with their maps and compares date, population and funds with today; you can go back to one and try
another decision. The timeline you leave is kept, up to three timelines of 20 years each; **Discard Timeline…**
forgets one you are not playing. When you save, the moments go
into a file of their own next to the city (`town.cty.history` for `town.cty`), which you may delete at any time; one
this version cannot read is kept as `town.cty.history.unreadable`. Time travel
can be switched off in the settings, under Comfort and Access.

**Game → Highscores…** (Ctrl+Shift+0) shows your best results by category, game mode, difficulty and whether aids were
used, and marks those of the city you are playing. The list is kept on your computer and works offline. A city founded
before the highscores existed, or by an earlier version of the game, enters no list. **How is this counted?** above the
list explains the points, the categories and the aids. Below the list the marked result shows its city at that time,
the aids used and a chart of its points by year against the best of the list; **Remove From the List…** takes a result
off after a question (it is in the menu **More** once the result is published). Opening an older save of a city, one with fewer years than the city had when the game last saved
it, counts as going back in time, an aid like time travel; restoring the last autosave after a crash does not.

A result that is the first of its list or your new best opens a notice with the points or the time, how far that is from
your best city before, and the next mark; its button opens the list at this board. Every result also writes a line into
the messages, the only sign while notices are switched off or for a result that is no record. A lost scenario is not
entered; the window that asks for the next city says what you reached.

In the modern mode the evaluation compares the city you play with your best one: how many points you are ahead or behind
at the same age. The best one is the city that reached the most points; once your city is older than that one ever got,
the comparison disappears. At the end of every five years a line in the messages says when the points gained in them beat those of
your other cities. Both count cities with the same start, mode, difficulty and use of aids, and **Compare With My Best
City** in the settings switches them off.

**Challenge a Friend**, below the story of a result in the highscores, copies a short message with the result and a code;
send it to a friend yourself, the game sends nothing. **Enter a Challenge Code…** in the start window takes the code, or
the whole message, and shows the same map with its difficulty, mode, category and the result to beat. While you play in
the modern mode, the evaluation shows what is still missing to the target instead of the comparison with your best city
(**Compare With My Best City** switches it off too), and a notice tells you once when you reach it. Results with aids
and results of scenarios or of the map of the week cannot be passed on.

**Online lists** of all players are off until you switch them on, and a result is published only when you press **Publish…** for it. What is sent, who sees it and how to remove a result is on the [privacy page](https://micropolis.daniel-heid.de/privacy/).

**Map of the Week** in the start window shows the same new map to everybody for one week, with a fixed difficulty and in
the modern mode; your points after ten years enter the list of that week, and the window shows your best result on it
without aids. It needs no network, because the map follows from the date.

**Sample Cities…** in the Game menu and in the start window opens one of 24 cities, 23 of the original and Berlin, such as
Kowloon or Happy Isle, with a preview of its map. Saving such a city asks for a new name, so the shipped one stays as
it is.

### Scenarios

**Scenarios…** in the Game menu and in the start window starts one of eight scenarios, seven of the original plus Berlin: a city in
trouble, often a disaster on its way, and a deadline by which you have to have solved the problem. At the deadline the
city is judged by the rule of the original and you win or are voted out of office; a scenario can be saved and
continued like any other city. The original announces nothing when a scenario starts (the briefing is in the list); switch on **Show Scenario Goal** in the Options menu to have the message pane name the scenario and its goal. A card in the side panel shows the goal, the value of today against the target and the time left until the verdict: in the modern mode always, in the classic mode only while **Show Scenario Goal** is on.

|     Scenario      | Year |                   Problem                    | Deadline |
|-------------------|------|----------------------------------------------|----------|
| Dullsville, USA   | 1900 | A town that bores its residents              | 30 years |
| San Francisco, CA | 1906 | An earthquake and the fires after it         | 5 years  |
| Bern, Switzerland | 1965 | Streets that get more congested every day    | 10 years |
| Tokyo, Japan      | 1957 | A monster drawn to the industrial pollution  | 5 years  |
| Detroit, MI       | 1972 | Recession, falling land values and crime     | 10 years |
| Boston, MA        | 2010 | A nuclear meltdown in the middle of the city | 5 years  |
| Rio de Janeiro    | 2047 | A coast flooded by the rising sea            | 10 years |
| Berlin            | 1990 | Two cities to reunite after the Wall         | 5 years  |

The Hamburg scenario of 1944, the eighth of the original, is deliberately left out.

The usual shortcuts work: Ctrl+N, Ctrl+O and Ctrl+S for a new city, loading and saving, Ctrl+Shift+S to save under
another name, Ctrl+, for the settings, F1 for the manual on the website (also in the Help menu) and Ctrl+Q to quit. Every other menu item shows its shortcut beside it, mostly Ctrl+Shift and a letter. The View menu shows the maps of the small map (Alt+1 to Alt+5 the zones, Alt+Shift+1 to Alt+Shift+0 the overlays, and in the modern mode Alt+Shift+V for the change of the land value, Alt+Shift+I for the change of the crime rate, Alt+Shift+P for the change of the pollution and Alt+Shift+D for the districts), opens the budget (Ctrl+B) and shows or folds the evaluation (Ctrl+E), the graphs (Ctrl+G), the tools (Ctrl+Shift+T) and the side panel (Ctrl+Shift+Y). Elsewhere, for example Ctrl+Shift+B for Auto Budget, Ctrl+Shift+M for the sound, Ctrl+Shift+F9 for the music, Ctrl+Shift+F8 for the music in the classic mode, Ctrl+1 to Ctrl+0 for the recent cities, Ctrl+Shift+1 to 3 for the difficulty and Ctrl+Shift+F1 to F7 for the disasters (each still asks first). The speed buttons at the right end of the status bar change the pace with one click;
the button of the speed in effect stays pressed. The digits choose the speed too, on the number pad as well: 1 Super Slow, 2 Slow, 3 Normal,
4 Fast and 5 Super Fast; 0, the Pause key or the pause button pauses and resumes the game. While its window
is minimized, another application is in front or the screen is locked, the game waits with the pause button pressed (on
Linux the lock is noticed with GNOME and KDE, but not by the snap); this can be switched off in the settings.

On a notebook the game saves battery by default while the device runs on its battery or its power saver mode is on:
**Settings → Comfort and Access → Battery Saver** has the choices *Off*, *On Battery* (the default) and *Always*. While
it is active, the game draws 20 instead of 40 frames a second at Fast and Super Fast (the city advances as fast as
before), shows the lightning bolt of zones without power steadily instead of blinking, draws the zoomed map without
smoothing, and waits in the background even if **Pause in the Background and When Minimized** is off. The status bar
says "Battery Saver" while it is active; the stored choices for smooth scaling and for the pause stay as they were.

**Settings → Display → Progress to the Next City Class** (off by default) adds to the status bar how many residents are
missing to the next class, for example "To Metropolis: 4,200 more", with a thin bar; the tooltip says it as a sentence.
The class of the city changes only at the yearly evaluation, so the bar says "reached" until then. A narrow window leaves
it out.

In the modern mode the status bar shows an arrow beside the date for the way the wind blows, while the rule that lets the
wind carry pollution or the one that lets it spread fire is on. A wide window says it in words too, for example "Wind to
the East"; otherwise the tooltip of the arrow and screen readers do.

Three segments left of the speeds in the status bar choose the light of the map: the light of the time of day, always day
or always night. They are the same switches as in **Settings → Modern Mode Effects**, work only in the modern mode and
are left out in a narrow window.

In the modern mode the overlay **Land Value Change** of the mini map shows where the land value rose (blue) and where
it fell (orange with diagonal lines) since the start of the year, in a stronger color for a larger change. The maps
**Crime Change** and **Pollution Change** show the same for the crime rate and the pollution, with the colors the
other way round: where they fell is blue, and where they rose is orange with diagonal lines, because a rise is bad
there. The game does not save the start of the year, so after a city is started or loaded the maps are known from the
next new year on.

In the modern mode the overlays **Power Grid** and **Traffic Density** of the mini map put a white cross in a dark
outline on the up to twenty power lines and roads whose loss would cut the most zones off from the power plants or from
the rest of the roads, so that you can lay a second line or road in time. Only those that cut off three or more zones
count. The crosses follow what you build at most once a month of the city, so they stand still while the game is paused.

The map **Districts** of the modern mode shows the areas that water and rail lines divide the city into, each in a shade
of its own with a dark border. It follows what you build at most once a month of the city, so it stands still while the
game is paused.

**Settings → Display → Vehicles on the Mini Map** (on by default) marks trains,
ships, airplanes, helicopters, the monster and tornadoes on the mini map, each with a shape of its own; disasters are
red as well. A legend below the map names the marks.

As in the original, holding a letter takes up a tool until you let go: B bulldozer, R road, P power line, T rail and
Q query. X and Z step to the next and previous tool, and Esc also silences all sounds. Hold Ctrl while dragging the park
tool to plant a straight line. Hold Shift while clicking or dragging to bulldoze with
any tool; the selected tool stays selected. The bulldozer clears a whole zone or building from any of its tiles, not only from
its center. Before it bulldozes a large building the game asks; in the modern mode the question names how many zones
would lose their power.

With the chalk you write notes and plans over the map, as in the original, and the eraser takes away each line it
touches. Both are free, change nothing in the city and are chosen in the palette or the pie menu; on the keyboard,
Enter puts them down, the arrows draw and Enter lifts them (Esc drops the line). **View → Chalk Overlay** hides the
chalk without losing it. It is not saved: a new or loaded city starts without any.

**View → Photo Mode** (F12) hides the menus, tool bar and panels and keeps the map and a small bar. Frame the view
with the mouse wheel, the scroll bars or the arrow keys, choose the current view or the whole map, a size of 1, 2 or 4
times the classic tile size and whether the chalk is in the picture, and press **Save Picture** for a PNG file with all
effects that are switched on, without cursor and tool preview. With **Caption** the picture gets a band below the map
that names the city, the year, the population and the city class, such as “Springfield · 1994 · 23,400 people · City”.
The game stands still while the mode is on; Esc leaves it.

On the first start the welcome dialog stands in front of a living city: Berlin in the modern look, dimmed, slowly
drifting, with the map effects you switched on. It is a still picture with reduced motion, with the Battery Saver
active and without a GPU, and it goes when the dialog closes.

**Tutorial:** four lessons of about ten minutes each, in the modern mode: *Getting Started* (power, homes, shops and
industry on a fresh map) and, each in a town of its own, *Money* (taxes, budget, funds and a loan), *Safety* (crime and
fire) and *Pollution and Traffic*. At the very first start the welcome dialog has *Tutorial* and *Getting Started*
selected, so that Enter starts it; *Found City on This Map* is one selection away. The dialog and **Help → Tutorial**
offer all lessons in any order and mark the finished ones; Ctrl+Shift+W starts *Getting Started*, Ctrl+Shift+7 to 9 the
others. While a lesson runs, the map shows all modern effects; your own settings come back when it ends and are never
changed, and reduced motion, the Battery Saver and a missing GPU still apply. The city is yours afterwards.

While you drag, the planned tiles lie over the map as gray, translucent ghosts in a black and white frame: what is
there now shows through, and nothing is built or paid for before you let go.

Tiles on which the tool cannot build are crossed out, already while the pointer rests there before the click. If
nothing can be built, the message pane says why: water, trees, rubble, a building, something else to bulldoze first
or the edge of the city.

The whole game can be played without a mouse. Tab moves the focus to the map, where a frame marks the tile the keys
build on; the arrow keys move it by one tile, with Shift by a whole screen, and the view follows it. Enter (or Tab)
sets the start of the stroke, the arrows then draw it tile by tile, and Enter builds what the preview shows; Esc
abandons it. The query tool answers at once. The tool palette and the mini map are reached with Tab as well: on the
mini map the arrow keys move the view. Ctrl+Tab and Shift+Tab move the focus away from the map again. In the
chronicle the arrow keys, Home and End choose a moment, and Ctrl+C (Command+C on macOS) copies it.

A city is played in one of two modes: **Modern** (the default) is a superset of the original game with its own
graphics and changed rules, for example a query tool that names
hospitals, churches, parks and coal smoke, and pollution that fades smoothly with the distance; **Classic** is the
original game. New cities start in the mode of new cities in **Settings**, which is Modern until you choose Classic
there; the scenarios, the sample cities and the city files of earlier versions store no mode and open with the modern
look but the original rules, so they play exactly as before, and you can switch the rules on in **Options → Game
Mode**, while a city that this version saves in the classic mode stays classic. **Options → Game Mode**
switches the running city at once, and **Options → Game Mode → Rules…** opens a dialog with each changed rule of the modern mode, sorted into four groups (growth, traffic and power, city services, disasters) with a search over all of them and buttons to switch a group or all rules off or on; a rule that you switch off stays off until you switch it on, and nothing changes until you choose Save.
**Options → Goals…**, only in the modern mode, offers five goals for free play: reliable power, a big city, a balanced budget,
a full treasury and a comeback after a slump. A check applies at once, the card **Your Goals** in the side panel shows how far
the city is, and a message tells once when a goal is reached. The city is judged once a year; the goals have no deadline and no
reward, a goal you uncheck forgets its progress, and while a scenario runs the card stays away.
**Options → Preview Before Building** (Alt+Shift+F), only in the modern mode and off at first, lets you try a spot before you
pay: a click with a police or fire station, a park, a power plant or another building builds nothing, but forecasts what
it would change within a year, while the city lives on. Zones, roads, rails, power lines, landmarks and the bulldozer build as
usual. A card beside the place says that nothing is built yet and then shows what would change near the place and in the
city, with a check mark for good and a warning triangle for bad news, and “No Clear Change” where it may be chance. **Build
Here** (Enter) builds, **Close** (Esc) does not; the card of a query and this card close each other. The forecast ends when
you choose another tool or load another city.
Each optional look of the modern mode has a switch of its own in **Settings → Modern Mode Effects**, on at first except the night look (the light of the time of day is on at first, and the two exclude each other), which
works while the city or the mode of new cities is modern: the night look, shadows of ships and aircraft, smooth
movement of sprites, smog, shimmering water, a tilt-shift look, glow of bright lights, shock waves of explosions, smooth
overlays on the mini map, fireworks for a new city class, churning flood water, driving cars, varied ground, soft
terrain borders, aircraft that grow with their height, chimney smoke (a still plume where it cannot move), trees that sway and lean with the wind, turning blades of wind power plants, glints of the sun on the panels of solar power plants, stage lights over the open-air stage at night, light and sparks of fires, shimmering hot air above fires and power plants, the light
of the time of day (following the clock of your computer), wakes and trails, street lamps at night, dark windows in buildings without power that blink on when the power arrives, lights mirrored in the water, birds with the flashes of
the stadium, surf on the shores, shadows of clouds that drift with the wind over the map by day, water that darkens away from the shore and glitters in the sun, dust with a small bounce where something is built or bulldozed, and debris around the tornado, rings and dust at the steps of the monster, a green pulsing glow on radioactive tiles, and a softly pulsing outline for the preview of a tool, with a hatching where nothing can be built, a zoomed-out map that is averaged instead of shimmering while you scroll, smoke, fire and the fountain that blend from picture to picture instead of jumping, and colors that turn a little more vivid and warm when the city thrives and paler and cooler in a crisis, with a soft vignette (changing slowly, never a flash), a thin haze with a few clouds drifting past when you zoom far out, and smooth edges when you zoom in, where diagonals of roofs, roads and shores become lines instead of stairs. Most need a graphics card; the settings say which are drawn more simply or not at all without one. Two more belong to the classic graphics and show in the classic mode only: shadows of tall buildings and a soft contact shade at the foot of buildings and along the shores. What
moves stops with reduced motion, while the game is paused or minimized and when the game saves battery.
Above the switches, **Effect Quality** chooses them all at once: **High** is every effect that is on at first,
**Low** leaves out those that keep drawing frames of their own (the ones that move by themselves), **Off** none, and
**Custom** is what you get by changing a single switch. The night look and the light of the time of day stay as you
set them under every quality; they exclude each other, so switching one on switches the other off. The game steps the quality down by itself, one level at a time, when the map runs slowly
(an average of more than 25 milliseconds a frame over 120 frames), and says so once in the message area; it steps up
again at the next start or when you save the settings. Without a graphics card the quality is Off, so only the night look remains, and with the battery saver only those that need no frames of their own.
Below the quality, a filter field narrows the list of switches while you type (a part of a name or of its note, any case); its clear button or Escape empties it, and a second Escape closes the dialog.
In the modern mode, roads and rails under power lines also decay like all others when transport is underfunded, and leave
the power line behind.
Police and fire stations protect what they reach along roads, 32 road tiles deep: a station at a junction protects more
than one at a dead end, a river without a bridge stops it, and a station without a road protects only its surroundings.
Trips take the cheapest route over roads and rails to their destination instead of driving about at random, so traffic
jams show the bottlenecks of your network and a shorter way relieves them. A busy road costs a trip up to four times as
much as an empty one, so trips spread over parallel roads and a second road brings relief.
Rails are a transit line: trips get on and off only at a train station with power, and a ride costs them half of the way by road (the rule "The City Can Build Train Stations"). People walk up to 6 tiles to and from a station, so it serves the zones around it without a road, and the map marks them while you place it (the rule "People Walk to Train Stations").
Shops and industry that trips actually reach grow more readily, so a good road connection is worth it; the query card of a shop or a factory says how many visits it has.
The city can borrow up to $10,000 and pays 10 % interest a year on the debt, which falls due with the yearly settlement of the taxes (the rule "Loans with interest"). You borrow and repay in the budget window, in steps of $1,000; its loan section shows the debt, the credit left and the interest of the running year, and stays while a debt is left even with the rule switched off.
In the modern mode the budget window also says in words how the chosen tax rate moves the growth of the city, from drawing newcomers strongly to holding it back strongly, and the line follows the slider.
A rail has a capacity too: trips fill it a quarter as fast as a road, and a busy line costs more, so a single track no longer carries a whole city (the rule "Rail lines have a capacity").
A shop or factory that is already full of visits sends further trips on to the next one, so a second commercial area relieves the roads to the first (the rule "Full shops and factories send trips on").
A busy rail line pollutes a little, so that land beside a main line is worth less (the rule "Busy rail lines pollute").
The city file keeps the mode; new cities start in the mode chosen in the settings.

With **Options → Auto Goto**, as in the original, the view jumps to the place of a disaster, a crash or another message
that has one; it stays put while you are drawing with a tool. The city file stores the choice.

Ctrl and the mouse wheel zoom the map at the pointer. Drag it with the middle mouse button, or hold Space and drag with
the left one. A right click opens a pie menu of the tools at the pointer, with names and prices; click a tool, or hold the button,
move and release. Without the mouse, the menu key or Shift+F10 opens it at the middle of the map, the arrow keys turn,
Enter takes and Esc closes. With **Options → Pie Menu on Right Click** (also in the settings) switched off, a right click
queries a tile with any tool selected, and dragging queries every tile you pass.

Music greets you in the start dialog and gives way to the music of the city when a game begins. In the modern mode music
plays behind the city: one piece after the other that fits the size of the city and the light on the map, with a
short pause between them. A new piece is chosen only when one ends or when a disaster strikes: a fire, a meltdown, a flood,
a tornado, an earthquake and the monster have music of their own until the danger is over. The classic mode has no music until you switch
**Music in the Classic Mode** on (in the settings or the Options menu): then its three pieces play in turn, whatever the
size of the city and the light. **Music Style in the Modern Mode** plays them behind modern cities too. **Music** switches
all of it off, the start music included.

The modern mode also lets you hear the city itself, quietly: birds at its edge, a carpet of traffic in its centre, the
crowd of the shops and the machines of the industry, whatever the map shows and with crickets instead of birds at night.
Far away all of it melts into one hum; close up you hear single places, such as children in a park, and cars and buses
that pass one by one, now and then a horn in a jam; a train or a siren comes from where it is in the picture. **Ambient Sounds** in the settings switches it off and has a volume of its
own. It is silent while the game is paused, minimized or saves battery.

Buttons, menu entries, switches and dialogs of the modern mode answer with a quiet sound of their own, at the volume of
the effects; **Interface Sounds** in the settings switches them off, and **Sound** silences them too.

A building in view that rises higher than it has been since you opened the city answers with a bright ding, and several of
them climb one chord. Ask a building with the query tool and it answers with a sound of what goes on inside, now and then
with a small joke; a bird over the place answers for itself. A machine rattles while a new map is made. All of this belongs
to the modern mode and follows **Sound** and its volume.

**Game → Settings** holds the mode of new cities (Classic or Modern), sound, ambient sounds and music with their volumes, the style of the music, smooth scaling, turning off shaking and blinking, difficulty, the color theme (light, dark or
high contrast), zoom (and whether
the mouse wheel and two fingers zoom or move the map),
interface size (which applies after a restart) and language (which the whole interface follows at
once, without losing the city you play). These choices and the recently used cities
(**Game → Recent Cities**) are remembered between sessions. Every new map has a
name for its city that suits its land and the language of the game; it is filled in when you first save the city, and the
name you save it under becomes the name of the city. At the start, the new city window lists up to five of these
cities, with when each was saved and its date in the game; **Continue** with the name of the selected city (or just
Enter) resumes it, and the setting **Open the Last City at Start** skips the window for the city played last.

As in the original, the View menu also switches **Animation** (the moving tiles, such as smoke, traffic and fire),
**Messages** (the lines of the message list) and **Notices** (the pictures with important news, whose text still appears
in the message list). All three are on at first and remembered between sessions.

When a problem leaves the list of the citizens' top problems for two years, the game says so and, where it can, what
helped. **Praise for Solved Problems** in the settings switches this off.

In a modern city, the first zone without power, road sign, home whose trips reach nothing, rails without a station,
overloaded power grid and empty treasury get a short hint that says what to do, with a button that shows the place; it
stays in the message list. Each hint comes once, never over another notice and only where the rule it explains is on.
**First-Time Hints** in the settings switches them off (they are off at first if you have played before), and **Show
Hints Again** there brings the read ones back.

When the population falls by a tenth or more within four weeks, the game names the most likely cause (no power, too
few jobs, pollution, crime, traffic or taxes) and what to do about it.

In the modern mode the game also says at once when three or more zones lose their power, with a button that shows them
on the map and the power grid. The notice tells how many zones have no power when it opens. **Explain Problems** in the
settings switches this off too.

In the modern mode the advisor also warns when a power grid uses at least 90 % of what its plants can supply, so that
you can connect another one before zones go dark.
It warns as well when crime or pollution has grown by at least a quarter within a year and has reached half the level at
which citizens leave, and says what to do, so that you have time to react.
It also warns when your funds are smaller than the loss of last year, before the city goes broke.
Once a year it names a district whose land value has fallen for three years in a row, with a button that shows it on the
map, so that you can check crime, pollution and traffic there before the decline spreads.

The query tool does the same for a place: below the levels, its card names the main causes beside a warning triangle (no power, no demand for that
kind of zone, jammed roads, the factories, coal plant or roads that pollute, too few police, a remote location) and what
to do about each. In the modern mode it also says, beside a check mark, what is good about a place for a home or shop (close to the center, water, trees or parks nearby). A small picture in its title shows the building or the place. In the modern mode the card of a tile in a district also shows, in a column beside the levels of the place, how dense the district is, what its land is worth and how much crime and pollution it has on average, in the same words, so that you can compare the place with its surroundings. The card stays while you only look around (moving the mouse, scrolling, zooming) and closes with your next action: using a tool on the map, choosing another tool, Escape or its ✕ button; a new query replaces it. A card that is higher than the map can be scrolled. **Explain Problems** in the settings switches these explanations off.

**Allow Undo** in the settings adds the **Edit** menu: **Undo** (Ctrl+Z) takes back the last
placement or bulldozing, restores its tiles and refunds what it cost; **Redo** (Ctrl+Y) applies it again if the city
can pay. The last 50 strokes can be taken back; another city starts without them. The original game had no undo, so
it is off by default.

The first start opens a maximized window; afterwards the game remembers the size, position and
maximized state of its window. Tiles are drawn with smooth scaling by default, which keeps the pixels
crisp and smooths only the borders between them at zoom levels and display scales that are no whole
multiple of the tile size; turn off **View → Smooth Scaling** for the blocky pixel-art look.

On high-resolution screens, Windows and macOS enlarge the game as the system is set up. On Linux the automatic
**interface size** follows the font scaling of the desktop or, without one, the resolution of the screen (200 % on
4K). If it does not fit, choose a size from 100 to 300 % in the settings; it takes effect after a restart. The map is
only enlarged by whole factors, so that it stays sharp; the steps in between enlarge text and controls. On macOS a
chosen size comes on top of the scaling of the screen.

## ♿ Accessibility

Today you can pause or slow the game, pick one of three difficulty levels, switch disasters (off at first), sound and music,
shaking and blinking, zoom the map, enlarge the whole interface and reach the menus by keyboard. The game asks before it starts a
disaster or bulldozes a large building. Not there yet: building with the
keyboard alone, screen reader support, color-blind palettes, scaling the text alone and custom keys. Our targets are in the
[UI and accessibility guidelines](docs/UI_GUIDELINES.md). Is something keeping you from playing?
[Tell us](https://github.com/dheid/micropolis/issues/new/choose).

## 🐛 Something wrong with your city?

Choose **Help → Report a Problem** in the game, also offered when an unexpected error occurs. It shows what will be
sent under **What Is Sent**: your text, a picture of the game window and the city, which you can leave out, and what the
game fills in itself, without file paths and user names: versions, language, desktop, screens, memory, settings, the
numbers and last messages of the city, your last steps in the game and the last warnings. **Send** files it for
the developer in a private place; you need no account, and nothing is published ([privacy](https://micropolis.daniel-heid.de/privacy/)). A copy
stays in `.micropolis/reports` in your home folder.

If you have a GitHub account and want to follow what happens, you can also
[open an issue](https://github.com/dheid/micropolis/issues/new/choose) yourself; reports there are public. The most
helpful ones contain

- your Micropolis version and operating system (**Help → About → Copy Version Info** copies both),
- how you installed it (installer, portable archive, JAR),
- the steps to reproduce – and, if possible, the saved city (`.cty`) that shows the problem.

Search the [existing issues](https://github.com/dheid/micropolis/issues) first; a 👍 on a known bug
helps more than a duplicate. Ideas are welcome too, the [milestones](https://github.com/dheid/micropolis/milestones)
show what is already planned. Found a **security problem**? Please don't post it publicly,
see [SECURITY.md](SECURITY.md).

## 💬 Questions and cities to show

Ask in the [discussions](https://github.com/dheid/micropolis/discussions/categories/q-a) how something works, or
[show the city you are proud of](https://github.com/dheid/micropolis/discussions/categories/show-and-tell). An idea you want to talk
about before it becomes an issue fits there too. You need a GitHub account, and everything there is public.

## 🛠️ Hack on it

[![Java CI](https://github.com/dheid/micropolis/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/dheid/micropolis/actions/workflows/build.yml)
[![Coverage](https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fdheid%2Fmicropolis%2Fbadges%2Fcoverage.json)](https://github.com/dheid/micropolis/actions/workflows/build.yml)
[![OpenSSF Scorecard](https://api.securityscorecards.dev/projects/github.com/dheid/micropolis/badge)](https://securityscorecards.dev/viewer/?uri=github.com/dheid/micropolis)
[![OpenSSF Best Practices](https://www.bestpractices.dev/projects/18223/badge)](https://www.bestpractices.dev/projects/18223)

Micropolis is written in Java, with an interface in Compose Multiplatform.

You need a **JDK 25+** (for example [Temurin](https://adoptium.net/)) and Git; the Gradle wrapper in the repository
fetches Gradle itself (details: [CONTRIBUTING.md](CONTRIBUTING.md#2-set-up-your-machine)).

### Build and run

1. Get the sources:

   ```bash
   git clone https://github.com/dheid/micropolis.git
   cd micropolis
   ```
2. Build. This compiles, runs the tests and writes the JAR to `build/libs/micropolis-<version>.jar`. The first run
   downloads Gradle and the dependencies, so it needs an internet connection. In the Windows command prompt, type
   `gradlew build` instead.

   ```bash
   ./gradlew build
   ```
3. Start the game you just built:

   ```bash
   java -jar build/libs/micropolis-*.jar
   ```

   The Windows command prompt does not expand `*`, so type the full file name there, for example
   `java -jar build\libs\micropolis-<version>.jar`.

We work **test-driven**: write the failing test first, then the code. We follow the **Boy Scout Rule** (leave
everything a little cleaner than you found it) and keep the CI pipelines as fast as possible. Everything else – picking an issue, branch and commit conventions, tests, reviews, releases –
is in **[CONTRIBUTING.md](CONTRIBUTING.md)**. New here? Look for
[good first issues](https://github.com/dheid/micropolis/labels/good%20first%20issue).

## 🔏 Code signing policy

The installers are **not code-signed yet**; every release file already has a checksum and a Sigstore signature (see
[verifying a download](SECURITY.md#verifying-a-download)). We want to sign the Windows files through the free program
for open source projects; once the project is accepted: free code signing provided by
[SignPath.io](https://about.signpath.io), certificate by [SignPath Foundation](https://signpath.org).

- Only files built from this repository by its [Package workflow](.github/workflows/package.yml) on
  GitHub-hosted runners are signed.
- Committers, reviewers and approvers of every signing request: [Daniel Heid](https://github.com/dheid).
- Privacy: this program will not transfer any information to other networked systems unless specifically
  requested by the user or the person installing or operating it.

## 📜 Credits and license

The original game was created by Will Wright. Don Hopkins released its source under the GPL as
[Micropolis](https://github.com/SimHacker/micropolis) for the One Laptop Per Child program, and Jason Long
ported it to Java as [MicropolisJ](https://github.com/SimHacker/micropolis/tree/master/micropolis-java).
This project continues that Java version and is maintained by [Daniel Heid](https://www.daniel-heid.de).
How the game got its name and came to be free is told in [docs/HISTORY.md](docs/HISTORY.md).

Micropolis is a registered trademark of Micropolis Corporation (Micropolis GmbH) and is licensed here as a courtesy
of the owner under the [Micropolis Public Name License](MicropolisPublicNameLicense.md). See
[micropolis.com](https://www.micropolis.com).

Licensed under the [GNU GPL v3](LICENSE), with additional terms for the EA-derived parts.
Copyright © 2013 Jason Long, portions © 1989–2007 Electronic Arts Inc.

The [sample cities](micropolis-presentation-client/src/main/resources/cities/SOURCE.md) and the
[scenarios](micropolis-presentation-client/src/main/resources/scenarios/SOURCE.md) come from the GPL release of the original.

The application icon is original artwork of this project (GPL-3.0). Its editable master is
[`packaging/icons/micropolis.svg`](packaging/icons/micropolis.svg); run
[`packaging/icons/generate.sh`](packaging/icons/generate.sh) to render all icon files from it.
The [Code of Conduct](CODE_OF_CONDUCT.md) applies – be nice, it's a city, not a war zone.
