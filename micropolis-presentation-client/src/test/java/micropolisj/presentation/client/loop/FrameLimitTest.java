package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.simulation.Simulation;
import org.junit.jupiter.api.Test;

/** The frames that the loop draws while the game saves battery. */
class FrameLimitTest {
  private final City city = new City(new Random(1));
  private final FakeScheduler scheduler = new FakeScheduler();
  private final TickRecordingListener listener = new TickRecordingListener();
  private final AtomicInteger steps = new AtomicInteger();
  private final SimulationLoop loop =
      new SimulationLoop(
          scheduler,
          () -> new Simulation(steps::incrementAndGet, new NeverBudgetTime()),
          city::getSettings,
          listener);
  private final FrameLimit frames = new FrameLimit(loop);

  @Test
  void slowsTheTickOfARunningLoop() {
    city.getSettings().setSpeed(Speed.FAST);
    loop.start();
    frames.limit(true);

    assertThat(scheduler.getRequestedDelay()).isEqualTo(50);
  }

  @Test
  void keepsOneTaskWhenItRestartsTheLoop() {
    city.getSettings().setSpeed(Speed.FAST);
    loop.start();
    frames.limit(true);

    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void runsTheStepsOfTheSkippedTicksInTheNextOne() {
    city.getSettings().setSpeed(Speed.SUPER_FAST);
    loop.start();
    frames.limit(true);
    scheduler.elapse();

    assertThat(steps).hasValue(10);
  }

  @Test
  void startsNoLoopThatWasNotRunning() {
    city.getSettings().setSpeed(Speed.FAST);
    frames.limit(true);

    assertThat(loop.isRunning()).isFalse();
  }

  @Test
  void ticksSlowlyWhenALoopThatWasNotRunningStartsLater() {
    city.getSettings().setSpeed(Speed.FAST);
    frames.limit(true);
    loop.start();

    assertThat(scheduler.getRequestedDelay()).isEqualTo(50);
  }

  @Test
  void ticksAtTheSpeedAgainWhenSavingEnds() {
    city.getSettings().setSpeed(Speed.FAST);
    loop.start();
    frames.limit(true);
    frames.limit(false);

    assertThat(scheduler.getRequestedDelay()).isEqualTo(25);
  }

  @Test
  void leavesARunningLoopAloneWhenSavingDoesNotChange() {
    city.getSettings().setSpeed(Speed.FAST);
    loop.start();
    frames.limit(false);

    assertThat(listener.getEvents()).containsExactly("period 25");
  }

  @Test
  void keepsTheDelayOfSpeedsThatTickSlowlyAnyway() {
    city.getSettings().setSpeed(Speed.NORMAL);
    loop.start();
    frames.limit(true);

    assertThat(scheduler.getRequestedDelay()).isEqualTo(125);
  }
}
