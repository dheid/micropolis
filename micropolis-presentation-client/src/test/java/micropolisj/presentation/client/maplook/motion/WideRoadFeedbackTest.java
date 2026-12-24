package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** A stroke of wide road leaves dust along its line, as a normal road, and bounces nothing. */
class WideRoadFeedbackTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final CityRect STROKE = new CityRect(4, 5, 5, 1);

  private final MapView view = new MapView(120, 100, TILE_SIZE);
  private final BuildFeedback feedback = new BuildFeedback(view, new Random(1));

  WideRoadFeedbackTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
    feedback.applied(MicropolisTool.WIDE_ROADS, STROKE);
  }

  @Test
  void bouncesNothing() {
    assertThat(new BounceList().bouncesOf(feedback)).isEmpty();
  }

  /** The dust of a building lies on its lower edge only, that of a line over its whole width. */
  @Test
  void leavesDustOverTheTilesOfTheStroke() {
    assertThat(PuffList.puffsOf(feedback))
        .extracting(Puff::y)
        .anySatisfy(y -> assertThat(y * VIEW_TILES).isLessThan(5.5f));
  }
}
