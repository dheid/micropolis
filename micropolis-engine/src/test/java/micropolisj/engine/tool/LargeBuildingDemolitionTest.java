package micropolisj.engine.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class LargeBuildingDemolitionTest {
  private static final int CENTER = 20;

  private final Micropolis city = new Micropolis(new Random(1));

  private boolean bulldozingAfterBuilding(MicropolisTool building) {
    for (int x = 0; x < city.getCityMap().getWidth(); x++) {
      for (int y = 0; y < city.getCityMap().getHeight(); y++) {
        city.getCityMap().setTile(x, y, TileConstants.DIRT);
      }
    }
    city.getBudget().setTotalFunds(1_000_000);
    building.beginStroke(city.getToolTarget(), CENTER, CENTER).apply();
    return MicropolisTool.BULLDOZER
        .beginStroke(city.getToolTarget(), CENTER, CENTER)
        .demolishesLargeBuilding();
  }

  @ParameterizedTest
  @EnumSource(names = {"STADIUM", "SEAPORT", "AIRPORT", "POWERPLANT", "NUCLEAR"})
  void isReportedForLargeBuildings(MicropolisTool building) {
    assertThat(bulldozingAfterBuilding(building)).isTrue();
  }

  @ParameterizedTest
  @EnumSource(names = {"RESIDENTIAL", "COMMERCIAL", "INDUSTRIAL", "POLICE", "FIRE", "ROADS"})
  void isNotReportedForSmallOnes(MicropolisTool building) {
    assertThat(bulldozingAfterBuilding(building)).isFalse();
  }
}
