# History of Micropolis

How a commercial city simulation from 1989 became a free game, and how this Java version came to be. The
[credits in the README](../README.md#-credits-and-license) name the people; this page tells the story.

## The original game

Will Wright created the city simulation in the 1980s; Maxis published it in 1989. While he worked on it, its working
title was *Micropolis*. The game was ported to many systems, among them Unix workstations, where Don Hopkins made it
run under the HyperLook user interface environment and turned it into a multiplayer game: several players on a
network edited one city together and voted on expensive decisions. It was shown at the ACM InterCHI conference in
Amsterdam in 1993
([proposal](https://github.com/SimHacker/MicropolisCore/blob/main/documentation/historical/1993-interchi-simcitynet-proposal.md)).
From 1991 Don Hopkins ported the game to X11 for DUX Software, which had licensed the Unix version from Maxis for ten
years and sold the multiplayer edition from 1993.

## The free release

When that licence had run out, Don Hopkins proposed to Maxis in 2002 to publish the Unix version for schools and
universities; Columbia University wanted to use it to teach civil and environmental engineering. Maxis was interested
but never answered
([proposal](https://github.com/SimHacker/MicropolisCore/blob/main/documentation/historical/drupal-blog/2004-02-07-educational-simcity-linux-proposal.md)).
The educational idea found its home a few years later in the One Laptop per Child project, which builds on Seymour
Papert's view that children learn best by making things.

For the One Laptop per Child project, Don Hopkins persuaded Electronic Arts, which had bought Maxis, to release the
source code under the GNU GPL version 3 in 2008. The publisher allowed the original commercial name only if the game
passed its quality assurance process, which meant walking its testers through running Linux in a virtual machine.
Rather than repeat that for every release, Don Hopkins asked Will Wright for another name, and Will Wright suggested
the old working title: *Micropolis*. The GPL release therefore comes with additional terms: it grants no rights to the
publisher's trademarks, and its derivatives must not use the commercial title or claim an affiliation with the
publisher. This is why this project never uses that title (see [AGENTS.md, section 8](../AGENTS.md#8-security-and-robustness)).
Don Hopkins told the story of the release in his talk at the Hacking at Random conference in 2009
([transcript and slides](https://github.com/SimHacker/MicropolisCore/tree/main/documentation/talks/har-2009)).

The monster has a story of its own: a film studio once claimed that the monster of the commercial game resembled its
famous movie monster, after a few reviews had called it by that name, and Maxis paid a settlement. In Micropolis it is
simply "the monster".

## Ports of the free release

- **C, Tcl/Tk and Python (2008).** The [GPL release](https://github.com/SimHacker/micropolis) contains the original C
  simulator with its Tcl/Tk interface (`micropolis-activity`), adapted for the Sugar desktop of the One Laptop per Child
  laptop, and a C++ engine (`MicropolisCore`) with Python bindings.
- **Web clients (2009).** A server built on the C++ engine fed Flash and OpenLaszlo clients in the browser.
- **Java (2013).** Jason Long ported the simulation to Java as
  [MicropolisJ](https://github.com/SimHacker/micropolis/tree/master/micropolis-java), with a Swing interface.
- **WebAssembly (today).** [MicropolisCore](https://github.com/SimHacker/MicropolisCore) compiles the C++ engine to
  WebAssembly and plays in the browser at [micropolisweb.com](https://micropolisweb.com).

## This project

This project continues MicropolisJ. It keeps the classic simulation faithful to the original, makes it robust,
accessible and translated, and adds an optional modern mode (see [docs/GAME_DESIGN.md](GAME_DESIGN.md)). The ideas taken
from the history of the game, such as the classic scenarios or several players building one city, are tracked as
issues with the label [`original parity`](https://github.com/dheid/micropolis/labels/original%20parity).

## The name today

Since 2024, the name "Micropolis" is a registered trademark of Micropolis GmbH, which licenses it to the open source
game under the [Micropolis Public Name License](../MicropolisPublicNameLicense.md). The license asks every project that
uses the name to credit the trademark, to keep the license with the code, and not to use the name in a way that could
be confused with the products of its owner. The notice is in the [README](../README.md#-credits-and-license) and on the
Credits tab of the About dialog.

## Further reading

Chaim Gingold tells the story of the original game and explains its simulation in his
[book](https://mitpress.mit.edu/9780262046021/building-simcity/) (MIT Press, 2024). Its diagrams of the simulation are
linked in [ARCHITECTURE.md](ARCHITECTURE.md#the-simulation-of-the-original).
