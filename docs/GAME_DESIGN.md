# Game design and enjoyment

What Micropolis takes from established game design literature to stay engaging, exciting, fun, pleasant and
beautiful. The binding rules are in [AGENTS.md](../AGENTS.md) section 6.9; this guide gives the background and the
questions to ask. The summaries are our own words, written from general knowledge of these works, not from a fresh
reading; check the source before quoting one.

## Three principles first

They decide before any framework below does.

1. **No feature creep.** Ask *does this make the same moment more fluid or more exciting?*, not *how do modern games
   do it?* Without a clear yes, leave it out. Bug fixes, accessibility and the quality requirements (AGENTS.md section
   6.6) are not features and need no such answer. The same holds for changes that make the game faster or more efficient
   without essentially changing its graphics, and features the maintainer has already decided on are not re-argued.
2. **Configurable.** Aids, displays and changed rules get a toggle in the settings. New rules are off until the player
   chooses them, aids and displays stay discreet, and the original feel is one click away.
3. **Aesthetically consistent.** There are two modes ([#226](https://github.com/dheid/micropolis/issues/226)). The
   classic mode is the original game, graphics and rules, and is the default; the optional modern mode shows the same
   city with revised game graphics and deliberate deviations such as seasons, each of which can be switched off. For
   now the mode covers the game graphics, sounds and music, not the interface around the map. The classic mode (map,
   tiles, sprites, animations, tool icons, sounds and music) follows the limits of the original:

|    Aspect     |                                Check against the existing assets                                 |
|---------------|--------------------------------------------------------------------------------------------------|
| Color palette | Colors of the existing tiles and sprites; no gradients or translucency the original does not use |
| Resolution    | Same tile and icon pixel sizes; no anti-aliased or vector-smooth art among pixel art             |
| Sound quality | Sample rate, bit depth and length in the range of the existing sounds                            |
| Style         | Same perspective, outlines and level of detail; put old and new side by side in the PR           |

The graphics and sounds of the modern mode are not bound to the palette, resolution, sound quality and style above.
They follow one art direction of their own, so that they look and sound like one game, and keep the map readable.

The user interface around the map (windows, dialogs, menus, buttons) may look somewhat nicer, for example in
spacing, colors and frames, as long as they do not compete with the map. How dialogs are laid out is described in
[UI_GUIDELINES.md](UI_GUIDELINES.md#dialog-layout-and-visual-hierarchy).

Accessibility wins where it conflicts with this, for example larger text or higher contrast; offer such a deviation
as an option where possible.

## Frameworks and sources

|                                                        Source                                                        |                                              Core idea                                              |                                            For Micropolis                                            |
|----------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------|
| Hunicke, LeBlanc, Zubek, *MDA* framework                                                                             | Designers build mechanics, mechanics produce dynamics, players feel aesthetics                      | State the wanted experience first, then check which dynamics a rule change causes                    |
| Jesse Schell, *The Art of Game Design: A Book of Lenses*                                                             | Look at a design through many questions ("lenses"); the experience is the product, not the game     | Use the questions below in design issues and reviews                                                 |
| Raph Koster, *A Theory of Fun for Game Design*                                                                       | Fun is the pleasure of learning patterns; a fully mastered pattern bores                            | New problems as the city grows; no chores the player has already solved                              |
| Katie Salen, Eric Zimmerman, *Rules of Play*                                                                         | Meaningful play: actions have results that are discernible and integrated into the larger game      | Every action visibly does something now and matters later                                            |
| Tynan Sylvester, *Designing Games*                                                                                   | Mechanics create events, events create emotions; value comes from change in something players value | Let stories emerge from interacting systems rather than scripts; test early and iterate              |
| Steve Swink, *Game Feel*                                                                                             | Real-time control of virtual objects in a simulated space, emphasized by polish                     | Immediate, predictable response to mouse and keys; sound and animation that support the action       |
| Mihály Csíkszentmihályi, flow                                                                                        | Absorption when challenge matches skill, goals are clear and feedback is immediate                  | Difficulty levels and speeds the player controls; no interruptions in the middle of a building phase |
| Self-Determination Theory, PENS model (Ryan, Rigby, Przybylski)                                                      | Lasting motivation comes from competence, autonomy and relatedness; controls must be intuitive      | Many valid ways to build, understandable consequences, a city the player feels is theirs             |
| "30 seconds of fun" (Jaime Griesemer, *Halo*)                                                                        | A short core loop must be enjoyable and then stays fresh by varying its context                     | Zone, connect, watch it grow: polish this first; vary it through terrain, money and disasters        |
| Alex Jaffe, [*Cursed Problems in Game Design*](https://gdcvault.com/play/1025756/Cursed-Problems-in-Game) (GDC 2019) | Some problems are contradictions between promises to the player and cannot be optimized away        | Name the conflicting promises and give up part of one on purpose                                     |

The "30 seconds" line is often misquoted: the point is not a timer but a good core moment placed in changing
situations. Of Jaffe's talk we have read only summaries of the definition; the slides with its techniques were not
read.

## Questions for a design (lenses)

- **Experience**: what should the player feel, and which part of this change creates it?
- **Loop**: what does the player do again and again, and is that pleasant without any reward on top?
- **Choice**: is there a real decision with a trade-off, or one obviously best option?
- **Feedback**: does the player see what happened and why (AGENTS.md section 6.5)?
- **Learning**: what new pattern is there to understand, and can it be learned by trying?
- **Challenge**: does it stay between boring and overwhelming for new and experienced players?
- **Autonomy**: does it widen or narrow the ways to play? Is it optional for those who do not want it?
- **Stories**: could a player tell someone what happened in their city?
- **Beauty**: does it look and sound like the rest of its view, and stay readable?

## Game feel

- Input is answered at once (AGENTS.md section 6.3: within 100 ms); previews show the result before it is applied.
- Polish (sound, small animations) confirms an action and never delays or hides it.
- Effects respect the reduced motion and sound settings (AGENTS.md section 6.4).

## Cursed problems we know

|                          Promises in conflict                           |                                                                Our choice                                                                |
|-------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------|
| The classic simulation as players remember it, and new depth            | Classic mode is the default; new mechanics belong to the modern mode and can be switched off one by one (AGENTS.md sections 6.1 and 6.9) |
| A relaxed sandbox, and real danger                                      | The player decides: difficulty level and switchable disasters                                                                            |
| A simulation deep enough to surprise, and one the player can understand | Keep the depth, explain causes (query tool and advisors, AGENTS.md section 9)                                                            |
| The look players remember, and contemporary graphics                    | Two modes; classic is the default                                                                                                        |

## What we do not use

No pressure or habit tricks: no daily rewards, waiting timers, variable reward schedules for their own sake, or
interruptions that pull the player back. The game has no sales or retention goal that would justify them.
