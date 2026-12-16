package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.POLICESTATION;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class PoliceStationTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static CityParts cityWith(long seed, char centerTile) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getMap().setTile(X, Y, centerTile);
    return parts;
  }

  @Test
  void policeStationIsCounted() {
    CityParts parts = cityWith(8, POLICESTATION);

    new PoliceStation(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.POLICE_STATION)).isEqualTo(1);
  }

  @Test
  void unpoweredPoliceStationIsCountedAsUnpoweredZone() {
    CityParts parts = cityWith(9, POLICESTATION);

    new PoliceStation(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.UNPOWERED_ZONE)).isEqualTo(1);
  }
}
