package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicBoolean;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

/** The pause while the screen is locked or off, although the window keeps the focus. */
class IdlePauseScreenTest {
  private final FakeScheduler scheduler = new FakeScheduler();
  private final SuspendableScheduler simulation = new SuspendableScheduler(scheduler);
  private boolean pauseInBackground = true;
  private final AtomicBoolean blinking = new AtomicBoolean();
  private final IdlePause idle =
      new IdlePause(
          simulation,
          blinking::set,
          () -> pauseInBackground,
          () -> Speed.NORMAL,
          (speed, waiting) -> {},
          (running, visible) -> {});

  @Test
  void haltsTheSimulationWhileTheSessionIsLocked() {
    simulation.repeat(1, () -> {});

    idle.followSession(false);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void haltsTheSimulationWhileTheScreenIsOff() {
    simulation.repeat(1, () -> {});

    idle.followScreen(false);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void resumesWhenTheSessionComesBack() {
    simulation.repeat(1, () -> {});
    idle.followSession(false);

    idle.followSession(true);

    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void waitsForTheSessionAlthoughTheScreenWakes() {
    simulation.repeat(1, () -> {});
    idle.followScreen(false);
    idle.followSession(false);

    idle.followScreen(true);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void stopsBlinkingWhileTheSessionIsLockedEvenIfTheSimulationGoesOn() {
    pauseInBackground = false;
    idle.update();

    idle.followSession(false);

    assertThat(blinking.get()).isFalse();
  }

  @Test
  void stopsBlinkingWhileTheScreenIsOffEvenIfTheSimulationGoesOn() {
    pauseInBackground = false;
    idle.update();

    idle.followScreen(false);

    assertThat(blinking.get()).isFalse();
  }
}
