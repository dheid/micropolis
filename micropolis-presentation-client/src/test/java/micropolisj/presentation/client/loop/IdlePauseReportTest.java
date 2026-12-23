package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IdlePauseReportTest {
  private final List<String> reports = new ArrayList<>();
  private Speed speed = Speed.NORMAL;
  private boolean pauseInBackground = true;
  private final IdlePause idle =
      new IdlePause(
          new SuspendableScheduler(new FakeScheduler()),
          blinking -> {},
          () -> pauseInBackground,
          () -> speed,
          (shown, waiting) -> {},
          (running, visible) -> {});

  @BeforeEach
  void listen() {
    idle.setPauseListener(
        (paused, waiting) -> reports.add("paused " + paused + ", waiting " + waiting));
  }

  @Test
  void reportsThatThePlayerHasPaused() {
    speed = Speed.PAUSED;

    idle.update();

    assertThat(reports).containsExactly("paused true, waiting false");
  }

  @Test
  void reportsThatTheGameWaitsWhileMinimized() {
    idle.setMinimized(true);

    assertThat(reports).containsExactly("paused false, waiting true");
  }

  @Test
  void doesNotWaitOutOfSightWhileTheWindowIsOnlyBehindAnother() {
    idle.setInForeground(false);

    assertThat(reports).containsExactly("paused false, waiting false");
  }

  @Test
  void doesNotWaitWhileThePlayerLetsTheGameRunInTheBackground() {
    pauseInBackground = false;

    idle.setMinimized(true);

    assertThat(reports).containsExactly("paused false, waiting false");
  }
}
