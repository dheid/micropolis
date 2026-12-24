package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Whether a stroke would build, asked without building it. */
class PossibleStrokeTest {
  private static final int PLACE = 10;

  private final City city = new City(new Random(1));

  @BeforeEach
  void flatten() {
    for (int x = 0; x < city.getCityMap().getWidth(); x++) {
      for (int y = 0; y < city.getCityMap().getHeight(); y++) {
        city.getCityMap().setTile(x, y, TileConstants.DIRT);
      }
    }
    city.getBudget().setTotalFunds(1_000_000);
  }

  private boolean canBuildStationAt(int x, int y) {
    return MicropolisTool.POLICE.beginStroke(city.getToolTarget(), x, y).isApplicable();
  }

  @Test
  void buildsOnFreeLand() {
    assertThat(canBuildStationAt(PLACE, PLACE)).isTrue();
  }

  @Test
  void buildsNothingInWater() {
    city.getCityMap().setTile(PLACE, PLACE, TileConstants.RIVER);

    assertThat(canBuildStationAt(PLACE, PLACE)).isFalse();
  }

  @Test
  void buildsNothingBeyondTheEdge() {
    assertThat(canBuildStationAt(0, 0)).isFalse();
  }

  @Test
  void buildsNothingTheCityCannotPay() {
    city.getBudget().setTotalFunds(1);

    assertThat(canBuildStationAt(PLACE, PLACE)).isFalse();
  }

  @Test
  void buildsNothingWithAToolWhoseRuleIsOff() {
    assertThat(MicropolisTool.MUSEUM.beginStroke(city.getToolTarget(), PLACE, PLACE).isApplicable())
        .isFalse();
  }
}
