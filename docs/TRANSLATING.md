# 🌍 Translating Micropolis

Currently available: English (default), German (`de`), French (`fr`), Japanese (`ja`) and Swedish (`sv`).
The game picks the language of the operating system, falls back to English, and can be switched in
**Options → Settings**.

Adding a language needs no Java knowledge – only a text editor and a pull request.

## How

1. Find the [ISO 639-1 code](https://en.wikipedia.org/wiki/List_of_ISO_639-1_codes) of your language, lower case (`es`, `it`, `pl` …).
2. Fork the repository, then copy every `*.properties` file in `micropolis-gui/src/main/resources/strings` without a language suffix
   and give the copy your code. This does it for Spanish:

   ```bash
   export language_code=es
   cd micropolis-gui/src/main/resources/strings
   for f in $(ls *.properties | grep -v '_[a-z][a-z]\.properties'); do cp "$f" "${f%.properties}_$language_code.properties"; done
   ```
3. Translate the values (right of the `=`), never the keys. Keep placeholders such as `{0}` and
   HTML tags as they are. Prefer short, plain
   wording: text must stay readable in the game. Files are UTF-8, so umlauts and accents can be typed directly.
   There are four bundles: `GuiStrings` (menus, dialogs), `CityMessages` (news ticker),
   `CityStrings` (budget, evaluation) and `StatusMessages`.
4. Try it: `mvnd package` ([setup](../CONTRIBUTING.md#2-set-up-your-machine)), then `java -Duser.language=es -jar target/micropolis-*.jar` (or choose the language in
   the settings, which wins over `-Duser.language`).
5. Add your code to `BundleCompletenessTest` and to the language list in `SettingsPanel`.
6. Open a pull request titled `feat: add Spanish translation`.
   Every offered language has to be complete; the build fails on a missing or empty text.

## For developers

New user-visible text goes into the English bundle **and** into every existing language file; the rule for text you
cannot translate (`# TODO translate`) is in [AGENTS.md section 4](../AGENTS.md#4-definition-of-done). Translators find
such keys with a quick search.
