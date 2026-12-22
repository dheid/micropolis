package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.census.TripCensus;
import org.junit.jupiter.api.Test;

/** What the zones tell the trip census (#1274). */
class TripCountingTest {

  // x + y is a multiple of 32, as in ResidentialZoneTest
  private static final int X = 32;
  private static final int Y = 32;
  private static final int SCANS = 200;

  private static TripCensus scanned(char centerTile) {
    CityParts parts = TownFixture.flatParts(5);
    parts.getMap().setTile(X, Y, centerTile);
    ResidentialZone zone = new ResidentialZone(parts);
    for (int i = 0; i < SCANS; i++) {
      zone.processTile(X, Y);
    }
    parts.getCensus().getTrips().closeYear();
    return parts.getCensus().getTrips();
  }

  @Test
  void aFullZoneWithoutARoadCountsTripsWithoutRoad() {
    assertThat(scanned(RZB).getTripsWithoutRoad()).isPositive();
  }

  @Test
  void aFullZoneWithoutARoadHasNoTripThatArrives() {
    assertThat(scanned(RZB).getArrivedPercent()).hasValue(0);
  }

  @Test
  void aZoneWithoutPeopleSendsNoTripAndCountsNone() {
    assertThat(scanned(RESCLR).getArrivedPercent()).isEmpty();
  }
}
