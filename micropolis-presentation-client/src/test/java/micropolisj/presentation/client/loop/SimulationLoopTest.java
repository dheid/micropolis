package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

class SimulationLoopTest {
  private final City city = new City(new Random(1));
  private final FakeScheduler scheduler = new FakeScheduler();
  private final RecordingSimulationListener listener = new RecordingSimulationListener();
  private final SimulationLoop loop =
      new SimulationLoop(scheduler, city::getSimulation, city::getSettings, listener);

  @Test
  void ticksAtTheDelayOfTheSpeed() {
    loop.start();

    assertThat(scheduler.getRequestedDelay())
        .isEqualTo(city.getSettings().getOptions().simSpeed().getAnimationDelay());
  }

  @Test
  void reportsEveryTick() {
    loop.start();
    scheduler.elapse();

    assertThat(listener.getEvents()).containsExactly(RecordingSimulationListener.STEP);
  }

  @Test
  void doesNotRunWhilePausedSpeedIsChosen() {
    city.getSettings().setSpeed(Speed.PAUSED);
    loop.start();

    assertThat(loop.isRunning()).isFalse();
  }

  @Test
  void startingTwiceSchedulesOnce() {
    loop.start();
    loop.start();

    assertThat(scheduler.activeTasks()).isEqualTo(1);
  }

  @Test
  void stoppingCancelsTheTask() {
    loop.start();
    loop.stop();

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void isHaltedDuringAPausedAction() {
    loop.start();
    List<Boolean> running = new ArrayList<>();
    loop.whilePaused(() -> running.add(loop.isRunning()));

    assertThat(running).containsExactly(false);
  }

  @Test
  void startsWhenThePausedActionEndsThePause() {
    city.getSettings().setSpeed(Speed.PAUSED);
    loop.whilePaused(() -> city.getSettings().setSpeed(Speed.NORMAL));

    assertThat(loop.isRunning()).isTrue();
  }

  @Test
  void resumesAfterAPausedAction() {
    loop.start();
    loop.whilePaused(() -> {});

    assertThat(loop.isRunning()).isTrue();
  }

  @Test
  void staysStoppedAfterAPausedActionIfItWasStopped() {
    loop.whilePaused(() -> {});

    assertThat(loop.isRunning()).isFalse();
  }

  @Test
  void asksForTheBudgetAtBudgetTimeWithoutAutoBudget() {
    loop.start();
    for (int i = 0; i < 200_000 && !listener.getEvents().contains("budget"); i++) {
      scheduler.elapse();
    }

    assertThat(listener.getEvents()).contains("budget");
  }
}
