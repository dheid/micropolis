# 🌍 Translating Micropolis

Currently available: English (default), Bengali (`bn`), German (`de`), Spanish (`es`), French (`fr`), Hindi (`hi`),
Japanese (`ja`), Brazilian Portuguese (`pt_BR`), Swedish (`sv`) and Simplified Chinese (`zh_CN`). Spanish, Portuguese,
Chinese, Hindi and Bengali were translated by an AI and still need the review of a native speaker.
The game picks the language of the operating system, falls back to English, and can be switched in
**Options → Settings**.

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
   There are four bundles: `GuiStrings` (menus, dialogs), `CityMessages` (news ticker),
   `CityStrings` (budget, evaluation) and `StatusMessages`.
4. Try it: `mvnd package` ([setup](../CONTRIBUTING.md#2-set-up-your-machine)), then `java -Duser.language=it -jar target/micropolis-*.jar` (or choose the language in
   the settings, which wins over `-Duser.language`).
   Fonts come from the system, the game ships none, so check that your script is drawn and not shown as empty boxes.
   Java's file chooser and message boxes are not translated into every language; for one it lacks, add
   `SwingStrings_<code>.properties` to `micropolis-subsystems/src/main/resources/strings` with the keys listed in `SwingTexts`.
5. Add your code to `BundleCompletenessTest` and to the language list in `SettingsPanel`.
6. Open a pull request titled `feat: add Italian translation`.
   Every offered language has to be complete; the build fails on a missing or empty text
   and on a mnemonic (`*.key`) used twice in one menu or dialog.

## For developers

New user-visible text goes into the English bundle **and** into every existing language file; the rule for text you
cannot translate (`# TODO translate`) is in [AGENTS.md section 4](../AGENTS.md#4-definition-of-done). Translators find
such keys with a quick search.
