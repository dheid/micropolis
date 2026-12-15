package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.subsystem.platform.FakeScheduler;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import org.junit.jupiter.api.Test;

/** The shaking of the map while the simulation halts. */
class EarthquakeLoopTest {
  private static final String FIRST_FRAME = "shake 1";

  private final City city = new City(new Random(1));
  private final FakeScheduler scheduler = new FakeScheduler();
  private final RecordingSimulationListener listener = new RecordingSimulationListener();
  private final SimulationLoop loop =
      new SimulationLoop(scheduler, city::getSimulation, city::getSettings, listener);

  @Test
  void shakesAtOnceWhenTheEarthquakeStarts() {
    loop.startEarthquake();

    assertThat(listener.getEvents()).containsExactly(FIRST_FRAME);
  }

  @Test
  void resumesTheSimulationAfterTheEarthquake() {
    loop.startEarthquake();
    for (int i = 0; i < MicropolisDrawingArea.SHAKE_STEPS; i++) {
      scheduler.elapse();
    }

    assertThat(listener.getEvents()).endsWith("shake 0", RecordingSimulationListener.STEP);
  }

  @Test
  void cancellingAnEarthquakeShowsTheStillPicture() {
    loop.startEarthquake();
    loop.cancelEarthquake();
    scheduler.elapse();

    assertThat(listener.getEvents())
        .containsExactly(FIRST_FRAME, "shake 0", RecordingSimulationListener.STEP);
  }
}
