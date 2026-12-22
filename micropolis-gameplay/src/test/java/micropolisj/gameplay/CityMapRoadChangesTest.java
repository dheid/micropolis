package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

class CityMapRoadChangesTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();

  private int changesOfSetting(char first, char second) {
    map.setTile(5, 5, first);
    int before = map.getRoadChanges();
    map.setTile(5, 5, second);
    return map.getRoadChanges() - before;
  }

  @Test
  void countsANewRoad() {
    assertThat(changesOfSetting(TileConstants.DIRT, TileConstants.ROADS)).isEqualTo(1);
  }

  @Test
  void countsARemovedRoad() {
    assertThat(changesOfSetting(TileConstants.ROADS, TileConstants.RUBBLE)).isEqualTo(1);
  }

  @Test
  void ignoresARoadThatOnlyLooksDifferent() {
    assertThat(changesOfSetting(TileConstants.ROADS, (char) (TileConstants.ROADS + 16))).isZero();
  }

  @Test
  void countsANewWholeMap() {
    int before = map.getRoadChanges();

    parts.getMapEvents().wholeMapChanged();

    assertThat(map.getRoadChanges()).isEqualTo(before + 1);
  }
}
