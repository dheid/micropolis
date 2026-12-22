package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class HomePollutionTest {
  /** The center of a residential zone of the highest density, home of 40 residents. */
  private static final char FULL_ZONE = 292;

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();
  private final HomePollution homes = new HomePollution(map, parts.getZones());
  private final OverlayGrid pollution =
      new OverlayGrid(map.getWidth(), map.getHeight(), OverlayGrid.HALF);

  private void eightHouses(int x, int y) {
    for (int dx = -1; dx <= 1; dx++) {
      for (int dy = -1; dy <= 1; dy++) {
        map.setTile(x + dx, y + dy, HOUSE);
      }
    }
    map.setTile(x, y, RESCLR);
  }

  @Test
  void weighsEachHomeByItsResidents() {
    map.setTile(20, 20, FULL_ZONE);
    pollution.setValue(20, 20, 10);
    eightHouses(40, 40);
    pollution.setValue(40, 40, 70);

    assertThat(homes.average(pollution)).isEqualTo(20);
  }

  @Test
  void ignoresPollutionWhereNobodyLives() {
    map.setTile(20, 20, FULL_ZONE);
    pollution.setValue(60, 60, 200);

    assertThat(homes.average(pollution)).isZero();
  }

  @Test
  void isZeroInACityWithoutResidents() {
    pollution.setValue(60, 60, 200);

    assertThat(homes.average(pollution)).isZero();
  }

  @Test
  void theScansReportTheAirAtTheHomes() {
    map.setTile(20, 20, FULL_ZONE);
    parts.getScans().restore(0, 0, 0);
    ((OverlayGrid) parts.getScans().getViews().pollution()).setValue(20, 20, 30);

    assertThat(parts.getScans().getHomePollutionAverage()).isEqualTo(30);
  }
}
