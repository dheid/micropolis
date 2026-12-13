package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.AIRPORT;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AirportTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
  }

  @Test
  void airportIsCounted() {
    Micropolis city = cityWith(14, AIRPORT);

    new Airport(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.AIRPORT)).isEqualTo(1);
  }
}
