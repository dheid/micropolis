package micropolisj.gameplay.building;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

/** A grid of streets spreads the trips of the modern mode better than one trunk road. */
class GridTrafficTest {

  private static final int TRIPS = 12;

  private static int peakOf(StreetLayout layout) {
    layout.sendTrips();
    return layout.peakOnTheParallelRoads();
  }

  @Test
  void aGridHasALowerPeakOfTrafficThanOneTrunkRoad() {
    assertThat(peakOf(StreetLayout.grid())).isLessThan(peakOf(StreetLayout.trunk()));
  }

  @Test
  void everyTripArrivesOnTheTrunkRoad() {
    assertThat(StreetLayout.trunk().sendTrips()).isEqualTo(TRIPS);
  }

  @Test
  void everyTripArrivesOnTheGrid() {
    assertThat(StreetLayout.grid().sendTrips()).isEqualTo(TRIPS);
  }

  @Test
  void everyTripArrivesWithoutCongestionCosts() {
    StreetLayout layout = StreetLayout.grid();
    layout.getParts().getSettings().switchRule(CityRule.CONGESTION_COSTS, /* on= */ false);

    assertThat(layout.sendTrips()).isEqualTo(TRIPS);
  }
}
