package micropolisj.gui.input;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.gui.panel.ToolPalette;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ToolKeysTest {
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

  private void release(int key) {
    send(map, KeyEvent.KEY_RELEASED, key, 0);
  }

  @ParameterizedTest
  @CsvSource({"B, BULLDOZER", "R, ROADS", "P, WIRE", "T, RAIL", "Q, QUERY"})
  void takesUpTheToolOfAHeldKey(char key, MicropolisTool tool) {
    press(KeyEvent.getExtendedKeyCodeForChar(key));

    assertThat(palette.selected()).isEqualTo(tool);
  }

  @Test
  void returnsToTheToolFromBeforeOnRelease() {
    palette.select(MicropolisTool.PARK);
    press(KeyEvent.VK_R);
    release(KeyEvent.VK_R);

    assertThat(palette.selected()).isEqualTo(MicropolisTool.PARK);
  }

  @Test
  void putsTheToolDownIfThereWasNoneBefore() {
    press(KeyEvent.VK_R);
    release(KeyEvent.VK_R);

    assertThat(palette.selected()).isNull();
  }

  @Test
  void theAutoRepeatDoesNotOverwriteTheRememberedTool() {
    palette.select(MicropolisTool.PARK);
    press(KeyEvent.VK_R);
    press(KeyEvent.VK_R);
    release(KeyEvent.VK_R);

    assertThat(palette.selected()).isEqualTo(MicropolisTool.PARK);
  }

  @Test
  void aSecondHeldKeyKeepsTheRememberedTool() {
    palette.select(MicropolisTool.PARK);
    press(KeyEvent.VK_R);
    press(KeyEvent.VK_B);
    release(KeyEvent.VK_R);
    release(KeyEvent.VK_B);

    assertThat(palette.selected()).isEqualTo(MicropolisTool.PARK);
  }

  @Test
  void releasesTheKeyWhileAModifierIsDown() {
    palette.select(MicropolisTool.PARK);
    press(KeyEvent.VK_R);
    send(map, KeyEvent.KEY_RELEASED, KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK);

    assertThat(palette.selected()).isEqualTo(MicropolisTool.PARK);
  }

  @Test
  void releasesTheHeldToolWhenTheWindowLosesTheFocus() {
    palette.select(MicropolisTool.PARK);
    press(KeyEvent.VK_R);
    keys.release();

    assertThat(palette.selected()).isEqualTo(MicropolisTool.PARK);
  }
}
