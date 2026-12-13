package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.POLICESTATION;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PoliceStationTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
  }

  @Test
  void policeStationIsCounted() {
    Micropolis city = cityWith(8, POLICESTATION);

    new PoliceStation(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.POLICE_STATION)).isEqualTo(1);
  }

  @Test
  void unpoweredPoliceStationIsCountedAsUnpoweredZone() {
    Micropolis city = cityWith(9, POLICESTATION);

    new PoliceStation(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.UNPOWERED_ZONE)).isEqualTo(1);
  }
}
