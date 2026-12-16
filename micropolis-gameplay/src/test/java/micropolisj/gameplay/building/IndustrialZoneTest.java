package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.IZB;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.ZoneTown;
import org.junit.jupiter.api.Test;

class IndustrialZoneTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;
  private static final int MANY_SCANS = 5_000;

  private static CityParts cityWith(long seed, char centerTile) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getMap().setTile(X, Y, centerTile);
    return parts;
  }

  private static void scanRepeatedly(IndustrialZone zone, int times) {
    for (int i = 0; i < times; i++) {
      zone.processTile(X, Y);
    }
  }

  @Test
  void industrialZoneIsCounted() {
    CityParts parts = cityWith(25, IZB);

    new IndustrialZone(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.INDUSTRIAL_ZONE)).isEqualTo(1);
  }

  @Test
  void industrialZoneDecaysWithoutPowerAndRoads() {
    CityParts parts = cityWith(26, IZB);

    scanRepeatedly(new IndustrialZone(parts), MANY_SCANS);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(INDCLR);
  }

  @Test
  void poweredIndustrialZoneWithTrafficGrows() {
    CityParts parts = ZoneTown.with(31, INDCLR);

    IndustrialZone zone = new IndustrialZone(parts);
    for (int i = 0;
        i < MANY_SCANS && parts.getMap().getTile(ZoneTown.X, ZoneTown.Y) == INDCLR;
        i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }

    assertThat(parts.getMap().getTile(ZoneTown.X, ZoneTown.Y)).isGreaterThan(INDCLR);
  }
}
