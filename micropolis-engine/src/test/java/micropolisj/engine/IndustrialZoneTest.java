package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.INDCLR;
import static micropolisj.engine.map.TileConstants.IZB;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class IndustrialZoneTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;
  private static final int MANY_SCANS = 5_000;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
  }

  private static void scanRepeatedly(IndustrialZone zone, int times) {
    for (int i = 0; i < times; i++) {
      zone.processTile(X, Y);
    }
  }

  @Test
  void industrialZoneIsCounted() {
    Micropolis city = cityWith(25, IZB);

    new IndustrialZone(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.INDUSTRIAL_ZONE)).isEqualTo(1);
  }

  @Test
  void industrialZoneDecaysWithoutPowerAndRoads() {
    Micropolis city = cityWith(26, IZB);

    scanRepeatedly(new IndustrialZone(city), MANY_SCANS);

    assertThat(city.getTile(X, Y)).isEqualTo(INDCLR);
  }

  @Test
  void poweredIndustrialZoneWithTrafficGrows() {
    Micropolis city = ZoneTown.with(31, INDCLR);

    IndustrialZone zone = new IndustrialZone(city);
    for (int i = 0; i < MANY_SCANS && city.getTile(ZoneTown.X, ZoneTown.Y) == INDCLR; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }

    assertThat(city.getTile(ZoneTown.X, ZoneTown.Y)).isGreaterThan(INDCLR);
  }
}
