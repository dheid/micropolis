package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

class IdlePauseWatchingTest {
  private final List<String> told = new ArrayList<>();
  private Speed speed = Speed.NORMAL;
  private boolean pauseInBackground = true;
  private final IdlePause idle =
      new IdlePause(
          new SuspendableScheduler(new FakeScheduler()),
          blinking -> {},
          () -> pauseInBackground,
          () -> speed,
          (shownSpeed, waiting) -> {},
          (running, visible) -> told.add("running " + running + ", visible " + visible));

  @Test
  void tellsThatTheGameRunsInSight() {
    idle.update();

    assertThat(told).containsExactly("running true, visible true");
  }

  @Test
  void tellsThatThePausedGameDoesNotRun() {
    speed = Speed.PAUSED;
    idle.update();

    assertThat(told).containsExactly("running false, visible true");
  }

  @Test
  void tellsThatAMinimizedWindowIsOutOfSight() {
    idle.setMinimized(true);

    assertThat(told).containsExactly("running false, visible false");
  }

  @Test
  void tellsThatTheGameRunsOnInTheBackgroundWhenThePlayerWantsThat() {
    pauseInBackground = false;
    idle.setInForeground(false);

    assertThat(told).containsExactly("running true, visible true");
  }

  @Test
  void tellsASecondListenerTheSame() {
    List<String> heard = new ArrayList<>();
    idle.setWatchListener(
        (running, visible) -> heard.add("running " + running + ", visible " + visible));
    idle.setMinimized(true);

    assertThat(heard).isEqualTo(told);
  }
}
