package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicBoolean;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

/** What the idle pause does while the game saves battery. */
class IdlePauseBatteryTest {
  private final FakeScheduler scheduler = new FakeScheduler();
  private final SuspendableScheduler simulation = new SuspendableScheduler(scheduler);
  private final AtomicBoolean blinking = new AtomicBoolean();
  private final IdlePause idle =
      new IdlePause(
          simulation,
          blinking::set,
          () -> false,
          () -> Speed.NORMAL,
          (speed, waiting) -> {},
          (running, visible) -> {});

  private void startSimulation() {
    simulation.repeat(1, () -> {});
  }

  @Test
  void haltsTheSimulationInTheBackgroundEvenIfThePlayerWantsToGoOn() {
    startSimulation();
    idle.saveBattery(true);
    idle.setInForeground(false);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void keepsSimulatingInTheBackgroundOnceSavingEnds() {
    startSimulation();
    idle.saveBattery(true);
    idle.saveBattery(false);
    idle.setInForeground(false);

    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void keepsSimulatingInFrontWhileSaving() {
    startSimulation();
    idle.saveBattery(true);

    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void stopsTheBlinkingWhileSaving() {
    idle.update();
    idle.saveBattery(true);

    assertThat(blinking.get()).isFalse();
  }

  @Test
  void blinksAgainOnceSavingEnds() {
    idle.saveBattery(true);
    idle.saveBattery(false);

    assertThat(blinking.get()).isTrue();
  }
}
