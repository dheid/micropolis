package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

/** Whether somebody watches, even if the game goes on in the background. */
class IdlePauseWatchedTest {
  private final IdlePause idle =
      new IdlePause(
          new SuspendableScheduler(new FakeScheduler()),
          blinking -> {},
          () -> false,
          () -> Speed.NORMAL,
          (speed, waiting) -> {},
          (running, visible) -> {});

  @Test
  void isWatchedAsItStarts() {
    assertThat(idle.isWatched()).isTrue();
  }

  @Test
  void isNotWatchedWhileMinimized() {
    idle.setMinimized(true);

    assertThat(idle.isWatched()).isFalse();
  }

  @Test
  void isNotWatchedInTheBackground() {
    idle.setInForeground(false);

    assertThat(idle.isWatched()).isFalse();
  }

  @Test
  void isNotWatchedOnALockedScreen() {
    idle.followSession(false);

    assertThat(idle.isWatched()).isFalse();
  }

  @Test
  void isNotWatchedWithTheDisplayOff() {
    idle.followScreen(false);

    assertThat(idle.isWatched()).isFalse();
  }
}
