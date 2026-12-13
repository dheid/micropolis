package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.FIRESTATION;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FireStationTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
  }

  @Test
  void fireStationIsCounted() {
    Micropolis city = cityWith(6, FIRESTATION);

    new FireStation(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.FIRE_STATION)).isEqualTo(1);
  }

  @Test
  void unpoweredFireStationIsCountedAsUnpoweredZone() {
    Micropolis city = cityWith(7, FIRESTATION);

    new FireStation(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.UNPOWERED_ZONE)).isEqualTo(1);
  }
}
