package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The dust that a tool leaves where it was used. */
class BuildFeedbackTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final float SIXTEENTHS = 16f;

  private final MapView view = new MapView(120, 100, TILE_SIZE);
  private final BuildFeedback feedback = new BuildFeedback(view, new Random(1));

  BuildFeedbackTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void givesNoDustBeforeAnythingIsUsed() {
    assertThat(PuffList.puffsOf(feedback)).isEmpty();
  }

  @Test
  void givesSixDotsPerTileOfTheLowerEdgeOfAZone() {
    feedback.applied(MicropolisTool.RESIDENTIAL, new CityRect(4, 5, 3, 3));

    assertThat(PuffList.puffsOf(feedback)).hasSize(3 * BuildFeedback.DUST_DOTS_PER_TILE);
  }

  @Test
  void givesEighteenDotsForAThreeByThreeZone() {
    feedback.applied(MicropolisTool.COMMERCIAL, new CityRect(4, 5, 3, 3));

    assertThat(PuffList.puffsOf(feedback)).hasSize(18);
  }

  @Test
  void laysTheRingOfAZoneAlongItsLowerEdge() {
    feedback.applied(MicropolisTool.RESIDENTIAL, new CityRect(4, 5, 3, 3));

    assertThat(PuffList.puffsOf(feedback))
        .allSatisfy(puff ->
            assertThat(puff.y() * VIEW_TILES)
                .isBetween(8f - BuildFeedback.RING_SPREAD, 8f + BuildFeedback.RING_SPREAD));
  }

  @Test
  void spreadsTheRingOverTheWholeWidthOfTheZone() {
    feedback.applied(MicropolisTool.RESIDENTIAL, new CityRect(4, 5, 3, 3));

    assertThat(PuffList.puffsOf(feedback))
        .extracting(Puff::x)
        .allSatisfy(x -> assertThat(x * VIEW_TILES).isBetween(3.8f, 7.2f));
  }

  @Test
  void showsNoDustOutOfView() {
    feedback.applied(MicropolisTool.RESIDENTIAL, new CityRect(60, 50, 3, 3));

    assertThat(PuffList.puffsOf(feedback)).isEmpty();
  }

  @Test
  void ignoresTheToolsThatChangeNothing() {
    feedback.applied(MicropolisTool.QUERY, new CityRect(4, 5, 1, 1));

    assertThat(PuffList.puffsOf(feedback)).isEmpty();
  }

  @Test
  void sizesTheDustInTilePixels() {
    feedback.applied(MicropolisTool.RESIDENTIAL, new CityRect(4, 5, 3, 3));

    assertThat(PuffList.puffsOf(feedback))
        .extracting(Puff::size)
        .allSatisfy(size -> assertThat(size).isBetween(1f, SIXTEENTHS));
  }
}
