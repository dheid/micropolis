package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The bulldozer clears a wind plant like any building of one tile (#398). */
class WindBulldozeTest {

  private final City city = TownFixture.flatCity(1);

  private void buildWind() {
    city.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.WIND, 10, 10);
  }

  @Test
  void isClearedByTheBulldozer() {
    buildWind();
    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, 10, 10);

    assertThat((int) city.getCityMap().getTile(10, 10))
        .isBetween((int) TileConstants.TINYEXP, TileConstants.TINYEXP + 2);
  }

  @Test
  void leavesTheNeighborsWhenBulldozed() {
    TownFixture.buildOk(city, MicropolisTool.ROADS, 9, 9);
    char road = city.getCityMap().getTile(9, 9);
    buildWind();
    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, 10, 10);

    assertThat(city.getCityMap().getTile(9, 9)).isEqualTo(road);
  }
}
