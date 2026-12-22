package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.CZB;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

/** A commercial zone that is as large as its land value allows says so. */
class LandValueLimitCauseTest {
  private static final int X = 30;
  private static final int Y = 30;
  private static final int TILES_PER_ZONE = 9;

  private final City city = TownFixture.flatCity(1);

  /** The causes at a powered, wanted shop of this population on land of this value. */
  private List<ZoneCause> causesAt(int population, int landValue) {
    return causesAt(population, landValue, /* demand= */ 500, /* power= */ true);
  }

  private List<ZoneCause> causesAt(int population, int landValue, int demand, boolean power) {
    TownFixture.buildOk(city, MicropolisTool.COMMERCIAL, X, Y);
    city.getCityMap().setTile(X, Y, (char) (CZB + (population - 1) * TILES_PER_ZONE));
    city.getCityMap().setTilePower(X, Y, power);
    return ZoneCausesFixture.causesAt(city, new FixedDemand(0, demand, 0), 0, landValue, X, Y);
  }

  @Test
  void namesTheLandValueThatHoldsAShopBack() {
    assertThat(causesAt(3, 64)).contains(ZoneCause.LAND_VALUE_LIMITS_SIZE);
  }

  @Test
  void namesNothingWhereTheLandValueAllowsMore() {
    assertThat(causesAt(3, 96)).doesNotContain(ZoneCause.LAND_VALUE_LIMITS_SIZE);
  }

  @Test
  void namesNoLandValueForAShopOfTheLargestSize() {
    assertThat(causesAt(5, 0)).doesNotContain(ZoneCause.LAND_VALUE_LIMITS_SIZE);
  }

  @Test
  void namesNoLandValueWithoutDemand() {
    assertThat(causesAt(3, 64, /* demand= */ 0, /* power= */ true))
        .doesNotContain(ZoneCause.LAND_VALUE_LIMITS_SIZE);
  }

  @Test
  void namesNoLandValueWithoutPower() {
    assertThat(causesAt(3, 64, /* demand= */ 500, /* power= */ false))
        .doesNotContain(ZoneCause.LAND_VALUE_LIMITS_SIZE);
  }
}
