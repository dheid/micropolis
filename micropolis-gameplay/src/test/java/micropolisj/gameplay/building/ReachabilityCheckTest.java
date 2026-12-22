package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.FlatParts;
import micropolisj.gameplay.ZoneTown;
import org.junit.jupiter.api.Test;

/** The look for a destination before a home that sent no trip grows. */
class ReachabilityCheckTest {

  private static final int SCANS = 2_000;

  private final DeadEndTown town = new DeadEndTown(RESCLR, FlatParts.drawing(new NoTripDice()));
  private final CityParts parts = town.getParts();

  ReachabilityCheckTest() {
    town.leadTo(COMBASE);
    parts.getMap().setTile(ZoneTown.X - 1, ZoneTown.Y - 1, HOUSE);
    parts.getCensus().getTrips().clear();
    ResidentialZone zone = new ResidentialZone(parts);
    // Stops with the first growth, long before the home is large enough to send a trip anyway.
    for (int i = 0; i < SCANS && parts.getZones().countHouses(ZoneTown.X, ZoneTown.Y) == 1; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }
    parts.getCensus().getTrips().closeYear();
  }

  @Test
  void countsNoTrip() {
    assertThat(parts.getCensus().getTrips().getArrivedPercent()).isEmpty();
  }

  @Test
  void leavesNoTraffic() {
    assertThat(parts.getScans().getTrafficDensity(ZoneTown.X, ZoneTown.Y - 2)).isZero();
  }
}
