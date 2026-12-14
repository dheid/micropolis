package micropolisj.engine.building;

import static micropolisj.foundation.map.TileConstants.AIRPORT;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.CensusCounter;
import micropolisj.engine.CityParts;
import micropolisj.engine.TestTown;
import org.junit.jupiter.api.Test;

class AirportTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static CityParts cityWith(long seed, char centerTile) {
    CityParts parts = TestTown.flatParts(seed);
    parts.getMap().setTile(X, Y, centerTile);
    return parts;
  }

  @Test
  void airportIsCounted() {
    CityParts parts = cityWith(14, AIRPORT);

    new Airport(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.AIRPORT)).isEqualTo(1);
  }
}
