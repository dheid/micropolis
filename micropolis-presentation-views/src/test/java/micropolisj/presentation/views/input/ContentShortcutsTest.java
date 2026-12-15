package micropolisj.presentation.views.input;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ContentShortcutsTest {
  private final List<String> calls = new ArrayList<>();
  private final JPanel content = new JPanel();

  private void press(String keys) {
    ContentShortcuts.bind(
        content,
        step -> calls.add("zoom " + step),
        () -> calls.add("escape"),
        () -> calls.add("pause"));
    InputMap inputs = content.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    Object name = inputs.get(KeyStroke.getKeyStroke(keys));
    content.getActionMap().get(name).actionPerformed(new ActionEvent(content, 0, keys));
  }

  @ParameterizedTest
  @CsvSource({"ADD, 1", "shift EQUALS, 1", "SUBTRACT, -1", "MINUS, -1"})
  void zoomsWithTheAdditionalKeys(String keys, int step) {
    press(keys);

    assertThat(calls).containsExactly("zoom " + step);
  }

  @Test
  void pausesWithThePauseKey() {
    press("PAUSE");

    assertThat(calls).containsExactly("pause");
  }

  @ParameterizedTest
  @CsvSource({"TAB", "ENTER"})
  void appliesTheToolWhileTheMapHasTheFocus(String keys) {
    ContentShortcuts.bindMap(content, () -> calls.add("apply"));
    Object name = content.getInputMap(JComponent.WHEN_FOCUSED).get(KeyStroke.getKeyStroke(keys));
    content.getActionMap().get(name).actionPerformed(new ActionEvent(content, 0, keys));

    assertThat(calls).containsExactly("apply");
  }

  @Test
  void leavesTheMapWithCtrlTab() {
    ContentShortcuts.bindMap(content, () -> calls.add("apply"));

    assertThat(content.getFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS))
        .containsExactly(KeyStroke.getKeyStroke("ctrl pressed TAB"));
  }

  @ParameterizedTest
  @CsvSource({
    "NUMPAD0, PAUSED",
    "NUMPAD1, SUPER_SLOW",
    "NUMPAD2, SLOW",
    "NUMPAD3, NORMAL",
    "NUMPAD4, FAST",
    "NUMPAD5, SUPER_FAST"
  })
  void choosesTheSpeedWithTheNumberPad(String keys, Speed speed) {
    ContentShortcuts.bindSpeeds(content, chosen -> calls.add(chosen.name()));
    Object name =
        content
            .getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
            .get(KeyStroke.getKeyStroke(keys));
    content.getActionMap().get(name).actionPerformed(new ActionEvent(content, 0, keys));

    assertThat(calls).containsExactly(speed.name());
  }

  @Test
  void escapes() {
    press("ESCAPE");

    assertThat(calls).containsExactly("escape");
  }
}
