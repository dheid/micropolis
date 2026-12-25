# 🌍 Translating Micropolis

Currently available: English (default), Bengali (`bn`), German (`de`), Spanish (`es`), French (`fr`), Hindi (`hi`),
Japanese (`ja`), Brazilian Portuguese (`pt_BR`), Swedish (`sv`) and Simplified Chinese (`zh_CN`). Spanish, Portuguese,
Chinese, Hindi and Bengali were translated by an AI and still need the review of a native speaker.
The game picks the language of the operating system, falls back to English, and can be switched in
**Game → Settings**.

Adding a language needs no Java knowledge – only a text editor and a pull request.

## How

1. Find the [ISO 639-1 code](https://en.wikipedia.org/wiki/List_of_ISO_639-1_codes) of your language, lower case (`it`, `pl`, `nl` …).
2. Fork the repository, then copy every `*.properties` file in `micropolis-presentation-client/src/main/resources/strings` without a language suffix
   and give the copy your code. This does it for Italian:

   ```bash
   export language_code=it
   cd micropolis-presentation-client/src/main/resources/strings
   for f in $(ls *.properties | grep -v '_'); do cp "$f" "${f%.properties}_$language_code.properties"; done
   ```
3. Translate the values (right of the `=`), never the keys. Keep placeholders such as `{0}` and
   HTML tags as they are. Prefer short, plain
   wording: text must stay readable in the game. Files are UTF-8, so umlauts and accents can be typed directly.
   There are six bundles: `GuiStrings` (menus, dialogs), `CityMessages` (news ticker),
   `CityStrings` (budget, evaluation), `StatusMessages`, `CityNames`, the parts of the names of generated cities, and `ScoreNames`, the words of the public
   names in the online lists. Do not translate the last two: write parts that make names of towns in your language, and
   friendly words that fit together in every pair, as the comments in the files explain.
4. Try it: `./gradlew shadowJar` ([setup](../CONTRIBUTING.md#2-set-up-your-machine)), then `java -Duser.language=it -jar build/libs/micropolis-*.jar` (or choose the language in
   the settings, which wins over `-Duser.language`).
   Fonts come from the system, the game ships none, so check that your script is drawn and not shown as empty boxes.
   The file dialog is the one of the system (`CityFileDialog`), so the game cannot translate it.
5. Add your code to `BundleCompletenessTest` and to the language list in `SettingsChoices`.
6. Open a pull request titled `feat: add Italian translation`.
   Every offered language has to be complete; the build fails on a missing or empty text
   and on a mnemonic (`*.key`) used twice in one menu or dialog.

## For developers

New user-visible text goes into the English bundle **and** into every existing language file; the rule for text you
cannot translate (`# TODO translate`) is in [AGENTS.md section 4](../AGENTS.md#4-definition-of-done). Translators find
such keys with a quick search.

## The manual

The [player manual](https://micropolis.daniel-heid.de/manual/) on the website is translated into the languages of the game; the game's *Manual*
button opens the one for the language of the game, and English where there is none. Its pages are Astro files in
`website/src/manual/<language>/` (`pt-br` and `zh-cn` in lower case, as in the address), next to English, the source:

- `meta.mjs`: the name of the language, the titles and summaries of the chapters and the few words around them.
- `index.astro` (the hub) and one file per chapter: `getting-started`, `controls`, `mechanics`, `world`, `modern-mode`, `how-it-thinks`, `tips`.

To translate or improve a language, copy the English folder, translate the text and add the language to `src/lib/manual.mjs` and to
`ManualAddress`:

1. Use the words the game shows: menus and tools from `GuiStrings_<code>`, budget and evaluation from `CityStrings_<code>`,
   scenarios from `CityMessages_<code>`.
2. Keep everything that is not text: tags, `id` anchors, `manual('…')` link targets, `<ToolIcon>` and `<Picture>`, the key names in
   `<kbd>`, and every number and rule. Do not add, remove or reorder sections, table rows or pictures.
3. A passage that cannot be translated reliably stays English with `{/* TODO translate */}` above it.
4. `cd website && npm test` checks that the language has the same chapters, headings, links, tables and pictures as English and that
   no page is still a copy of the English one; `npm run build` shows the result at `/<language>/manual/`.

The manual chapters were translated by an AI and need the review of native speakers in every language; corrections are welcome.
