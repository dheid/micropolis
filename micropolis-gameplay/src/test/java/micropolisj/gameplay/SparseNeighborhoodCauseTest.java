package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.LHTHR;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

/** Eight houses that wait for a denser neighborhood say so. */
class SparseNeighborhoodCauseTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final City city = TownFixture.flatCity(1);

  /** Builds a powered residential zone with this many houses. */
  private void buildHouses(int houses) {
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);
    city.getCityMap().setTilePower(X, Y, /* power= */ true);
    int left = houses;
    for (int lot = 0; left > 0; lot++) {
      int x = X - 1 + lot % 3;
      int y = Y - 1 + lot / 3;
      if (x != X || y != Y) {
        city.getCityMap().setTile(x, y, LHTHR);
        city.getCityMap().setTilePower(x, y, /* power= */ true);
        left--;
      }
    }
  }

  private List<ZoneCause> causesAt(int x, int density) {
    return ZoneCausesFixture.causesAt(city, new FixedDemand(500, 0, 0), density, 200, x, Y);
  }

  @Test
  void namesTheSparseNeighborhoodOfEightHouses() {
    buildHouses(8);

    assertThat(causesAt(X, 64)).contains(ZoneCause.SPARSE_NEIGHBORHOOD);
  }

  @Test
  void namesItOnAHouseBesideTheCenterToo() {
    buildHouses(8);

    assertThat(causesAt(X + 1, 64)).contains(ZoneCause.SPARSE_NEIGHBORHOOD);
  }

  @Test
  void namesNothingInADenseNeighborhood() {
    buildHouses(8);

    assertThat(causesAt(X, 65)).doesNotContain(ZoneCause.SPARSE_NEIGHBORHOOD);
  }

  @Test
  void namesNothingForSevenHouses() {
    buildHouses(7);

    assertThat(causesAt(X, 64)).doesNotContain(ZoneCause.SPARSE_NEIGHBORHOOD);
  }

  @Test
  void namesNothingWhereHousesBecomeBlocksAnyway() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.HOUSES_GROW_INTO_BLOCKS, /* on= */ true);
    buildHouses(8);

    assertThat(causesAt(X, 64)).doesNotContain(ZoneCause.SPARSE_NEIGHBORHOOD);
  }
}
