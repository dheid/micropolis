package micropolisj.presentation.client.maplook;

import static micropolisj.presentation.client.maplook.TrafficRuns.run;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** When the cars of a flow need no time at all. */
class TrafficRestTest {
  private static final int HEAVY = 240;
  private static final int ROW = 5;

  private final RowDensity density = new RowDensity();
  private final TrafficFlow flow =
      new TrafficFlow(new Random(1), new RoadMap().road(ROW, 0, 15), density);

  private boolean restsInTheWholeMap() {
    return flow.isRestingIn(0, 0, RoadMap.SIZE, RoadMap.SIZE);
  }

  @Test
  void restsOnARoadWithoutTraffic() {
    assertThat(restsInTheWholeMap()).isTrue();
  }

  @Test
  void restsWithoutARoadWithTrafficInView() {
    density.row(ROW, HEAVY);

    assertThat(flow.isRestingIn(0, ROW + 1, RoadMap.SIZE, RoadMap.SIZE)).isTrue();
  }

  @Test
  void restsWhereTheTrafficIsOffTheRoad() {
    density.row(ROW + 1, HEAVY);

    assertThat(restsInTheWholeMap()).isTrue();
  }

  @Test
  void doesNotRestWithTrafficOnARoadInView() {
    density.row(ROW, HEAVY);

    assertThat(restsInTheWholeMap()).isFalse();
  }

  @Test
  void doesNotRestWhileACarStillDrives() {
    density.row(ROW, HEAVY);
    run(flow, 600);
    density.row(ROW, 0);

    assertThat(restsInTheWholeMap()).isFalse();
  }
}
