package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** What a trip adds to a wide road with {@link CityRule#WIDE_ROADS} (#399). */
class WideRoadDensityTest {

  private static final int ZONE = 30;

  /** A quarter of the 50 that a trip adds to a normal road, rounded down. */
  private static final int WIDE_TRIP = 12;

  private static final int NORMAL_TRIP = 50;

  private final CityParts parts = TownFixture.flatParts(1);

  WideRoadDensityTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    for (int y = 21; y <= 28; y++) {
      parts.getMap().setTile(ZONE, y, WIDE_ROADS);
    }
    parts.getMap().setTile(ZONE, 20, COMBASE);
  }

  private int densityAfterTrips(int trips) {
    TrafficGen traffic = new TrafficGen(parts);
    for (int trip = 0; trip < trips; trip++) {
      traffic.makeTraffic(ZoneType.RESIDENTIAL, ZONE, ZONE);
    }
    return parts.getScans().getTrafficDensity(ZONE, 26);
  }

  @Test
  void aTripAddsAQuarterOfTheDensityToAWideRoad() {
    assertThat(densityAfterTrips(1)).isEqualTo(WIDE_TRIP);
  }

  @Test
  void fourTripsFillAWideRoadLessThanOneFillsANormalOne() {
    assertThat(densityAfterTrips(4)).isEqualTo(4 * WIDE_TRIP).isLessThan(NORMAL_TRIP);
  }

  @Test
  void withoutTheWideRoadRuleAWideRoadFillsAsANormalOne() {
    parts.getSettings().switchRule(CityRule.WIDE_ROADS, /* on= */ false);

    assertThat(densityAfterTrips(1)).isEqualTo(NORMAL_TRIP);
  }

  @Test
  void withoutCongestionCostsAWideRoadFillsAsANormalOne() {
    parts.getSettings().switchRule(CityRule.CONGESTION_COSTS, /* on= */ false);

    assertThat(densityAfterTrips(1)).isEqualTo(NORMAL_TRIP);
  }

  @Test
  void withoutCheapestRoutesAWideRoadFillsAsANormalOne() {
    parts.getSettings().switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ false);

    assertThat(densityAfterTrips(1)).isEqualTo(NORMAL_TRIP);
  }
}
