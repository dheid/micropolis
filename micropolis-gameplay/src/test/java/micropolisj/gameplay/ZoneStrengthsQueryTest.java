package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.view.ZoneStrength;
import org.junit.jupiter.api.Test;

/** The query tool tells the strengths of the home or shop whose tile was asked. */
class ZoneStrengthsQueryTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final City city = TownFixture.flatCity(1);

  /** The strengths told at a tile of a zone with water four columns right of its center. */
  private List<ZoneStrength> strengthsBesideWater(
      MicropolisTool tool, GameMode mode, int column, int row) {
    city.getSettings().setMode(mode);
    TownFixture.buildOk(city, tool, X, Y);
    for (int water = Y; water < Y + 4; water++) {
      city.getCityMap().setTile(X + 4, water, RIVER);
    }
    return city.getZoneQuery().statusAt(column, row).getStrengths();
  }

  @Test
  void tellsTheStrengthsAroundTheCenterOfTheZone() {
    // a corner of the zone, five columns from the water
    assertThat(strengthsBesideWater(MicropolisTool.RESIDENTIAL, GameMode.MODERN, X - 1, Y - 1))
        .containsExactly(ZoneStrength.WATER_NEARBY);
  }

  @Test
  void tellsThemForAShop() {
    assertThat(strengthsBesideWater(MicropolisTool.COMMERCIAL, GameMode.MODERN, X, Y))
        .containsExactly(ZoneStrength.WATER_NEARBY);
  }

  @Test
  void aFactoryHasNone() {
    assertThat(strengthsBesideWater(MicropolisTool.INDUSTRIAL, GameMode.MODERN, X, Y)).isEmpty();
  }

  @Test
  void aRoadHasNone() {
    assertThat(strengthsBesideWater(MicropolisTool.ROADS, GameMode.MODERN, X, Y)).isEmpty();
  }

  @Test
  void theClassicModeHasNone() {
    assertThat(strengthsBesideWater(MicropolisTool.RESIDENTIAL, GameMode.CLASSIC, X, Y)).isEmpty();
  }
}
