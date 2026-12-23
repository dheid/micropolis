package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** Whether heat reaches the view, so that the haze needs frames. */
class HeatWatchTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 10;

  private final HeatMap map = new HeatMap(4 * VIEW_TILES, 4 * VIEW_TILES);
  private final MapView view = new MapView(4 * VIEW_TILES, 4 * VIEW_TILES, TILE_SIZE);

  HeatWatchTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void seesNoHazeInACityWithoutHeat() {
    assertThat(HeatWatch.isHazeInView(map, view)).isFalse();
  }

  @Test
  void seesTheHazeOfAFireInView() {
    map.set(5, 5, TileConstants.FIRE);

    assertThat(HeatWatch.isHazeInView(map, view)).isTrue();
  }

  @Test
  void seesTheHazeOfThePowerPlantWhoseTopRowIsInView() {
    map.set(5, 5, TileConstants.POWERPLANT - 4);

    assertThat(HeatWatch.isHazeInView(map, view)).isTrue();
  }

  @Test
  void seesTheHazeOfAFireJustBelowTheViewBecauseHeatRises() {
    map.set(5, VIEW_TILES + HeatHaze.RISE_TILES - 1, TileConstants.FIRE);

    assertThat(HeatWatch.isHazeInView(map, view)).isTrue();
  }

  @Test
  void seesNoHazeOfAFireFarBelowTheView() {
    map.set(5, VIEW_TILES + HeatHaze.RISE_TILES, TileConstants.FIRE);

    assertThat(HeatWatch.isHazeInView(map, view)).isFalse();
  }

  @Test
  void seesNoHazeOfAFireAboveTheViewBecauseHeatDoesNotSink() {
    view.scrollTo(0, 2 * VIEW_TILES * TILE_SIZE);
    map.set(5, VIEW_TILES + 1, TileConstants.FIRE);

    assertThat(HeatWatch.isHazeInView(map, view)).isFalse();
  }

  @Test
  void seesNoHazeOfAFireBesideTheView() {
    map.set(VIEW_TILES, 5, TileConstants.FIRE);

    assertThat(HeatWatch.isHazeInView(map, view)).isFalse();
  }
}
