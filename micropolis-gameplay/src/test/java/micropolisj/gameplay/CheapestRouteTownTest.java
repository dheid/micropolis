package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The traffic of a running town with and without {@link CityRule#CHEAPEST_ROUTES}. */
class CheapestRouteTownTest {

  private static final int TICKS = 5000;

  /** The traffic densities of the whole map, row by row. */
  private static List<Integer> traffic(CityRule... switchedOff) {
    CityParts parts = TownFixture.flatParts(7);
    City city = TownFixture.buildTown(new City(parts));
    city.getSettings().setMode(GameMode.MODERN);
    for (CityRule rule : switchedOff) {
      city.getSettings().switchRule(rule, /* on= */ false);
    }
    TownFixture.tick(city, TICKS);
    return densities(parts);
  }

  private static List<Integer> densities(CityParts parts) {
    CityMap map = parts.getMap();
    List<Integer> densities = new ArrayList<>();
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        densities.add(parts.getScans().getTrafficDensity(x, y));
      }
    }
    return densities;
  }

  @Test
  void theSameSeedGivesTheSameTraffic() {
    assertThat(traffic()).anyMatch(density -> density > 0).isEqualTo(traffic());
  }

  @Test
  void theRuleChangesTheTraffic() {
    assertThat(traffic()).isNotEqualTo(traffic(CityRule.CHEAPEST_ROUTES));
  }
}
