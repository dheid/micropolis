## What and why

<!-- What changes, and why (the problem, not the diff). Screenshots for anything visible. -->

Closes #<!-- n; "Part of #…" if the issue stays open -->

## Checklist

- [ ] Everything the change affects was built, tested and checked locally (commands: …)
- [ ] Test-driven: tests written first and failed without the change (how: …), one assertion per test
- [ ] State encapsulated, packages cohesive, no `@VisibleForTesting`, Clean Code (AGENTS.md 5.3, 5.6)
- [ ] `micropolisj.gameplay` has no dependency on `subsystem`, `presentation`, `java.awt`, `javax.swing`
- [ ] Old saves still load, same seed gives the same city (or deliberate and explained above)
- [ ] User-visible text is in the bundles of all locales
- [ ] UI: keyboard, contrast, not color or sound alone – or no UI change
- [ ] Gameplay, look or sound follows the game design rules – or no such change
- [ ] New dependencies justified (license GPL-3.0 compatible) – or none
- [ ] Docs updated (README, CONTRIBUTING, docs/, AGENTS.md)
- [ ] Boy Scout cleanups in their own commit; CI run time not longer

Not tested: <!-- what could not be tested, OS / how -->
