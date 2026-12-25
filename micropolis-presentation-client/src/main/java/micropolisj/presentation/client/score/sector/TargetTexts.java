package micropolisj.presentation.client.score.sector;

import java.text.MessageFormat;
import micropolisj.presentation.client.text.GuiStrings;

/** The patterns of the rows of a challenge. */
final class TargetTexts {

  private TargetTexts() {}

  static String worded(String key, Object... arguments) {
    String pattern = GuiStrings.STRINGS.getString(key);
    // only a text with placeholders is a pattern; in any other one an apostrophe stays
    return arguments.length == 0 ? pattern : MessageFormat.format(pattern, arguments);
  }
}
