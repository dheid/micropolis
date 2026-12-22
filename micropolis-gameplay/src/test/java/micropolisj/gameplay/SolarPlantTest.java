package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.building.MapScan;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A solar plant in a running city (#1143). */
class SolarPlantTest {

  private static final int PLANT = 10;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  SolarPlantTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.SOLAR, PLANT, PLANT);
    TownFixture.buildOk(city, MicropolisTool.WIRE, PLANT + 2, PLANT);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, PLANT + 4, PLANT);
  }

  @Test
  void powersAZoneThatIsWiredToItAlone() {
    TownFixture.tick(city, 64);

    assertThat(city.getCityMap().isTilePowered(PLANT + 4, PLANT)).isTrue();
  }

  @Test
  void isCountedByTheCensus() {
    parts.getCensus().clear();
    new MapScan(parts, ModernBuildings.behaviors(parts)).scan(0, parts.getMap().getWidth());

    assertThat(parts.getCensus().get(CensusCounter.SOLAR_PLANT)).isEqualTo(1);
  }

  @Test
  void suppliesACapacityOf325() {
    parts.getPowerGrid().restore();

    assertThat(parts.getPowerGrid().getPowerCapacity()).isEqualTo(325);
  }

  @Test
  void pollutesNothing() {
    TownFixture.tick(city, 64);

    assertThat(city.getMapSource().overlays().pollution().valueAt(PLANT, PLANT)).isZero();
  }

  @Test
  void repairsATileThatWasCleared() {
    city.getCityMap().setTile(PLANT - 1, PLANT - 1, TileConstants.DIRT);
    TownFixture.tick(city, 200);

    assertThat((int) city.getCityMap().getTile(PLANT - 1, PLANT - 1))
        .isEqualTo(TileConstants.SOLAR_PLANT - 4);
  }
}
