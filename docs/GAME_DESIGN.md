# Game design and enjoyment

What Micropolis takes from established game design literature to stay engaging, exciting, fun, pleasant and
beautiful. The binding rules are in [AGENTS.md](../AGENTS.md) section 6.9; this guide gives the background and the
questions to ask. The summaries are our own words, written from general knowledge of these works, not from a fresh
reading; check the source before quoting one.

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
- **Beauty**: does it look and sound like the rest of the game, and stay readable?

## Game feel

- Input is answered at once (AGENTS.md section 6.3: within 100 ms); previews show the result before it is applied.
- Polish (sound, small animations) confirms an action and never delays or hides it.
- Effects respect the reduced motion and sound settings (AGENTS.md section 6.4).

## Cursed problems we know

|                          Promises in conflict                           |                                     Our choice                                      |
|-------------------------------------------------------------------------|-------------------------------------------------------------------------------------|
| The classic simulation as players remember it, and new depth            | Classic behavior is the default; new mechanics are optional (AGENTS.md section 6.1) |
| A relaxed sandbox, and real danger                                      | The player decides: difficulty level and switchable disasters                       |
| A simulation deep enough to surprise, and one the player can understand | Keep the depth, explain causes (query tool and advisors, AGENTS.md section 9)       |

## What we do not use

No pressure or habit tricks: no daily rewards, waiting timers, variable reward schedules for their own sake, or
interruptions that pull the player back. The game has no sales or retention goal that would justify them.
