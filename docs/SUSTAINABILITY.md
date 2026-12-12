# Energy and sustainability

What Micropolis takes from game industry guidance on energy use and environmental design. The binding rules are in
[AGENTS.md](../AGENTS.md) section 6.8. Nothing here claims a measured saving or compliance with a program.

## Sources

|                                                                                      Source                                                                                       |                              State                              |                                                            How we use it                                                             |
|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------|
| Microsoft, [Energy efficiency essentials](https://learn.microsoft.com/en-us/gaming/sustainability/xbox-game-energy-efficiency-essentials) (Xbox Developer Sustainability Toolkit) | Read; the page is archived, current copies are on docs.xbox.com | Main source of the rules below. GPU advice applies only with a GPU renderer; DirectX and console telemetry advice does not apply     |
| IGDA Climate SIG, [Environmental Game Design Playbook](https://igda.org/sigs/climate/) (alpha, 2022)                                                                              | Contents, predictors and selected tactics read                  | Design of optional environmental mechanics                                                                                           |
| IGDA Climate SIG, [The Game Developer's Guide to Sustainable Futures](https://igda.org/sigs/climate/) (version 1, 2026)                                                           | Read                                                            | Pitfalls to avoid when content touches ecology, economy or technology                                                                |
| Unity, [Ultimate guide to profiling](https://unity.com/resources/ultimate-guide-to-profiling-unity-games) and similar engine papers                                               | Only summaries seen                                             | Their general advice (set budgets, profile early and often) is already in AGENTS.md section 7; engine-specific advice does not apply |

## Where a desktop city builder spends energy

A city builder runs for hours, often paused or in the background. The work that matters is the work done while nothing
needs to change on screen:

- Do not repaint what did not change, and do not repaint at all while the window is minimized.
- Timers run only while they have something to do.
- A paused game should be close to 0 % CPU.
- Faster simulation speeds are the player's choice; the default stays moderate.

State today: **Paused** stops the simulation timer, but the game keeps simulating when the window is minimized or
loses focus, and the blink timer of the map keeps firing while paused. These are roadmap items (AGENTS.md section 9).

Pausing changes what the player experiences, so it is an option that players can switch off, not a silent change of
behavior. It does not affect determinism: a paused game takes no simulation steps.

## Measuring

Compare the same city, speed and window size before and after a change, with JDK Flight Recorder (CPU load) or the
operating system's power tools, in three states: running, paused and minimized. Put the numbers into the PR.

## Project footprint

Short CI pipelines, cached dependencies, cancelled superseded runs (AGENTS.md section 8.1) save
energy as well as time. The size of the JAR is not a concern in general, so it
is no reason against a library or an asset.

## Environmental themes in the game

The classic simulation already models pollution, power plants and taxes. Its behavior stays as it is (AGENTS.md
section 6.1). New environmental content is a gameplay change: optional, documented and agreed in an issue first.
Neither IGDA document asks every game to take up these themes. The points below are our own summary of them.

### Design (Playbook)

The Playbook names four predictors of pro-environmental behavior: knowledge, attitude, perceived self-efficacy and
hope. What that means for a city builder:

- Show causes: a player should be able to see why a place is polluted and what follows from it (planned query tool
  and advisors, AGENTS.md section 9).
- Never present a problem without something the player can do about it; hopelessness makes players turn away.
- Let trade-offs come from the rules and conflicting goals rather than from lecturing text.
- Important information belongs in the game itself, not in a text overlay that is easy to skip.
- Rewards must not be exploitative. Deliberate discomfort and scenarios that cannot be won need special care; we use
  neither to push a message.

### Pitfalls to check new content against (Guide)

- Nature or resources shown as endless, or nature only as an enemy.
- Power or technology that solves a problem at no cost.
- Replacing whole districts with new "green" buildings at no material cost.
- Sustainability shown as individual duty, as a step back into the past, or as a problem-free utopia.
- Sustainable futures that only work under a strong leader or after a collapse has removed most people and rules.

### Reuse

The Playbook may be reproduced for non-profit purposes with acknowledgement of the source, but not sold: Whittle et
al., *The Environmental Game Design Playbook*, IGDA Climate SIG, 2022. We found no license statement in the Guide.
Do not copy text or artwork of either into the game.
