package micropolisj.presentation.client.maplook.zone;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** Which changes of a tile are a zone that grew, and which of them it never reached before. */
class GrowthWatchTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final int NEXT_DENSITY = TileConstants.RZB + 9;

  private final City city = new City(new Random(1));
  private final MapView view = new MapView(120, 100, TILE_SIZE);
  private final GrowthWatch watch;

  GrowthWatchTest() {
    city.getCityMap().setTile(5, 5, TileConstants.RZB);
    watch = new GrowthWatch(city.getMapSource()::tiles, view);
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private ZoneStep changeTo(int x, int y, int tile) {
    city.getCityMap().setTile(x, y, (char) tile);
    return watch.tileChanged(x, y);
  }

  @Test
  void tellsAZoneThatIsDenserThanEver() {
    assertThat(changeTo(5, 5, NEXT_DENSITY)).isEqualTo(ZoneStep.GREW_HIGHER);
  }

  @Test
  void tellsAZoneThatDeclined() {
    changeTo(5, 5, NEXT_DENSITY);

    assertThat(changeTo(5, 5, TileConstants.RZB)).isEqualTo(ZoneStep.DECLINED);
  }

  @Test
  void tellsAZoneThatOnlyGrowsBack() {
    changeTo(5, 5, NEXT_DENSITY);
    changeTo(5, 5, TileConstants.RZB);

    assertThat(changeTo(5, 5, NEXT_DENSITY)).isEqualTo(ZoneStep.GREW);
  }

  @Test
  void tellsAStepAboveTheHighestAfterADecline() {
    changeTo(5, 5, NEXT_DENSITY);
    changeTo(5, 5, TileConstants.RZB);

    assertThat(changeTo(5, 5, NEXT_DENSITY + 9)).isEqualTo(ZoneStep.GREW_HIGHER);
  }

  @Test
  void forgetsWhatAZoneReachedOnceItIsGone() {
    changeTo(5, 5, NEXT_DENSITY);
    changeTo(5, 5, TileConstants.RUBBLE);
    changeTo(5, 5, TileConstants.RZB);

    assertThat(changeTo(5, 5, NEXT_DENSITY)).isEqualTo(ZoneStep.GREW_HIGHER);
  }

  @Test
  void seesNoGrowthInACityThatWasJustOpened() {
    city.getCityMap().setTile(5, 5, (char) NEXT_DENSITY);
    watch.restart();

    assertThat(watch.tileChanged(5, 5)).isEqualTo(ZoneStep.SAME);
  }

  @Test
  void seesNoGrowthOfAZoneOutOfView() {
    changeTo(60, 50, TileConstants.RZB);

    assertThat(changeTo(60, 50, NEXT_DENSITY)).isEqualTo(ZoneStep.SAME);
  }

  @Test
  void remembersAZoneThatGrewOutOfView() {
    changeTo(60, 50, TileConstants.RZB);
    changeTo(60, 50, NEXT_DENSITY);
    view.scrollTo(50 * TILE_SIZE, 40 * TILE_SIZE);
    changeTo(60, 50, TileConstants.RZB);

    assertThat(changeTo(60, 50, NEXT_DENSITY)).isEqualTo(ZoneStep.GREW);
  }
}
