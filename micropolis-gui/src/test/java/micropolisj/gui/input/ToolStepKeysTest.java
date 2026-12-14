package micropolisj.gui.input;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.gui.panel.ToolPalette;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ToolStepKeysTest {
  private final ToolPalette palette = new ToolPalette(tool -> {});
  private final ToolKeys keys = new ToolKeys(palette, event -> true);
  private final Component map = new JPanel();

  private boolean send(Component source, int id, int key, int modifiers) {
    return keys.dispatchKeyEvent(
        new KeyEvent(source, id, 0L, modifiers, key, KeyEvent.CHAR_UNDEFINED));
  }

  private boolean press(int key) {
    return send(map, KeyEvent.KEY_PRESSED, key, 0);
  }

  @ParameterizedTest
  @CsvSource({
    "RESIDENTIAL, X, COMMERCIAL",
    "AIRPORT, X, RESIDENTIAL",
    "COMMERCIAL, Z, RESIDENTIAL",
    "RESIDENTIAL, Z, AIRPORT"
  })
  void stepsThroughTheToolsAndWrapsAround(MicropolisTool from, char key, MicropolisTool to) {
    palette.select(from);
    press(KeyEvent.getExtendedKeyCodeForChar(key));

    assertThat(palette.selected()).isEqualTo(to);
  }

  @ParameterizedTest
  @CsvSource({"X, RESIDENTIAL", "Z, AIRPORT"})
  void startsAtAnEndWithoutATool(char key, MicropolisTool to) {
    press(KeyEvent.getExtendedKeyCodeForChar(key));

    assertThat(palette.selected()).isEqualTo(to);
  }

  @Test
  void leavesLettersToATextField() {
    send(new JTextField(), KeyEvent.KEY_PRESSED, KeyEvent.VK_R, 0);

    assertThat(palette.selected()).isNull();
  }

  @Test
  void leavesShortcutsWithModifiersAlone() {
    assertThat(send(map, KeyEvent.KEY_PRESSED, KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK)).isFalse();
  }

  @Test
  void leavesKeysThatAreNotMeantForTheGame() {
    ToolKeys elsewhere = new ToolKeys(palette, event -> false);

    assertThat(
            elsewhere.dispatchKeyEvent(
                new KeyEvent(map, KeyEvent.KEY_PRESSED, 0L, 0, KeyEvent.VK_R, 'r')))
        .isFalse();
  }

  @Test
  void leavesOtherKeysAlone() {
    assertThat(press(KeyEvent.VK_A)).isFalse();
  }
}
