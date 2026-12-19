# Energy and sustainability

What Micropolis takes from game industry guidance on energy use and environmental design. The binding rules are in
[Rules](#rules). Nothing here claims a measured saving or compliance with a program.

## Rules

The game runs for hours, often paused or in the background, so idle work costs most. AGENTS.md section 6.8 points here.

- No new periodic timer, animation or repaint that runs while nothing changes, the game is paused or the window is
  minimized.
- Saving energy that the player can notice, such as pausing in the background, is a persisted option.
- A change to the game loop or painting reports CPU load running, paused and minimized in the PR.
- New content about ecology, economy or technology is checked against the [pitfalls](#pitfalls-to-check-new-content-against-guide) below, and no
  problem is shown without something the player can do about it, because hopelessness makes players turn away.

## Sources

|                                                                                      Source                                                                                       |                              State                              |                                                                     How we use it                                                                      |
|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------|
| Microsoft, [Energy efficiency essentials](https://learn.microsoft.com/en-us/gaming/sustainability/xbox-game-energy-efficiency-essentials) (Xbox Developer Sustainability Toolkit) | Read; the page is archived, current copies are on docs.xbox.com | Main source of the rules below. GPU advice applies only with a GPU renderer; DirectX and console telemetry advice does not apply                       |
| IGDA Climate SIG, [Environmental Game Design Playbook](https://igda.org/sigs/climate/) (alpha, 2022)                                                                              | Contents, predictors and selected tactics read                  | Design of optional environmental mechanics                                                                                                             |
| IGDA Climate SIG, [The Game Developer's Guide to Sustainable Futures](https://igda.org/sigs/climate/) (version 1, 2026)                                                           | Read                                                            | Pitfalls to avoid when content touches ecology, economy or technology                                                                                  |
| Unity, [Ultimate guide to profiling](https://unity.com/resources/ultimate-guide-to-profiling-unity-games) and similar engine papers                                               | Only summaries seen                                             | Their general advice (set budgets, profile early and often) is already in [docs/PERFORMANCE.md](PERFORMANCE.md); engine-specific advice does not apply |

## Where a desktop city builder spends energy

A city builder runs for hours, often paused or in the background. The work that matters is the work done while nothing
needs to change on screen:

- Do not repaint what did not change, and do not repaint at all while the window is minimized.
- Timers run only while they have something to do.
- A paused game should be close to 0 % CPU.
- Faster simulation speeds are the player's choice; the default stays moderate.

State today: **Paused** stops the simulation timer and the blink timer of the map, a minimized window stops the blink
timer, and by default the game halts the simulation while it is minimized or another application is in front
(`IdlePause`).

Pausing changes what the player experiences, so it is an option that players can switch off, not a silent change of
behavior. It does not affect determinism: a paused game takes no simulation steps.

## GPU

On notebooks with two GPUs the game asks for the integrated one, because waking the discrete GPU for a 2D tile map costs
power. `IntegratedGraphics` sets Skiko's `skiko.gpu.priority` to `integrated` in the launcher, so that `java -jar` and the
packages behave alike; it applies to Metal and Direct3D, not to OpenGL on Linux. A player who wants the other GPU starts
with `-Dskiko.gpu.priority=discrete`. Not yet verified on a machine with two GPUs: which GPU the OS tools show, frame
rate and power. On macOS the system may also need `NSSupportsAutomaticGraphicsSwitching` in the `Info.plist`, which the
jpackage template lacks.

## Measuring

Compare the same city, speed and window size before and after a change, with JDK Flight Recorder (CPU load) or the
operating system's power tools, in three states: running, paused and minimized. Put the numbers into the PR.

## Project footprint

Short CI pipelines, cached dependencies, cancelled superseded runs ([SUPPLY_CHAIN.md](SUPPLY_CHAIN.md)) save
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
  and advisors, [ROADMAP.md](ROADMAP.md)).
- Never present a problem without something the player can do about it ([Rules](#rules)).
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
