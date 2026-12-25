package micropolisj.presentation.client.score.comparing;

import java.text.MessageFormat;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** The texts of the view of the online lists. */
final class Wording {

  private Wording() {}

  static String text(String key, Object... arguments) {
    String pattern = GuiStrings.STRINGS.getString(key);
    // only a text with placeholders is a pattern; in any other one an apostrophe stays
    return arguments.length == 0 ? pattern : MessageFormat.format(pattern, arguments);
  }

  static String number(long value) {
    return LocalizedNumbers.number(value);
  }
}
