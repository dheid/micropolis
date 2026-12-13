package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.FULLSTADIUM;
import static micropolisj.engine.map.TileConstants.STADIUM;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FullStadiumTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
  }

  @Test
  void fullStadiumIsCounted() {
    Micropolis city = cityWith(12, FULLSTADIUM);

    new FullStadium(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.STADIUM)).isEqualTo(1);
  }

  @Test
  void fullStadiumEmptiesAgainWhenTheGameEnds() {
    Micropolis city = cityWith(13, FULLSTADIUM);

    new FullStadium(city).processTile(X, Y);

    assertThat(city.getTile(X, Y)).isEqualTo(STADIUM);
  }
}
