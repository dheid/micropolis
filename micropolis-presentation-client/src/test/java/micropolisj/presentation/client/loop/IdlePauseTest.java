package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

class IdlePauseTest {
  private final City city = new City(new Random(1));
  private final FakeScheduler scheduler = new FakeScheduler();
  private final SuspendableScheduler simulation = new SuspendableScheduler(scheduler);
  private boolean pauseInBackground = true;
  private final AtomicBoolean blinking = new AtomicBoolean();
  private final List<String> shown = new ArrayList<>();
  private final IdlePause idle =
      new IdlePause(
          simulation,
          blinking::set,
          () -> pauseInBackground,
          () -> city.getSettings().getOptions().simSpeed(),
          (speed, waiting) -> shown.add(speed + (waiting ? " waiting" : "")),
          (running, visible) -> {});

  private void startSimulation() {
    simulation.repeat(1, () -> {});
  }

  @Test
  void haltsTheSimulationWhileMinimized() {
    startSimulation();
    idle.setMinimized(true);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void haltsTheSimulationInTheBackground() {
    startSimulation();
    idle.setInForeground(false);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void resumesWhenTheWindowComesBack() {
    startSimulation();
    idle.setMinimized(true);
    idle.setMinimized(false);

    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void showsThatTheGameWaitsInTheBackground() {
    idle.setInForeground(false);

    assertThat(shown).containsExactly("NORMAL waiting");
  }

  @Test
  void showsTheChosenSpeedWhileTheGameRuns() {
    idle.update();

    assertThat(shown).containsExactly("NORMAL");
  }

  @Test
  void keepsSimulatingInTheBackgroundIfThePlayerWantsTo() {
    pauseInBackground = false;
    startSimulation();
    idle.setMinimized(true);

    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void stopsBlinkingWhileMinimizedEvenIfTheSimulationGoesOn() {
    pauseInBackground = false;
    idle.setMinimized(true);

    assertThat(blinking.get()).isFalse();
  }

  @Test
  void keepsBlinkingInAVisibleWindowThatGoesOnSimulating() {
    pauseInBackground = false;
    idle.setInForeground(false);

    assertThat(blinking.get()).isTrue();
  }

  @Test
  void stopsBlinkingWhileTheGameIsPaused() {
    city.getSettings().setSpeed(Speed.PAUSED);
    idle.update();

    assertThat(blinking.get()).isFalse();
  }
}
