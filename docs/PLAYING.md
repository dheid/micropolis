# Playing Micropolis: the reference

Every window, key, option and rule of the game in detail. New to the game? Start with the
[player manual](https://micropolis.daniel-heid.de/manual/), which teaches it step by step and is translated; how to
install the game is in the [README](../README.md#-play).

- **Getting into a city:** [Start and tutorial](#start-and-tutorial) · [Sample cities](#sample-cities) ·
  [Scenarios](#scenarios) · [Saving, autosave and time travel](#saving-autosave-and-time-travel)
- **Playing:** [The window](#the-window) · [Building](#building) · [Mouse](#mouse) · [Keyboard](#keyboard) ·
  [Speed and pause](#speed-and-pause) · [Maps and overlays](#maps-and-overlays) · [Advice and warnings](#advice-and-warnings)
- **Modes:** [Classic and modern mode](#classic-and-modern-mode) · [Rules of the modern mode](#rules-of-the-modern-mode) ·
  [Goals](#goals) · [Preview before building](#preview-before-building) · [Map effects](#map-effects)
- **Results:** [Highscores](#highscores) · [Challenge codes](#challenge-codes) · [Map of the week](#map-of-the-week) ·
  [Online lists](#online-lists)
- **Look and sound:** [Photo mode](#photo-mode) · [Music](#music) · [Sounds](#sounds)
- **Setup:** [Settings](#settings) · [Display and interface size](#display-and-interface-size) ·
  [Battery saver](#battery-saver) · [Updates and network](#updates-and-network) · [Files on your computer](#files-on-your-computer)

## Start and tutorial

The tutorial has four lessons of about ten minutes each, in the modern mode: *Getting Started* (power, homes, shops and
industry on a fresh map) and, each in a town of its own, *Money* (taxes, budget, funds and a loan), *Safety* (crime and
fire) and *Pollution and Traffic*. At the very first start the welcome dialog has *Tutorial* and *Getting Started*
selected, so that Enter starts it; *Found City on This Map* is one selection away. The dialog and **Help → Tutorial**
offer all lessons in any order and mark the finished ones; Ctrl+Shift+W starts *Getting Started*, Ctrl+Shift+7 to 9 the
others. While a lesson runs, the map shows all modern effects; your own settings come back when it ends and are never
changed, and reduced motion, the Battery Saver and a missing GPU still apply. The city is yours afterwards.

On the first start the welcome dialog stands in front of a living city: Berlin in the modern look, dimmed, slowly
drifting, with the map effects you switched on. It is a still picture with reduced motion, with the Battery Saver
active and without a GPU, and it goes when the dialog closes.

Every new map has a name for its city that suits its land and the language of the game. It is filled in when you first
save the city, and the name you save it under becomes the name of the city.

At the start, the new city window lists up to five of the cities you played last, with when each was saved and its date
in the game. **Continue** with the name of the selected city (or just Enter) resumes it, and the setting **Open the Last
City at Start** skips the window for the city played last.

## Sample cities

**Sample Cities…** in the Game menu and in the start window opens one of 24 cities, 23 of the original and Berlin, such as
Kowloon or Happy Isle, with a preview of its map. Saving such a city asks for a new name, so the shipped one stays as
it is.

## Scenarios

**Scenarios…** in the Game menu and in the start window starts one of eight scenarios, seven of the original plus Berlin:
a city in trouble, often a disaster on its way, and a deadline by which you have to have solved the problem. At the
deadline the city is judged by the rule of the original and you win or are voted out of office. A scenario can be saved
and continued like any other city.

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

A card in the side panel shows the goal, the value of today against the target and the time left until the verdict: in the
modern mode always, in the classic mode only while **Options → Show Scenario Goal** is on. The original announces nothing
when a scenario starts (the briefing is in the list); with the same option the message pane names the scenario and its
goal.

## Saving, autosave and time travel

While the city changes, the game saves it automatically every 5 minutes and keeps the last three of these autosaves.
**Game → Restore Autosave…** brings one back, with its moments for time travel. Saving never damages the previous file,
even if it fails half way. Autosave can be switched off in the settings.

While you play, the game remembers the city at each new year and just before each disaster. **Game → Time Travel…**
shows these moments with their maps and compares date, population and funds with today; you can go back to one and try
another decision. The timeline you leave is kept, up to three timelines of 20 years each; **Discard Timeline…**
forgets one you are not playing. When you save, the moments go
into a file of their own next to the city (`town.cty.history` for `town.cty`), which you may delete at any time; one
this version cannot read is kept as `town.cty.history.unreadable`. Time travel
can be switched off in the settings, under Comfort and Access.

## The window

The map takes most of the window. Around it:

- **Menu bar** at the top, with the mnemonic letters underlined while Alt is held. On macOS it is the menu bar at the top
  of the screen, with About, Settings and Quit in the Micropolis menu.
- **Status bar** below it: the name of the city with its category and game level, the date, the funds, their change in the
  last year (**Last Year**), the population, the demand and the speed.
- **Tools** on the left.
- **Side panel** on the right, with one card below the other: the mini map, the messages, the evaluation, the goal of a
  running scenario or the goals you chose (in the modern mode) and the chronicle. It scrolls as a whole when the window is
  too low, and the header of each card folds it away and back.
- **Graphs** of the history of the city, folded below the map.

The arrow on a divider folds the tools, the side panel or the graphs away and back. Dragging it resizes them, except the
tools, which keep their width; F8 reaches the dividers with the keyboard. The window cannot be made smaller than these
parts need; on a screen too small for them the side panel and the graphs fold away by themselves.

**Status bar.** A click on the funds opens the budget, as in the original. The demand indicator unfolds the evaluation; in
the modern mode it also tells for each kind of zone what holds its demand back and what to do, or that it is recovering,
under the pointer, with the keyboard focus or after a click (Esc closes it).

- In the modern mode an arrow beside the date shows which way the wind blows, while the rule that lets the wind carry
  pollution or the one that lets it spread fire is on. A wide window says it in words too, for example "Wind to the East";
  otherwise the tooltip of the arrow and screen readers do.
- Three segments left of the speeds choose the light of the map: the light of the time of day, always day or always night.
  They are the same switches as in **Settings → Modern Mode Effects**, work only in the modern mode and are left out in a
  narrow window.
- **Settings → Display → Progress to the Next City Class** (off by default) adds how many residents are missing to the
  next class, for example "To Metropolis: 4,200 more", with a thin bar; the tooltip says it as a sentence. The class
  changes only at the yearly evaluation, so the bar says "reached" until then. A narrow window leaves it out.

**Notifications** appear as a card over the top right corner of the map until you close them (Esc). The **Show** button
leads to the place or the overlay a notification is about, as does a click or Enter on a message with a pin. In the modern
mode, the notification of a fire, flood, tornado, earthquake, monster or meltdown also says why it happens and what you can
do about it.

**Chronicle.** It lists the important moments of your city with their date, from the founding to population milestones,
disasters, solved problems and, in the modern mode, changes of the tax rate.

**Evaluation.** You can choose up to three measures of your own (population, crime, traffic, land value, pollution or
funds) that it shows first, with their trend since last year. In the modern mode it also says how each problem changed
since last year and what else costs the city score the most.

As in the original, the View menu also switches **Animation** (the moving tiles, such as smoke, traffic and fire),
**Messages** (the lines of the message list) and **Notices** (the pictures with important news, whose text still appears
in the message list). All three are on at first and remembered between sessions.

## Building

While you drag, the planned tiles lie over the map as gray, translucent ghosts in a black and white frame: what is
there now shows through, and nothing is built or paid for before you let go.

Tiles on which the tool cannot build are crossed out, already while the pointer rests there before the click. If
nothing can be built, the message pane says why: water, trees, rubble, a building, something else to bulldoze first
or the edge of the city.

The bulldozer clears a whole zone or building from any of its tiles, not only from its center. Before it bulldozes a large
building the game asks; in the modern mode the question names how many zones would lose their power.

**Allow Undo** in the settings adds the **Edit** menu: **Undo** (Ctrl+Z) takes back the last
placement or bulldozing, restores its tiles and refunds what it cost; **Redo** (Ctrl+Y) applies it again if the city
can pay. The last 50 strokes can be taken back; another city starts without them. The original game had no undo, so
it is off by default.

With the chalk you write notes and plans over the map, as in the original, and the eraser takes away each line it
touches. Both are free, change nothing in the city and are chosen in the palette or the pie menu; on the keyboard,
Enter puts them down, the arrows draw and Enter lifts them (Esc drops the line). **View → Chalk Overlay** hides the
chalk without losing it. It is not saved: a new or loaded city starts without any.

## Mouse

|             Action             |                                                  How                                                   |
|--------------------------------|--------------------------------------------------------------------------------------------------------|
| Build                          | Click or drag with the left button                                                                     |
| Choose a tool at the pointer   | Right click for the pie menu with names and prices; click a tool, or hold the button, move and release |
| Bulldoze with any tool         | Hold Shift while clicking or dragging; the selected tool stays selected                                |
| Plant a straight line of parks | Hold Ctrl while dragging the park tool                                                                 |
| Move the map                   | Drag with the middle button, or hold Space and drag with the left one                                  |
| Zoom                           | Ctrl and the mouse wheel, at the pointer                                                               |

With **Options → Pie Menu on Right Click** (also in the settings) switched off, a right click queries a tile with any tool
selected, and dragging queries every tile you pass.

With **Options → Auto Goto**, as in the original, the view jumps to the place of a disaster, a crash or another message
that has one; it stays put while you are drawing with a tool. The city file stores the choice.

## Keyboard

The whole game can be played without a mouse. Tab moves the focus to the map, where a frame marks the tile the keys
build on; the arrow keys move it by one tile, with Shift by a whole screen, and the view follows it. Enter (or Tab)
sets the start of the stroke, the arrows then draw it tile by tile, and Enter builds what the preview shows; Esc
abandons it. The query tool answers at once. The tool palette and the mini map are reached with Tab as well: on the
mini map the arrow keys move the view. Ctrl+Tab and Shift+Tab move the focus away from the map again. In the
chronicle the arrow keys, Home and End choose a moment, and Ctrl+C (Command+C on macOS) copies it.

Without the mouse, the menu key or Shift+F10 opens the pie menu at the middle of the map, the arrow keys turn, Enter takes
and Esc closes.

|               Key               |                                     Action                                      |
|---------------------------------|---------------------------------------------------------------------------------|
| B, R, P, T, Q (held)            | Bulldozer, road, power line, rail or query until you let go, as in the original |
| X, Z                            | Next and previous tool                                                          |
| 1 to 5                          | Super Slow, Slow, Normal, Fast, Super Fast (number pad too)                     |
| 0, Pause                        | Pause and resume                                                                |
| Esc                             | Close the notification, drop the stroke, silence all sounds                     |
| Ctrl+N, Ctrl+O, Ctrl+S          | New city, load, save                                                            |
| Ctrl+Shift+S                    | Save under another name                                                         |
| Ctrl+1 to Ctrl+0                | Recent cities                                                                   |
| Ctrl+Z, Ctrl+Y                  | Undo and redo, if [allowed](#building)                                          |
| Ctrl+B, Ctrl+E, Ctrl+G          | Budget, evaluation, graphs                                                      |
| Ctrl+Shift+T, Ctrl+Shift+Y      | Tools, side panel                                                               |
| Ctrl+Shift+0                    | Highscores                                                                      |
| Alt+1 to Alt+5                  | Zones on the mini map                                                           |
| Alt+Shift+1 to Alt+Shift+0      | Overlays on the mini map                                                        |
| Alt+Shift+V, I, P, D            | Change of land value, crime and pollution, and the districts (modern mode)      |
| Alt+Shift+F                     | Preview Before Building (modern mode)                                           |
| Ctrl+Shift+B                    | Auto Budget                                                                     |
| Ctrl+Shift+1 to 3               | Difficulty                                                                      |
| Ctrl+Shift+M                    | Sound                                                                           |
| Ctrl+Shift+F9, Ctrl+Shift+F8    | Music, music in the classic mode                                                |
| Ctrl+Shift+F1 to F7             | Disasters (each still asks first)                                               |
| Ctrl+Shift+W, Ctrl+Shift+7 to 9 | Lessons of the tutorial                                                         |
| F1                              | Manual on the website                                                           |
| F8                              | Dividers of the window                                                          |
| F12                             | Photo mode                                                                      |
| Ctrl+,                          | Settings                                                                        |
| Ctrl+Q                          | Quit                                                                            |

Every other menu item shows its shortcut beside it, mostly Ctrl+Shift and a letter.

## Speed and pause

The speed buttons at the right end of the status bar change the pace with one click; the button of the speed in effect
stays pressed. The digits 1 to 5 choose the speed too; 0, the Pause key or the pause button pauses and resumes the game.

While its window is minimized, another application is in front or the screen is locked, the game waits with the pause
button pressed (on Linux the lock is noticed with GNOME and KDE, but not by the snap). This can be switched off in the
settings.

## Maps and overlays

The mini map shows the zones or an overlay such as population density or traffic; a zone filter shows only the zones whose
values lie in ranges you choose.

**Settings → Display → Vehicles on the Mini Map** (on by default) marks trains,
ships, airplanes, helicopters, the monster and tornadoes on the mini map, each with a shape of its own; disasters are
red as well. A legend below the map names the marks.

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

## Advice and warnings

**Explain Problems** in the settings switches off the explanations of the query card, of a falling population and of a power
failure.

**Query tool.** Below the levels of a place, its card names the main causes beside a warning triangle (no power, no demand
for that kind of zone, jammed roads, the factories, coal plant or roads that pollute, too few police, a remote location)
and what to do about each. A small picture in its title shows the building or the place. In the modern mode the card adds

- beside a check mark, what is good about a place for a home or shop (close to the center, water, trees or parks nearby),
- for a tile in a district, how dense the district is, what its land is worth and how much crime and pollution it has on
  average, in a column beside the levels of the place, so that you can compare the place with its surroundings.

The card stays while you only look around (moving the mouse, scrolling, zooming) and closes with your next action: using a
tool on the map, choosing another tool, Escape or its ✕ button. A new query replaces it, and a card that is higher than the
map can be scrolled.

**Falling population.** When the population falls by a tenth or more within four weeks, the game names the most likely
cause (no power, too few jobs, pollution, crime, traffic or taxes) and what to do about it.

**Solved problems.** When a problem leaves the list of the citizens' top problems for two years, the game says so and, where
it can, what helped. **Praise for Solved Problems** in the settings switches this off.

In the modern mode the game also says

- at once when three or more zones lose their power, with a button that shows them on the map and the power grid; the notice
  tells how many zones have no power when it opens,
- when a power grid uses at least 90 % of what its plants can supply, so that you can connect another one before zones go
  dark,
- when crime or pollution has grown by at least a quarter within a year and has reached half the level at which citizens
  leave, and what to do,
- when your funds are smaller than the loss of last year, before the city goes broke,
- once a year, which district's land value has fallen for three years in a row, with a button that shows it on the map, so
  that you can check crime, pollution and traffic there before the decline spreads.

**First-time hints.** In a modern city, the first zone without power, road sign, home whose trips reach nothing, rails
without a station, overloaded power grid and empty treasury get a short hint that says what to do, with a button that shows
the place; it stays in the message list. Each hint comes once, never over another notice and only where the rule it explains
is on. **First-Time Hints** in the settings switches them off (they are off at first if you have played before), and **Show
Hints Again** there brings the read ones back.

## Classic and modern mode

A city is played in one of two modes. **Classic** is the original game. **Modern**, the default, is a superset with its own
graphics, sounds, buildings and changed rules.

|                       City                        |                                             Opens in                                              |
|---------------------------------------------------|---------------------------------------------------------------------------------------------------|
| New city                                          | The mode of new cities in **Settings**, Modern until you choose Classic there                     |
| Scenario, sample city, file of an earlier version | The modern look with the original rules, because it stores no mode, so it plays exactly as before |
| File saved by this version                        | The mode it was saved in                                                                          |

**Options → Game Mode** switches the running city at once. **Options → Game Mode → Rules…** opens a dialog with each
changed rule of the modern mode, sorted into four groups (growth, traffic and power, city services, disasters), with a
search over all of them and buttons to switch a group or all rules off or on. A rule that you switch off stays off until you
switch it on, and nothing changes until you choose Save.

Only the modern mode builds a small wind power plant, a solar power plant, a museum, an open-air stage, a large park, a
train station, a city hall (query it to open the city evaluation), wide roads and five free landmarks, one for each city
class from town to megalopolis.

### Rules of the modern mode

The rules that change the way you plan a city most; the dialog **Rules…** lists all of them.

**Traffic**

- **Trips look for the way.** They take the cheapest route over roads and rails to their destination instead of driving about
  at random, so traffic jams show the bottlenecks of your network and a shorter way relieves them.
- **Jams cost time.** A busy road costs a trip up to four times as much as an empty one, so trips spread over parallel roads
  and a second road brings relief.
- **Good connections pay.** Shops and industry that trips actually reach grow more readily; the query card of a shop or a
  factory says how many visits it has.
- **Full shops and factories send trips on** to the next one, so a second commercial area relieves the roads to the first.

**Rails**

- **The city can build train stations.** Rails are a transit line: trips get on and off only at a train station with power,
  and a ride costs them half of the way by road.
- **People walk to train stations,** up to 6 tiles to and from one, so it serves the zones around it without a road; the map
  marks them while you place it.
- **Rail lines have a capacity.** Trips fill a rail a quarter as fast as a road, and a busy line costs more, so a single track
  no longer carries a whole city.
- **Busy rail lines pollute** a little, so that land beside a main line is worth less.
- **Decay under power lines:** roads and rails there decay like all others when transport is underfunded, and leave the power
  line behind.

**Services and surroundings**

- **Police and fire stations protect what they reach along roads,** 32 road tiles deep: a station at a junction protects more
  than one at a dead end, a river without a bridge stops it, and a station without a road protects only its surroundings.
- **Pollution fades smoothly** with the distance.
- **The query tool names more,** such as hospitals, churches, parks and coal smoke.

**Money**

- **Loans with interest.** The city can borrow up to $10,000 and pays 10 % interest a year on the debt, which falls due with
  the yearly settlement of the taxes. You borrow and repay in the budget window, in steps of $1,000; its loan section shows
  the debt, the credit left and the interest of the running year, and stays while a debt is left even with the rule switched
  off.
- **Taxes in words.** The budget window says how the chosen tax rate moves the growth of the city, from drawing newcomers
  strongly to holding it back strongly, and the line follows the slider.

### Goals

**Options → Goals…**, only in the modern mode, offers five goals for free play: reliable power, a big city, a balanced budget,
a full treasury and a comeback after a slump. A check applies at once, the card **Your Goals** in the side panel shows how far
the city is, and a message tells once when a goal is reached. The city is judged once a year; the goals have no deadline and no
reward, a goal you uncheck forgets its progress, and while a scenario runs the card stays away.

![The dialog with the five goals, three of them checked, and the card in the side panel with the progress of each](images/goals.png)

### Preview before building

**Options → Preview Before Building** (Alt+Shift+F), only in the modern mode and off at first, lets you try a spot before you
pay: a click with a police or fire station, a park, a power plant or another building builds nothing, but forecasts what
it would change within a year, while the city lives on. Zones, roads, rails, power lines, landmarks and the bulldozer build as
usual. A card beside the place says that nothing is built yet and then shows what would change near the place and in the
city, with a check mark for good and a warning triangle for bad news, and “No Clear Change” where it may be chance. **Build
Here** (Enter) builds, **Close** (Esc) does not; the card of a query and this card close each other. The forecast ends when
you choose another tool or load another city.

### Map effects

The modern mode draws more than forty effects, from street lamps at night to surf on the shores. Each has a switch of its own
in **Settings → Modern Mode Effects**, which work while the city or the mode of new cities is modern. What each effect
shows, which ones need a graphics card and how the quality levels work is in the chapter
[modern mode](https://micropolis.daniel-heid.de/manual/modern-mode/) of the manual. In short:

- **Effect Quality** chooses them all at once: **High** is every effect that is on at first, **Low** leaves out those that
  move by themselves, **Off** none, and **Custom** is what you get by changing a single switch.
- The game steps the quality down by itself when the map runs slowly (an average of more than 25 milliseconds a frame over
  120 frames) and says so once in the message area. It steps up again at the next start or when you save the settings.
- Without a graphics card the quality is Off, so only the night look remains.
- What moves stops with reduced motion, while the game is paused or minimized and when the game saves battery.
- The night look and the light of the time of day stay as you set them under every quality; they exclude each other.
- Shadows of tall buildings and the soft contact shade at the foot of buildings and along the shores belong to the classic
  graphics and show in the classic mode only.

## Highscores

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

### Challenge codes

**Challenge a Friend**, below the story of a result in the highscores, copies a short message with the result and a code;
send it to a friend yourself, the game sends nothing. **Enter a Challenge Code…** in the start window takes the code, or
the whole message, and shows the same map with its difficulty, mode, category and the result to beat. While you play in
the modern mode, the evaluation shows what is still missing to the target instead of the comparison with your best city
(**Compare With My Best City** switches it off too), and a notice tells you once when you reach it. Results with aids
and results of scenarios or of the map of the week cannot be passed on.

### Map of the week

**Map of the Week** in the start window shows the same new map to everybody for one week, with a fixed difficulty and in
the modern mode; your points after ten years enter the list of that week, and the window shows your best result on it
without aids. It needs no network, because the map follows from the date.

### Online lists

**Online lists** of all players are off until you switch them on, and a result is published only when you press **Publish…** for it. What is sent, who sees it and how to remove a result is on the [privacy page](https://micropolis.daniel-heid.de/privacy/).

## Photo mode

**View → Photo Mode** (F12) hides the menus, tool bar and panels and keeps the map and a small bar. Frame the view
with the mouse wheel, the scroll bars or the arrow keys, choose the current view or the whole map, a size of 1, 2 or 4
times the classic tile size and whether the chalk is in the picture, and press **Save Picture** for a PNG file with all
effects that are switched on, without cursor and tool preview. With **Caption** the picture gets a band below the map
that names the city, the year, the population and the city class, such as “Springfield · 1994 · 23,400 people · City”.
The game stands still while the mode is on; Esc leaves it.

## Music

Music greets you in the start dialog and gives way to the music of the city when a game begins. In the modern mode music
plays behind the city: one piece after the other that fits the size of the city and the light on the map, with a
short pause between them. A new piece is chosen only when one ends or when a disaster strikes: a fire, a meltdown, a flood,
a tornado, an earthquake and the monster have music of their own until the danger is over. The classic mode has no music until you switch
**Music in the Classic Mode** on (in the settings or the Options menu): then its three pieces play in turn, whatever the
size of the city and the light. **Music Style in the Modern Mode** plays them behind modern cities too. **Music** switches
all of it off, the start music included.

## Sounds

In the modern mode every tool sounds like what it builds, steel on a sleeper for rails or a small tree set into earth for a
park, and new explosions, horns and a monster that yawns replace the old sounds. News, wishes, warnings and emergencies are
variations of one melody, each disaster has an entrance of its own, and a till counts the coins of the closed year. A
population milestone and the end of a scenario get a short piece of music of their own, for which the music of the city
steps back. What happens at a place comes from there: from the left or the right, and duller and quieter from beyond the
edge of the view.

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

## Settings

**Game → Settings** holds, among others,

- the mode of new cities (Classic or Modern) and the difficulty,
- sound, ambient sounds and music with their volumes, and the style of the music,
- the color theme (light, dark or high contrast), smooth scaling and turning off shaking and blinking,
- zoom, and whether the mouse wheel and two fingers zoom or move the map,
- the interface size, which applies after a restart,
- the language, which the whole interface follows at once, without losing the city you play.

These choices and the recently used cities (**Game → Recent Cities**) are remembered between sessions.

### Display and interface size

The first start opens a maximized window; afterwards the game remembers the size, position and
maximized state of its window. Tiles are drawn with smooth scaling by default, which keeps the pixels
crisp and smooths only the borders between them at zoom levels and display scales that are no whole
multiple of the tile size; turn off **View → Smooth Scaling** for the blocky pixel-art look.

On high-resolution screens, Windows and macOS enlarge the game as the system is set up. On Linux the automatic
**interface size** follows the font scaling of the desktop or, without one, the resolution of the screen (200 % on
4K). If it does not fit, choose a size from 100 to 300 % in the settings; it takes effect after a restart. The map is
only enlarged by whole factors, so that it stays sharp; the steps in between enlarge text and controls. On macOS a
chosen size comes on top of the scaling of the screen.

### Battery saver

On a notebook the game saves battery by default while the device runs on its battery or its power saver mode is on:
**Settings → Comfort and Access → Battery Saver** has the choices *Off*, *On Battery* (the default) and *Always*. While
it is active, the game draws 20 instead of 40 frames a second at Fast and Super Fast (the city advances as fast as
before), shows the lightning bolt of zones without power steadily instead of blinking, draws the zoomed map without
smoothing, and waits in the background even if **Pause in the Background and When Minimized** is off. The status bar
says "Battery Saver" while it is active; the stored choices for smooth scaling and for the pause stay as they were.

## Updates and network

The game works offline. Only what you send or switch on leaves your computer
([privacy](https://micropolis.daniel-heid.de/privacy/)):

- a problem report that you read and send yourself (**Help → Report a Problem**),
- **Help → Check for Updates**, a request to GitHub that sends nothing but the name of the game,
- the [online highscore lists](#online-lists), which are off until you switch them on.

The game asks once whether it may also look for a newer version when it starts (**Settings → Check for Updates at Start**,
off until you allow it): at most one request a day, in the background, with the same content; GitHub sees your internet
address. A newer version is announced once in the side panel with a button to its page, and offline stays silent.

## Files on your computer

The game keeps its files in `.micropolis` in your home folder (the snap in `~/snap/micropolis-java`):

|             Path             |                                                                                        What                                                                                        |
|------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `.micropolis/autosave`       | The last three autosaves                                                                                                                                                           |
| `.micropolis/reports`        | Copies of the problem reports you sent                                                                                                                                             |
| `.micropolis/micropolis.jsa` | About 47 MB, only with the installed game: the classes the first run loaded, so that later starts need a third less CPU time. Deleting it only makes the next start write it again |

The moments of [time travel](#saving-autosave-and-time-travel) lie next to your saved city. The format of the city files is
described in [SAVE_FORMAT.md](SAVE_FORMAT.md).

Curious mayors may stumble over secrets; once you have found one, the Help menu counts how many are still hidden.
