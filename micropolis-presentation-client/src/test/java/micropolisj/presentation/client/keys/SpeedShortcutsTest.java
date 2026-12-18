package micropolisj.presentation.client.keys;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

class SpeedShortcutsTest {

  private static List<Shortcut> shortcuts(Predicate<String> entry) {
    return STRINGS.keySet().stream()
        .filter(key -> key.endsWith(".shortcut"))
        .filter(entry)
        .flatMap(key -> Shortcut.parseAll(STRINGS.getString(key)).stream())
        .toList();
  }

  @Test
  void usesNoSpeedKeyForAnythingElse() {
    List<Shortcut> all = shortcuts(key -> true);

    assertThat(shortcuts(key -> key.contains(".speed.")))
        .allMatch(shortcut -> Collections.frequency(all, shortcut) == 1);
  }
}
