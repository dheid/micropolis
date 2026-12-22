package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.building.MapScan;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The road fund pays two roads for a wide tile, and a city file keeps it (#1144). */
class WideRoadUpkeepTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  WideRoadUpkeepTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    for (int x = 10; x < 13; x++) {
      TownFixture.build(city, MicropolisTool.WIDE_ROADS, x, 10);
    }
  }

  private City reloaded() throws IOException {
    City loaded = new City(TownFixture.flatParts(2));
    loaded.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));
    return loaded;
  }

  @Test
  void isCountedTwiceByTheMapScan() {
    parts.getCensus().clear();
    new MapScan(parts, ModernBuildings.behaviors(parts)).scan(0, parts.getMap().getWidth());

    assertThat(parts.getCensus().get(CensusCounter.ROAD)).isEqualTo(6);
  }

  @Test
  void isAskedForTwiceAfterLoading() throws IOException {
    for (int x = 13; x < 20; x++) {
      TownFixture.build(city, MicropolisTool.WIDE_ROADS, x, 10);
    }

    // 20 tiles of road on the easy level at 0.7 a year
    assertThat(reloaded().getBudgetNumbers().get().getRoadRequest()).isEqualTo(14);
  }

  @Test
  void keepsItsNumberInACityFile() throws IOException {
    assertThat((int) reloaded().getCityMap().getTile(11, 10))
        .isEqualTo((int) TileConstants.WIDE_ROADS);
  }
}
