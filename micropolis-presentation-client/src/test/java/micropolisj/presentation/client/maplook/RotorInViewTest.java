package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.WIND_PLANT;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** Whether a rotor turns in the view, so that it needs frames. */
class RotorInViewTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 10;

  private final City city = new City(new Random(1));
  private final MapView view =
      new MapView(CityMap.DEFAULT_WIDTH, CityMap.DEFAULT_HEIGHT, TILE_SIZE);

  RotorInViewTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private boolean isTurningWith(int x, boolean isPowered) {
    city.getCityMap().setTile(x, 2, WIND_PLANT);
    city.getCityMap().setTilePower(x, 2, isPowered);
    return RotorSpin.isTurningInView(city.getCityMap(), view);
  }

  @Test
  void seesTheRotorOfAPoweredPlantInView() {
    assertThat(isTurningWith(2, /* isPowered= */ true)).isTrue();
  }

  @Test
  void seesNoRotorTurningOnAPlantWithoutPower() {
    assertThat(isTurningWith(2, /* isPowered= */ false)).isFalse();
  }

  @Test
  void seesTheBladesOfAPlantJustBesideTheView() {
    assertThat(isTurningWith(VIEW_TILES, /* isPowered= */ true)).isTrue();
  }

  @Test
  void seesNoRotorOfAFarPlant() {
    assertThat(isTurningWith(VIEW_TILES + 2, /* isPowered= */ true)).isFalse();
  }
}
