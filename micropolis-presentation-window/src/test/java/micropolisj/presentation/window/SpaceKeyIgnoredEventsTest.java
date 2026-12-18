package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Container;
import java.awt.event.KeyEvent;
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
    return new KeyEvent(new Container(), id, 0L, 0, KeyEvent.VK_SPACE, ' ');
  }
}
