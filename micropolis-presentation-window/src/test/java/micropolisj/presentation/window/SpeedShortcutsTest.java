package micropolisj.presentation.window;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.base.Splitter;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

class SpeedShortcutsTest {

  private static List<KeyStroke> strokes(Predicate<String> entry) {
    return STRINGS.keySet().stream()
        .filter(key -> key.endsWith(".shortcut"))
        .filter(entry)
        .flatMap(key -> Splitter.on(',').trimResults().splitToStream(STRINGS.getString(key)))
        .map(KeyStroke::getKeyStroke)
        .toList();
  }

  @Test
  void usesNoSpeedKeyForAnythingElse() {
    List<KeyStroke> all = strokes(key -> true);

    assertThat(strokes(key -> key.contains(".speed.")))
        .allMatch(stroke -> Collections.frequency(all, stroke) == 1);
  }
}
