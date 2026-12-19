package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.view.EarthquakeShake;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

/** What the loop tells the map's motion, so that no timer of its own is needed. */
class LoopTickReportTest {
  private final City city = new City(new Random(1));
  private final FakeScheduler scheduler = new FakeScheduler();
  private final TickRecordingListener listener = new TickRecordingListener();
  private final SimulationLoop loop =
      new SimulationLoop(scheduler, city::getSimulation, city::getSettings, listener);

  @Test
  void reportsThePeriodOfTheSpeedWhenStarting() {
    loop.start();

    assertThat(listener.getEvents())
        .containsExactly(
            "period " + city.getSettings().getOptions().simSpeed().getAnimationDelay());
  }

  @Test
  void reportsEveryTick() {
    loop.start();
    scheduler.elapse();

    assertThat(listener.getEvents()).endsWith("tick");
  }

  @Test
  void reportsNoPeriodWhenStopped() {
    loop.start();
    loop.stop();

    assertThat(listener.getEvents()).endsWith("period 0");
  }

  @Test
  void reportsTheShakePeriodDuringAnEarthquake() {
    loop.startEarthquake();

    assertThat(listener.getEvents()).contains("period " + 3000 / EarthquakeShake.STEPS);
  }
}
