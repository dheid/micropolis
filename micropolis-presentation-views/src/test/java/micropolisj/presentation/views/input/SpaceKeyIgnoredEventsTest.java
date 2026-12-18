package micropolisj.presentation.views.input;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

class SpaceKeyIgnoredEventsTest {

  @Test
  void ignoresTheReleaseOfASpaceThatWasNotHeld() {
    assertThat(new SpaceKey(() -> true).dispatchKeyEvent(key(KeyEvent.KEY_RELEASED))).isFalse();
  }

  @Test
  void ignoresEventsOfOtherKinds() {
    assertThat(new SpaceKey(() -> true).dispatchKeyEvent(key(KeyEvent.KEY_FIRST - 1))).isFalse();
  }

  private static KeyEvent key(int id) {
    return new KeyEvent(new JPanel(), id, 0L, 0, KeyEvent.VK_SPACE, ' ');
  }
}
