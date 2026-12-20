package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The cloud of dust that bulldozing or a stroke of road leaves. */
class BuildCloudTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;

  private final MapView view = new MapView(120, 100, TILE_SIZE);
  private final BuildFeedback feedback = new BuildFeedback(view, new Random(1));

  BuildCloudTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void cloudsTheWholeAreaWhenBulldozing() {
    feedback.applied(MicropolisTool.BULLDOZER, new CityRect(4, 5, 3, 3));

    assertThat(PuffList.puffsOf(feedback))
        .extracting(Puff::y)
        .anySatisfy(y -> assertThat(y * VIEW_TILES).isLessThan(6.5f));
  }

  @Test
  void givesSixDotsPerTileWhenBulldozing() {
    feedback.applied(MicropolisTool.BULLDOZER, new CityRect(4, 5, 3, 3));

    assertThat(PuffList.puffsOf(feedback)).hasSize(9 * BuildFeedback.DUST_DOTS_PER_TILE);
  }

  @Test
  void givesDustPerTileOfARoadStroke() {
    feedback.applied(MicropolisTool.ROADS, new CityRect(4, 5, 5, 1));

    assertThat(PuffList.puffsOf(feedback)).hasSize(5 * BuildFeedback.DUST_DOTS_PER_TILE);
  }

  @Test
  void capsTheDustOfAHugeStroke() {
    feedback.applied(MicropolisTool.BULLDOZER, new CityRect(0, 0, 20, 20));

    assertThat(PuffList.puffsOf(feedback)).hasSize(BuildFeedback.MAX_DOTS_PER_STROKE);
  }
}
