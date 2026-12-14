package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.Random;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class OverlayReportTest {

  private static final int FRAMES_PER_CYCLE = 32;

  private final Micropolis city = new Micropolis(new Random(1));
  private final RecordingListener listener = new RecordingListener();

  private int overlayReportsOfNextFrame() {
    listener.getEvents().clear();
    city.getSimulation().step().animate();
    return Collections.frequency(listener.getEvents(), "overlay");
  }

  @Test
  void reportsChangedOverlaysAtMostOncePerStep() {
    city.getMapEvents().addListener(listener);

    assertThat(IntStream.range(0, FRAMES_PER_CYCLE).map(i -> overlayReportsOfNextFrame()))
        .containsOnly(0, 1);
  }

  @Test
  void reportsTheOverlaysOnceWhenTheCenterOfTheCityIsCalculated() {
    city.getMapEvents().addListener(listener);

    city.calculateCenterMass();

    assertThat(listener.getEvents()).containsExactly("overlay");
  }
}
