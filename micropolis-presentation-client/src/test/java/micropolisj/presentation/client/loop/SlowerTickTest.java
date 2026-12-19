package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.simulation.Simulation;
import org.junit.jupiter.api.Test;

/** The loop can tick less often with more steps in each tick. */
class SlowerTickTest {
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

  @Test
  void requestsTheMinimumPeriod() {
    city.getSettings().setSpeed(Speed.FAST);
    loop.minimumTickMillis(100);
    loop.start();

    assertThat(scheduler.getRequestedDelay()).isEqualTo(100);
  }

  @Test
  void reportsTheMinimumPeriod() {
    city.getSettings().setSpeed(Speed.FAST);
    loop.minimumTickMillis(100);
    loop.start();

    assertThat(listener.getEvents()).containsExactly("period 100");
  }

  @Test
  void runsMoreStepsInATick() {
    city.getSettings().setSpeed(Speed.FAST);
    loop.minimumTickMillis(100);
    loop.start();
    scheduler.elapse();

    assertThat(steps).hasValue(4);
  }

  @Test
  void runsOneStepAtFastByDefault() {
    city.getSettings().setSpeed(Speed.FAST);
    loop.start();
    scheduler.elapse();

    assertThat(steps).hasValue(1);
  }

  @Test
  void keepsTheDelayOfASlowerSpeed() {
    city.getSettings().setSpeed(Speed.NORMAL);
    loop.minimumTickMillis(100);
    loop.start();

    assertThat(scheduler.getRequestedDelay()).isEqualTo(125);
  }
}
