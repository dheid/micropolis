# Design note of the homepage

The site feels like the homepage of a current game, not like a documentation site: large game art first, bold display
headings, dark full-width bands, few words per section and one call to action each. It has its own identity, built from
the Micropolis logo and the pictures of the game itself; it uses no artwork, logo, font or trade dress of a commercial
game (AGENTS.md, section 8). The task is [issue #4](https://github.com/dheid/micropolis/issues/4).

## Decisions

- **Generator: [Astro](https://astro.build)** without a theme. It writes static HTML without client JavaScript for
  content, allows a fully custom start page next to Markdown-based pages, needs no front matter (Spotless' Markdown
  formatter would break it), has an official sitemap integration and is updated by Dependabot (npm, with a committed
  `package-lock.json` and `npm ci`). Hugo and Jekyll were the alternatives: Hugo is a binary that Dependabot cannot
  update, Jekyll brings a Ruby toolchain. Starlight is a documentation theme and would have to be fought for the start
  page. Candidates and reasons are in [docs/LIBRARIES.md](../docs/LIBRARIES.md).
- **One source per fact**: the pages *Install and play*, *Accessibility*, *Code signing policy* and *Credits and
  license* are the sections of the [README](../README.md), rendered at build time by `src/lib/readme.mjs`; the
  trademark attribution in the footer is a paragraph of the same file. Contributing, security and the release notes link
  to GitHub instead of copying.
- **Downloads** come from the latest release, read from the GitHub API during the build (`src/lib/release.mjs`); the
  build fails if a file is missing, so no button is dead. `release.yml` starts the site workflow after publishing.
- **News** are written by hand for players in `src/news.json`, because the release notes are commit titles for developers. The site
  shows the newest entry with points up to the released version (`src/lib/news.mjs`) and links the release notes as the technical list. The page
  `/news/` lists all of them, each under an anchor such as `#v3.7.0`, with the day that [CHANGELOG.md](../CHANGELOG.md) names (none for
  versions before 2.1.0, which it does not list) and the release notes; a release that stayed a draft links its changelog section instead
  (`UNPUBLISHED` in `src/lib/news.mjs`). It is linked from the news on the start page and the footer, not from the header, which is for what
  a new visitor needs first.
- **Pictures** are drawn during the build, without Gradle, by the headless playtest in the JAR of the latest release (`scripts/generate-pictures.mjs`, from
  the sample cities and scenarios), so they always match the release and none is committed.
  Astro converts them to AVIF and WebP; the hero has a crop for narrow screens.
- **Screenshots** of the main window and its dialogs are committed in `src/screenshots/`, because the playtest cannot
  draw them and a player should see the real interface. Take them from the running game (`/play-check`) at twice the
  resolution (`-Dsun.java2d.uiScale=2`), in English (the language pictures of the start page in German and Japanese),
  and save them as lossless WebP after a change to the interface. The pictures of the map effects in the *modern-mode* chapter come from the real map composable drawn off screen with the GPU path forced on with `MapFilm` (one film per picture at the 32 pixels per tile of the modern pictures, effects switched on by the playtest; mostly Yokohama, the sprites in Joffburg, the fire in Kobe, the cars in Haight; `effect-shadows.webp` shows the classic mode), because Xvfb has no GL context for Skiko and the game then hides the GPU effects. The captions of the manual are in `src/lib/shots.mjs`
  and `src/components/Shot.astro` shows them. The `showcase-*.webp` of the start page and the README are drawn the same way (Kobe and Kowloon, night with `NIGHT_LOOK`, `NIGHT_LIGHTS` and `WATER_MIRROR`, dusk with the day light at 18:30); `settings.webp` is the real `SettingsContent` drawn off screen at twice the density with the page *Modern Mode Effects* open (`runSkikoComposeUiTest`, GPU flag on, so that no note says "Drawn More Simply Here"). The `graphics-*.webp` of the *New graphics* section are drawn the same way with `MapFilm`, but at the 32 pixels per tile of the modern pictures and then doubled in whole pixels: Boston (`harbor`), Kamakura (`modern`, `classic` and `airport`), Rio de Janeiro (`power`), Happy Isle (`homes`) and Haight (`night`, at 23 o'clock), each after a few hundred steps with paid roads and without disasters, so that ships, planes and cars are under way; the haze of the pollution is off. `classic` and `modern` show the same tiles after the same step, so retake them together. The numbered markers on the main window are not in the committed
  `window.webp`: `scripts/generate-pictures.mjs` draws them on a copy (`window-annotated.png`, shared by all languages)
  from the positions in `src/lib/windowMarkers.mjs`, and the legend per language is `LEGENDS` in `src/lib/shots.mjs`
  (English where a language has none). After retaking `window.webp`, move the markers and run `npm run pictures --
  --placeholders` to look at the result. Keep the screenshots lossless WebP; the only other binary files are the clips in `src/clips/` (see the *Modern mode* section of the start page).
- **Manual**: a hub and seven chapters under `/manual/` and, translated, under `/<language>/manual/` (`de`, `pt-br` …). The text of every page
  is the Astro file `src/manual/<language>/<chapter>.astro`; `src/pages/` only holds the routes, and `src/lib/manual.mjs` the chapter and
  language lists. English is the source and the fallback, and `npm test` fails when a language lacks a chapter or changes a heading,
  table, link or picture. The chapters are written from the engine code and reached from the *Guide* link of the header. The tool icons are the
  flat icons of the game, imported from `micropolis-foundation` at build time (`src/lib/toolIcons.mjs`), so they are
  neither copied nor shipped with the game. Astro's HTML compression drops a line
  break between text and an inline element (`<a>`, `<em>`, `<kbd>`) and glues the words together, so such an element stays
  on the line of the word before it.
- **Versions**: `/versions/` compares the versions of Micropolis fairly, also where another one fits better (browser, Android),
  because players and assistants otherwise find old downloads and call the game discontinued. The states are checked by hand and
  carry their month; the origin is told in short there and in full in [docs/HISTORY.md](../docs/HISTORY.md). The commercial title is
  not used, because the terms of the GPL release forbid it to derivatives. It is linked from the FAQ and the footer.
- **Structured data**: `src/lib/structuredData.mjs` describes the game for search engines (schema.org); its download is the section
  with all systems.
- **Address**: `https://micropolis.daniel-heid.de` (maintainer decision), set once in `site.config.mjs`, and every internal link goes through `sitePath()`. Section 4 of the
  [Micropolis Public Name License](../MicropolisPublicNameLicense.md) says the name must not be used in domain names or
  subdomains, which is why the issue ruled a custom domain out; the maintainer decided otherwise and carries that risk.
- **Privacy**: no cookies, no web storage, no analytics and no request to another host; fonts, scripts and pictures are
  self-hosted. The inline scripts (preselecting the visitor's system, enabling the gallery buttons, closing
  the mobile menu after a choice) store and send nothing, and every link works without them.

## Colors

Dark backgrounds in three shades alternate between the bands; accents come from the zones of the game: green
(residential) for downloads and primary buttons, blue (commercial) for frames and links, yellow (industrial) for
highlights and the community band. Contrast ratios are WCAG 2.x, computed from the final colors (AA: 4.5 : 1 for text,
3 : 1 for large text and controls).

|       Token       |   Value   |             Used for              |
|-------------------|-----------|-----------------------------------|
| `--bg-near-black` | `#0b0d10` | header, footer, hero box          |
| `--bg-dark`       | `#12161b` | bands (start, content pages)      |
| `--bg-charcoal`   | `#1c2229` | alternating bands, cards          |
| `--text`          | `#eef2f6` | body text and headings            |
| `--text-muted`    | `#b4bfca` | secondary text                    |
| `--link`          | `#7cc0ff` | links                             |
| `--green`         | `#43d65c` | primary button, outline, accent   |
| `--green-text`    | `#06140a` | text on green                     |
| `--yellow`        | `#f2c230` | accent button, community band     |
| `--yellow-text`   | `#17120a` | text on yellow, buttons on yellow |
| `--blue`          | `#5aa9ff` | picture frames                    |
| `--focus`         | `#ffffff` | focus ring, 3 px                  |

|                         Pair                         |                       Contrast |
|------------------------------------------------------|-------------------------------:|
| text on near black / dark / charcoal                 |             17.3 / 16.1 / 14.2 |
| muted text on near black / dark / charcoal           |               10.4 / 9.7 / 8.6 |
| link on dark / charcoal                              |                      9.4 / 8.3 |
| green text on near black / dark                      |                     10.2 / 9.5 |
| green text on the detected download card (`#0f2615`) | text 14.3, link 8.3, muted 8.6 |
| dark text on green button                            |                            9.9 |
| dark text on yellow                                  |                           11.1 |
| text on the dark buttons of the yellow band          |                           16.6 |
| yellow on charcoal / dark                            |                     9.6 / 10.8 |
| blue frame on dark / charcoal (graphics, 3 : 1)      |                      7.4 / 6.5 |

Color is never the only carrier of information: buttons say what they do, the detected system is also first in the
list, and the cards have text labels.

## Typography

- **Display**: [Press Start 2P](https://fonts.google.com/specimen/Press+Start+2P) (SIL Open Font License 1.1, copyright
  2012 The Press Start 2P Project Authors), a pixel font that matches the tiles of the game, in upper case, only for
  headings, navigation and buttons. It comes from the npm package `@fontsource/press-start-2p`, is bundled as WOFF2 by
  the build, preloaded and shown with `font-display: swap`.
- **Body**: the system font stack (`system-ui`, Segoe UI, Roboto …), so nothing has to be loaded. Body text is 16 px
  or larger and zooms to 200 %; headings scale with `clamp()`.

## Buttons, cards and pictures

- Buttons are solid, rectangular and beveled (a lighter top and left edge, a darker bottom and right edge, inverted when
  pressed), upper case with a chevron, at least 44 px high; the focus ring is a 3 px white outline.
- Cards are square pictures with a title, one line and a row of labels; they lift by 4 px on hover (not under
  `prefers-reduced-motion`).
- The pictures and screenshots come at twice the resolution of the game (whole pixels) and shrunk smoothly by the browser,
  because `image-rendering: pixelated` drops pixels unevenly at other sizes; only the footer strip and the tool icons
  use it. The frames of the spotlight pictures glow in the blue of the commercial zones.
- Nothing moves on its own: no carousel, no parallax, no animation. The gallery is a CSS scroll-snap strip that works
  with keyboard, touch and wheel; its buttons appear only with JavaScript.

## Section pattern of the start page

1. **Sticky header**: logo and name, *Play*, *Features*, *Guide*, *Community*, and an outlined *Download* button; below
   52 rem the navigation is a `<details>` menu. The code signing policy is no menu item.
2. **Hero**: full-width city picture (crop for narrow screens), a solid box at the lower left with the pitch, the
   primary button *Download for <system>* (a plain *Download Micropolis* without JavaScript), *All downloads* and
   *Watch the trailer* (a plain link to YouTube, never an embedded player, because the site contacts no other host).
3. **New graphics**: a near-black band that shows the redrawn pictures of the modern mode: one place in the classic and in
   the modern look side by side (stacked below 52 rem; no slider, so that both are visible without JavaScript, keyboard or
   pointer), a wide picture of a harbor, four close views, a row of the new tool buttons and a button to the manual, which
   says how to switch the look.
4. **Discover the game**: four picture cards linking to the matching answer in the FAQ or the guide.
5. **Modern mode**: a near-black band with four framed pictures of the map effects (`showcase-*.webp` and two of the
   `effect-*.webp` of the manual, drawn off screen as described under *Screenshots*), four videos of the effects and a
   button to the manual chapter. The videos in `src/clips/` are written by `node scripts/generate-clips.mjs --publish`
   (with a still picture each, and the animated WebP that the README shows); they load and play only when the visitor
   starts them.
6. **Spotlight blocks**: the news for players from `src/news.json`, with a plain link to all news beside the button, and *Ten languages*, alternating, in a framed
   picture.
7. **Downloads**: one card per system with file types, size and requirement, the detected system first; notes on Java,
   SmartScreen and Gatekeeper and on verifying a download; below them the *Code signing policy*, rendered from the README.
8. **Gallery**: six generated pictures in a scroll-snap strip and a button to the trailer on YouTube.
9. **Community band** in yellow: a star and the source code on GitHub, good first issues, report a problem.
10. **Footer**: trademark attribution, link columns (*Game*, *Help*, *Project*, *Legal*), the latest version and a strip of
    the game's own tiles.

## Checks

`npm run check-links` (linkinator, internal links and fragments; no word glued to a link or code element) runs in the
workflow; Lighthouse, keyboard use and the network and storage panels were checked by hand, the results are in the pull
request.
