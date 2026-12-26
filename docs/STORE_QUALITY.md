# Store quality check

Whether the game meets the [store quality rules](UI_GUIDELINES.md#store-quality-rules) (AGENTS.md 6.6), point by point:
what is confirmed and how, what a person has to check on a real machine, and which issue tracks every gap. Update the
table when a point changes; a failure gets an issue and a link here.

Checked on 2026-12-15 against version 2.4.1.

## Result

|   Point   |                                                                                                                                                                                                                                                                          Result                                                                                                                                                                                                                                                                          |
|-----------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Start     | Installers bring their own runtime and start without further downloads (smoke test, every platform). Without a display the game prints one localized sentence to standard error and exits with code 1 (`DisplayRequirement`, logged through SLF4J).                                                                                                                                                                                                                                                                                                      |
| Stability | Simulation and autosave use no wall-clock catch-up, so no burst is expected after sleep; confirmed on Windows, macOS and Linux open: [#648](https://github.com/dheid/micropolis/issues/648)                                                                                                                                                                                                                                                                                                                                                              |
| Saves     | Atomic saving (`AtomicFile`), and replacing a file asks first (`UserPrompts.confirmReplace`)                                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| Exit      | Quit calls `System.exit` after the window is closed. Linux: the smoke test checks that no process stays; Windows and macOS: [#647](https://github.com/dheid/micropolis/issues/647)                                                                                                                                                                                                                                                                                                                                                                       |
| Updates   | Windows: all MSIs share one upgrade code and the MSI removes the previous version (see below), which every release checks on the runner before it is attached. Other platforms: the package manager replaces the package                                                                                                                                                                                                                                                                                                                                 |
| System    | No auto-start code exists; the only external program the game starts is a read-only screen size query (`DisplayScaling`). Linux: the smoke test checks the package for auto-start entries and that uninstalling removes all files; Windows and macOS: [#647](https://github.com/dheid/micropolis/issues/647)                                                                                                                                                                                                                                             |
| Errors    | Messages come from the bundles; see the localization rules in [UI_GUIDELINES.md](UI_GUIDELINES.md)                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| Honesty   | System requirements are named in the [README](../README.md#system-requirements)                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| Languages | `BundleCompletenessTest` fails the build when a shipped language misses a key                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| Display   | Part of [#149](https://github.com/dheid/micropolis/issues/149)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           |
| Privacy   | The only network access is a problem report the player has read and sends (`HttpReportService`, #176), the check for a newer release the player starts in the Help menu or allowed once for the start (`HttpReleaseSource`, #178, `StartupUpdates`, #179) and the online highscore lists, which the player switches on and which send a result only when the player publishes it (`HttpScoreService`, `score.reading`, `score.publishing`); web addresses are only opened in the browser, on a click (`AboutContent`, `NewCityContent`, `ProblemReport`) |

## What the build checks

`packaging/smoke-test.sh` runs after packaging on every platform (workflow `package.yml`). It installs the package and
starts the game. On Linux it installs the deb package from a signed APT repository built from it (as the website
publishes it), after a placeholder of the old package name `micropolis`, and also checks that:

- the package replaced our old `micropolis` package (2.x) and leaves Ubuntu's `micropolis` (0.0.x) installable,
- no process of the installation stays after the game was stopped,
- the package registers no auto-start entry (XDG autostart, systemd unit, cron job),
- uninstalling removes every file of the package.

On macOS it also unpacks the portable archive and checks that its programs are executable and its signature is intact.

If the AppImage was built too, the smoke test starts it without FUSE and checks that it carries its update information.

**Windows update.** jpackage derives the MSI's upgrade code from the application name, so it never changed: the MSIs of
2.6.0, 2.6.1 and 3.1.0 all carry `{C686997E-42BF-3D49-A7E1-262088D14791}` (read with the Windows Installer API on
2026-12-20), and the `Upgrade` table with the action `RemoveExistingProducts` makes a newer MSI replace an older one.
Each release build runs [`packaging/check-msi-upgrade.ps1`](../packaging/check-msi-upgrade.ps1) in the Windows job of
`package.yml` before the files are attached: silent install of the previous release's MSI, silent install of the new one
over it (exactly one `Micropolis` entry with the new version must remain), silent uninstall (no entry may remain). The
step first runs at the next release; a failure stops the release before its files are attached. Pull request runs skip
it to stay fast. Do not run the script on a PC that has the game installed.

The snap (`snap/snapcraft.yaml`) goes through the Snap Store's own review tools (`review-tools.snap-review`), and
`packaging/smoke-test.sh <file.snap>` checks what the App Center shows (`packaging/check-metadata.sh`), installs it,
starts it, opens About, which draws its title with Compose, and checks that Skiko unpacked its library into the data of the snap, that AppArmor denied the profile of the game nothing but the probes of the JVM and the JDK (`JVM_PROBES` in the script; a denied socket is none of them, so a missing plug `network` fails the test without a request to a server) and that no process stays after it was stopped. snapd removes all its files on `snap remove`.

### The Flatpak for Flathub

No workflow builds `packaging/flatpak/` and it is not published yet ([#692](https://github.com/dheid/micropolis/issues/692)).
Checked by hand on 2026-12-26 with the files of the release 3.12.0 and the runtime 26.08, on Ubuntu with an NVIDIA
driver ([commands](../CONTRIBUTING.md#6-releases-maintainers)):

- it builds and installs, and `flatpak-builder-lint` reports nothing for the manifest and the repository,
- it starts on a virtual X server, where Skiko draws in software, a city can be founded and run, the file dialog for
  saving opens, and **Quit** ends every process of the game,
- settings, autosaves, the archive of loaded classes and Skiko's library land in `~/.var/app/io.github.dheid.micropolis`,
- Java Sound opens the default output and reaches the sound server of the desktop.

Not checked: a real Wayland or X11 desktop (GPU drawing, icon and name of the window), what one hears, saving and
loading a city through the file dialog, links that open in the browser, and saving power and pausing behind the lock
screen in the sandbox.

## What a person has to check

A runner cannot sleep, so these checks need a real machine (Windows 11, macOS on Apple Silicon, a GNOME Linux
desktop). Record system, date and result here, and file an issue for every failure.

|             Check              |    Windows     | macOS | Linux |
|--------------------------------|----------------|-------|-------|
| Sleep and resume, game running | ok, 2026-12-16 | open  | open  |
| Sleep and resume, game paused  | ok, 2026-12-16 | open  | open  |
| Sleep and resume, dialog open  | ok, 2026-12-16 | open  | open  |

Windows 11, standby S3, game built from main at 2.6.1:

- Running at the fastest speed, 90 s asleep: the date did not jump, and the game went on at the same speed once it was
  back in front. Behind the lock screen it stays halted by "pause in the background".
- Paused: the date did not change. The machine woke after only 6 and 10 s; the maintainer accepted this as confirmed.
- Budget dialog open, 90 s asleep: the date did not jump and the game still repainted; closing the dialog afterwards was
  not tried.

Tracked in [#648](https://github.com/dheid/micropolis/issues/648).

### Screen readers

The Compose tests (`runComposeUiTest`) check names, roles and descriptions, but not what reaches the system. A person has
to listen to the running game with each screen reader: the tools, the speeds, funds, date and population, the demand,
the graphs (newest value and course of each shown curve), the map with its role and the tile under the keyboard cursor
(arrow keys), the mini map and the budget sliders. Compose Desktop has no screen reader support on Linux ([MIGRATION.md](MIGRATION.md)), so only Windows and macOS are checked. Record the result here and file an issue for every failure.

|       Screen reader        | Result |                       Tracked in                       |
|----------------------------|--------|--------------------------------------------------------|
| NVDA or Narrator (Windows) | open   | [#145](https://github.com/dheid/micropolis/issues/145) |
| VoiceOver (macOS)          | open   | [#145](https://github.com/dheid/micropolis/issues/145) |

