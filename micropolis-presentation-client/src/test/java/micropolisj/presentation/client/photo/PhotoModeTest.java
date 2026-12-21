package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PhotoModeTest {
  private final PhotoMode mode = new PhotoMode();

  @Test
  void isOffAtFirst() {
    assertThat(mode.isActive()).isFalse();
  }

  @Test
  void isOnAfterEntering() {
    mode.enter();

    assertThat(mode.isActive()).isTrue();
  }

  @Test
  void isOffAfterLeaving() {
    mode.enter();

    mode.leave();

    assertThat(mode.isActive()).isFalse();
  }

  @Test
  void entersOnAToggleWhileOff() {
    mode.toggle();

    assertThat(mode.isActive()).isTrue();
  }

  @Test
  void leavesOnAToggleWhileOn() {
    mode.enter();

    mode.toggle();

    assertThat(mode.isActive()).isFalse();
  }

  @Test
  void usesTheEscapeKeyWhileOn() {
    mode.enter();

    assertThat(mode.escape()).isTrue();
  }

  @Test
  void leavesOnEscape() {
    mode.enter();

    mode.escape();

    assertThat(mode.isActive()).isFalse();
  }

  @Test
  void leavesTheEscapeKeyToOthersWhileOff() {
    assertThat(mode.escape()).isFalse();
  }

  @Test
  void tellsListenersOnceOnEntering() {
    List<String> calls = new ArrayList<>();
    mode.subscribe(() -> calls.add("changed"));

    mode.enter();
    mode.enter();

    assertThat(calls).containsExactly("changed");
  }

  @Test
  void stopsTellingAUnsubscribedListener() {
    List<String> calls = new ArrayList<>();
    Runnable stop = mode.subscribe(() -> calls.add("changed"));
    stop.run();

    mode.enter();

    assertThat(calls).isEmpty();
  }
}
