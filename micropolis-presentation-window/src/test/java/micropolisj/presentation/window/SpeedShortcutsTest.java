package micropolisj.presentation.window;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.base.Splitter;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.views.input.ContentShortcuts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SpeedShortcutsTest {

  private static List<KeyStroke> strokes(Predicate<String> entry) {
    return STRINGS.keySet().stream()
        .filter(key -> key.endsWith(".shortcut"))
        .filter(entry)
        .flatMap(key -> Splitter.on(',').trimResults().splitToStream(STRINGS.getString(key)))
        .map(KeyStroke::getKeyStroke)
        .toList();
  }

  @ParameterizedTest
  @CsvSource({
    "0, PAUSED",
    "1, SUPER_SLOW",
    "2, SLOW",
    "3, NORMAL",
    "4, FAST",
    "5, SUPER_FAST",
  })
  void choosesTheSpeedWithItsDigit(String digit, Speed speed) {
    JPanel content = new JPanel();
    List<Speed> chosen = new ArrayList<>();
    ContentShortcuts.bindSpeeds(content, chosen::add);
    press(content, KeyStroke.getKeyStroke(digit));

    assertThat(chosen).containsExactly(speed);
  }

  private static void press(JComponent content, KeyStroke stroke) {
    Object name = content.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).get(stroke);
    content
        .getActionMap()
        .get(name)
        .actionPerformed(new ActionEvent(content, ActionEvent.ACTION_PERFORMED, null));
  }

  @Test
  void usesNoSpeedKeyForAnythingElse() {
    List<KeyStroke> all = strokes(key -> true);

    assertThat(strokes(key -> key.contains(".speed.")))
        .allMatch(stroke -> Collections.frequency(all, stroke) == 1);
  }
}
