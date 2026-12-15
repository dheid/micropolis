<!--
Title = commit message on main (squash merge), Conventional Commits, at most 72 characters,
e.g. `fix: keep alpha channel of tiles`. Allowed types: feat, fix, perf, refactor, docs, test, build, ci,
chore, revert (no `style`). CI checks it.
Write for a reviewer who has not seen the issue: short sentences, exact names of classes, files and commands.
Delete hints and lines that do not apply; write "None" instead of leaving a section empty.
-->

## Summary

<!-- One to three sentences: what changes for players or developers, and why (the problem, not the diff). -->

Closes #<!-- issue number; "Part of #…" if the issue stays open -->

## Changes

<!-- One bullet per logical change, with the main classes or files. Screenshots before/after for anything visible. -->

-

## Review guide

<!-- Where to start reading, which part needs the closest look (risky logic, edge cases, threads), and which parts
are mechanical (moves, renames, formatting, generated) and can be skimmed. -->
- Start with:
- Look closely at:
- Mechanical, skim:

## Verification

<!-- AGENTS.md 5.4 and section 3. Say honestly what was not run. -->
- Test first: <!-- test name and how it failed before the change, e.g. "expected 120 but was 0" -->
- Commands: <!-- e.g. `mvnd -B verify -pl micropolis-gameplay -am` – all green, no warnings -->
- Manual check: <!-- OS, how started, what was tried -->
- Not verified: <!-- what could not be tested, and why -->

## Impact

<!-- Answer each with "No" or "Yes:" and one line of explanation. -->
- Changes how the game plays, looks or sounds ([game design rules](../docs/GAME_DESIGN.md#rules): classic mode unchanged? which experience improves?): No
- Changes the UI ([UI rules](../docs/UI_GUIDELINES.md#rules): keyboard only, contrast, not color or sound alone – how checked?): No
- Changes simulation results or golden masters: No
- Changes the save format or stored settings (old files still load?): No
- New or changed user-visible text (in all locales?): No
- New dependency (why, license GPL-3.0 compatible): No
- New suppression or baseline entry (why fixing is impossible, AGENTS.md 5.3b): No
- Changes `.github/`, plugins, `packaging/` or release (Scorecard, CI run time before/after): No

## Checklist

- [ ] Everything the change affects was built, tested and checked with zero failures and warnings (or only Markdown changed)
- [ ] Each new or changed behavior has a test that was written first, one assertion per test
- [ ] `micropolisj.gameplay` and `micropolisj.presentation.client` stay free of UI toolkits
- [ ] State encapsulated, no `@VisibleForTesting`, Clean Code (AGENTS.md 5.3, 5.6)
- [ ] Docs updated, stale statements corrected (README, CONTRIBUTING, docs/, AGENTS.md)
- [ ] Cleanups on the way are in their own commit

