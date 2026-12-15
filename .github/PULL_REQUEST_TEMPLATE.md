<!--
PR title = commit message on main (squash merge) and must follow Conventional Commits,
e.g. `fix: keep alpha channel of tiles` or `feat: add dark mode`. CI checks it.
Allowed types: feat, fix, perf, refactor, docs, test, build, ci, chore, revert (no `style`).
-->

## What and why

<!-- What does this change, and why? Screenshots/GIFs for anything visible. -->

Closes #<!-- issue number; use "Part of #…" if the issue stays open -->

## Checklist

- [ ] Everything the change affects was built, tested and checked locally (or the PR changes only Markdown): tests, formatting, PMD, SpotBugs, coverage gates (which commands: …)
- [ ] Test-driven: new or changed behavior has a test that was written first and failed without the change (how: …), one assertion per test
- [ ] State encapsulated, packages cohesive, coupling low, only needed packages exported; no `@VisibleForTesting` (split the class instead); Clean Code principles respected (AGENTS.md 5.3, 5.6)
- [ ] `micropolisj.gameplay` still has no dependency on `subsystem`, `presentation`, `java.awt`, `javax.swing` or another UI toolkit
- [ ] Old save files still load; same seed still gives the same city (or the change is deliberate and explained above)
- [ ] User-visible text is in the resource bundles for **all** languages (`# TODO translate` is fine)
- [ ] UI changes: keyboard, contrast, not color or sound alone; one primary action, consistent margins, labeled groups, short labels ([UI rules](../docs/UI_GUIDELINES.md#rules)) – or no UI change
- [ ] Gameplay, look or sound: makes the same moment more fluid or exciting, can be switched off where it is an aid or new rule, keeps the classic mode (graphics, sounds and music) in the original style ([game design rules](../docs/GAME_DESIGN.md#rules)) – or no such change
- [ ] New dependencies are justified here (license GPL-3.0 compatible)
- [ ] Docs updated if users or developers need to know (README, CONTRIBUTING, docs/)
- [ ] Boy Scout Rule: small cleanups on the way are in their own commit; CI run time did not get longer (or why)

<!-- Tested on: OS / how (installer, jar, mvnd) – and what you could NOT test. -->
