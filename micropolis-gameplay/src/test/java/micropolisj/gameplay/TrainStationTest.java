package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.building.MapScan;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A train station needs power and is counted; it has no effect on trips yet (#1145). */
class TrainStationTest {

  private static final int STATION = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  TrainStationTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.TRAIN_STATION, STATION, STATION);
  }

  private int counted(CensusCounter counter) {
    parts.getCensus().clear();
    new MapScan(parts, ModernBuildings.behaviors(parts)).scan(0, parts.getMap().getWidth());
    return parts.getCensus().get(counter);
  }

  @Test
  void isCountedByTheCensus() {
    assertThat(counted(CensusCounter.TRAIN_STATION)).isEqualTo(1);
  }

  @Test
  void countsAsAZoneWithoutPowerWhileItHasNone() {
    assertThat(counted(CensusCounter.UNPOWERED_ZONE)).isEqualTo(1);
  }

  @Test
  void isNamedByTheQueryWithDescription38() {
    assertThat(city.getZoneQuery().statusAt(STATION, STATION).getBuilding()).isEqualTo(38);
  }

  @Test
  void repairsATileThatWasCleared() {
    city.getCityMap().setTile(STATION - 1, STATION - 1, TileConstants.DIRT);
    TownFixture.tick(city, 200);

    assertThat((int) city.getCityMap().getTile(STATION - 1, STATION - 1))
        .isEqualTo(TileConstants.TRAIN_STATION - 4);
  }
}
