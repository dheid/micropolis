package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.COMCLR;
import static micropolisj.engine.map.TileConstants.CZB;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CommercialZoneTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;
  private static final int MANY_SCANS = 5_000;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
  }

  private static void scanRepeatedly(CommercialZone zone, int times) {
    for (int i = 0; i < times; i++) {
      zone.processTile(X, Y);
    }
  }

  @Test
  void commercialZoneIsCounted() {
    Micropolis city = cityWith(23, CZB);

    new CommercialZone(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.COMMERCIAL_ZONE)).isEqualTo(1);
  }

  @Test
  void commercialZoneDecaysWithoutPowerAndRoads() {
    Micropolis city = cityWith(24, CZB);

    scanRepeatedly(new CommercialZone(city), MANY_SCANS);

    assertThat(city.getTile(X, Y)).isEqualTo(COMCLR);
  }

  @Test
  void poweredCommercialZoneWithTrafficGrows() {
    Micropolis city = ZoneTown.with(30, COMCLR);

    CommercialZone zone = new CommercialZone(city);
    for (int i = 0; i < MANY_SCANS && city.getTile(ZoneTown.X, ZoneTown.Y) == COMCLR; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }

    assertThat(city.getTile(ZoneTown.X, ZoneTown.Y)).isGreaterThan(COMCLR);
  }
}
