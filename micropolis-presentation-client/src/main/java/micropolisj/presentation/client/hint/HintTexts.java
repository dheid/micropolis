package micropolisj.presentation.client.hint;

import java.util.ResourceBundle;
import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.notification.Notice;
import micropolisj.presentation.client.notification.NoticeKind;
import micropolisj.presentation.client.text.LocalizedBundle;
import org.jspecify.annotations.Nullable;

/** The texts of the hints, in the language of the player at the time they are read. */
final class HintTexts {
  private static final ResourceBundle STRINGS = new LocalizedBundle("strings.CityMessages");

  private HintTexts() {}

  static String detail(Hint hint) {
    return STRINGS.getString("hint." + hint.name() + ".detail");
  }

  static Notice notice(Hint hint, @Nullable CityLocation place) {
    return new Notice(
        STRINGS.getString("hint." + hint.name() + ".title"),
        "",
        detail(hint),
        "",
        NoticeKind.INFO,
        place,
        "");
  }
}
