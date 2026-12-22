package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.SOLAR_PLANT;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

class PanelGlintInViewTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 10;

  private final City city = new City(new Random(1));
  private final MapView view =
      new MapView(CityMap.DEFAULT_WIDTH, CityMap.DEFAULT_HEIGHT, TILE_SIZE);

  PanelGlintInViewTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private void plant(int x, boolean isPowered) {
    city.getCityMap().setTile(x, 2, SOLAR_PLANT);
    city.getCityMap().setTilePower(x, 2, isPowered);
  }

  @Test
  void seesAPoweredPlantInView() {
    plant(2, /* isPowered= */ true);
    assertThat(PanelGlint.litPlantsInView(city.getCityMap(), view))
        .containsExactly(new CityLocation(2, 2));
  }

  @Test
  void seesNoPlantWithoutPower() {
    plant(2, /* isPowered= */ false);
    assertThat(PanelGlint.litPlantsInView(city.getCityMap(), view)).isEmpty();
  }

  @Test
  void seesThePanelsOfAPlantWhoseCenterIsJustBesideTheView() {
    plant(VIEW_TILES, /* isPowered= */ true);
    assertThat(PanelGlint.litPlantsInView(city.getCityMap(), view)).hasSize(1);
  }

  @Test
  void seesNoFarPlant() {
    plant(VIEW_TILES + 2, /* isPowered= */ true);
    assertThat(PanelGlint.litPlantsInView(city.getCityMap(), view)).isEmpty();
  }
}
