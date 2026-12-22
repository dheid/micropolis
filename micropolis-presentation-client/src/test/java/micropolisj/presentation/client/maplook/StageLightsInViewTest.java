package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.OPEN_AIR_STAGE;
import static micropolisj.foundation.map.TileConstants.SOLAR_PLANT;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

class StageLightsInViewTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 10;

  private final City city = new City(new Random(1));
  private final MapView view =
      new MapView(CityMap.DEFAULT_WIDTH, CityMap.DEFAULT_HEIGHT, TILE_SIZE);

  StageLightsInViewTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private void build(char tile, int x, boolean isPowered) {
    city.getCityMap().setTile(x, 5, tile);
    city.getCityMap().setTilePower(x, 5, isPowered);
  }

  @Test
  void seesAPoweredStageInView() {
    build(OPEN_AIR_STAGE, 2, /* isPowered= */ true);
    assertThat(StageLights.litStagesInView(city.getCityMap(), view))
        .containsExactly(new CityLocation(2, 5));
  }

  @Test
  void seesNoStageWithoutPower() {
    build(OPEN_AIR_STAGE, 2, /* isPowered= */ false);
    assertThat(StageLights.litStagesInView(city.getCityMap(), view)).isEmpty();
  }

  @Test
  void seesNoOtherBuilding() {
    build(SOLAR_PLANT, 2, /* isPowered= */ true);
    assertThat(StageLights.litStagesInView(city.getCityMap(), view)).isEmpty();
  }

  @Test
  void seesTheBeamsOfAStageJustBesideTheView() {
    build(OPEN_AIR_STAGE, VIEW_TILES + 2, /* isPowered= */ true);
    assertThat(StageLights.litStagesInView(city.getCityMap(), view)).hasSize(1);
  }

  @Test
  void seesNoFarStage() {
    build(OPEN_AIR_STAGE, VIEW_TILES + 4, /* isPowered= */ true);
    assertThat(StageLights.litStagesInView(city.getCityMap(), view)).isEmpty();
  }
}
