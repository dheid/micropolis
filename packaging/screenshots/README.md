# Screenshots

The screenshots that software centers show for Micropolis, listed in the AppStream metadata
(`packaging/linux/io.github.dheid.micropolis.metainfo.xml`) by their stable URLs on `main`. They were taken from the
game itself, with the sample cities Kowloon and Kobe in the modern mode, and are licensed under the GPL-3.0 like the rest of the
repository.

To retake them, run `/play-check` in Claude Code (`.claude/skills/play-check/`): English locale, interface size 100 %,
main window 1280 × 720 pixels, `city.png` right after opening Kowloon, `overlay.png` with the traffic density overlay
after a simulated year, `budget.png` with the budget window over the city after a few simulated years, `disaster.png`
with the monster in the sample city Kobe, its notices closed, and `night.png` with the harbor of Kobe after choosing night with the moon button of the toolbar, with the effects
*Night Look*, *Street Lamps at Night* and *Lights Mirrored in Water* on. Keep the
names, because the URLs in the metadata and in the stores point to them, and each picture below 1 MB
(the Snap Store takes up to 2 MB).

The effects of the modern mode need OpenGL, which Skiko does not get under Xvfb. A headless GNOME Shell with a nested
Xwayland has it and shows the window without a title bar, on no real screen: start
`dbus-run-session -- gnome-shell --headless --wayland --virtual-monitor 1600x1000` with a home and an
`XDG_RUNTIME_DIR` of its own and without `DISPLAY` and `WAYLAND_DISPLAY`, then
`WAYLAND_DISPLAY=wayland-0 Xwayland :178 -geometry 1280x720 -ac` with the same `XDG_RUNTIME_DIR`, and then the game with
`DISPLAY=:178`. The log of the game must say `Renderer: OPENGL`.

`banner.png` is the *Featured banner* of the Snap Store (3:1, 720 × 240 to 4320 × 1440 pixels, at most 2 MB), without text
because the store writes the name beside it. It is a frame of a film of the headless playtest
([Films](../../docs/PLAYTESTING.md#films)): the sample city Yokohama after 60 steps, then
`{"command":"film","steps":2,"name":"banner","x":58,"y":54,"width":45,"height":15,"zoom":48,"fps":4,"time":"15:30"}`, and
the second frame taken out of the MP4 with `ffmpeg`.

The Snap Store (and so the Ubuntu App Center) does not read these files: after retaking them, upload the five pictures
and the banner again on the listing page on snapcraft.io, which takes five screenshots at most ([CONTRIBUTING.md](../../CONTRIBUTING.md), releases).
