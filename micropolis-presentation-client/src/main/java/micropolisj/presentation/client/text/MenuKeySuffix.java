package micropolisj.presentation.client.text;

import java.util.regex.Pattern;

/**
 * Some languages give a text of a menu the letter of its menu key, such as (M), which does not
 * belong where the text is shown anywhere else.
 */
public final class MenuKeySuffix {

  private static final Pattern SUFFIX = Pattern.compile("\\s*\\([A-Z]\\)$");

  private MenuKeySuffix() {}

  /** The {@code text} of a menu as it reads outside of the menu. */
  public static String removedFrom(String text) {
    return SUFFIX.matcher(text).replaceFirst("");
  }
}
