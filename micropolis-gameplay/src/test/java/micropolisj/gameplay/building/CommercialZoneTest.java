package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.CZB;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.ZoneTown;
import org.junit.jupiter.api.Test;

class CommercialZoneTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;
  private static final int MANY_SCANS = 5_000;

  private static CityParts cityWith(long seed, char centerTile) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getMap().setTile(X, Y, centerTile);
    return parts;
  }

  private static void scanRepeatedly(CommercialZone zone, int times) {
    for (int i = 0; i < times; i++) {
      zone.processTile(X, Y);
    }
  }

  @Test
  void commercialZoneIsCounted() {
    CityParts parts = cityWith(23, CZB);

    new CommercialZone(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.COMMERCIAL_ZONE)).isEqualTo(1);
  }

  @Test
  void commercialZoneDecaysWithoutPowerAndRoads() {
    CityParts parts = cityWith(24, CZB);

    scanRepeatedly(new CommercialZone(parts), MANY_SCANS);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(COMCLR);
  }

  @Test
  void poweredCommercialZoneWithTrafficGrows() {
    CityParts parts = ZoneTown.with(30, COMCLR);

    CommercialZone zone = new CommercialZone(parts);
    for (int i = 0;
        i < MANY_SCANS && parts.getMap().getTile(ZoneTown.X, ZoneTown.Y) == COMCLR;
        i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }

    assertThat(parts.getMap().getTile(ZoneTown.X, ZoneTown.Y)).isGreaterThan(COMCLR);
  }
}
