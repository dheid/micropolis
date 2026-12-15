package micropolisj.presentation.views.input;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

class SpaceKeyTest {

  @Test
  void isHeldOnceSpaceIsPressedOverTheMap() {
    SpaceKey space = new SpaceKey(() -> true);

    space.dispatchKeyEvent(press(KeyEvent.VK_SPACE));

    assertThat(space.isHeld()).isTrue();
  }

  @Test
  void takesSpaceAwayFromTheFocusedControlOverTheMap() {
    assertThat(new SpaceKey(() -> true).dispatchKeyEvent(press(KeyEvent.VK_SPACE))).isTrue();
  }

  @Test
  void leavesSpaceToTheFocusedControlElsewhere() {
    assertThat(new SpaceKey(() -> false).dispatchKeyEvent(press(KeyEvent.VK_SPACE))).isFalse();
  }

  @Test
  void leavesOtherKeysAlone() {
    assertThat(new SpaceKey(() -> true).dispatchKeyEvent(press(KeyEvent.VK_P))).isFalse();
  }

  @Test
  void takesTheTypedSpaceWhileHeld() {
    SpaceKey space = new SpaceKey(() -> true);
    space.dispatchKeyEvent(press(KeyEvent.VK_SPACE));

    assertThat(space.dispatchKeyEvent(typed(' '))).isTrue();
  }

  @Test
  void isNoLongerHeldOnceSpaceIsReleased() {
    SpaceKey space = new SpaceKey(() -> true);
    space.dispatchKeyEvent(press(KeyEvent.VK_SPACE));

    space.dispatchKeyEvent(key(KeyEvent.KEY_RELEASED, KeyEvent.VK_SPACE, ' '));

    assertThat(space.isHeld()).isFalse();
  }

  @Test
  void isForgottenOnReset() {
    SpaceKey space = new SpaceKey(() -> true);
    space.dispatchKeyEvent(press(KeyEvent.VK_SPACE));

    space.reset();

    assertThat(space.isHeld()).isFalse();
  }

  private static KeyEvent press(int code) {
    return key(KeyEvent.KEY_PRESSED, code, KeyEvent.CHAR_UNDEFINED);
  }

  private static KeyEvent typed(char character) {
    return key(KeyEvent.KEY_TYPED, KeyEvent.VK_UNDEFINED, character);
  }

  private static KeyEvent key(int id, int code, char character) {
    return new KeyEvent(new JPanel(), id, 0L, 0, code, character);
  }
}
