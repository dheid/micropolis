package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.STADIUM;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class EmptyStadiumTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static CityParts cityWith(long seed, char centerTile) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getMap().setTile(X, Y, centerTile);
    return parts;
  }

  @Test
  void emptyStadiumIsCounted() {
    CityParts parts = cityWith(10, STADIUM);

    new EmptyStadium(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.STADIUM)).isEqualTo(1);
  }

  @Test
  void emptyStadiumStaysEmptyWithoutPower() {
    CityParts parts = cityWith(11, STADIUM);

    new EmptyStadium(parts).processTile(X, Y);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(STADIUM);
  }
}
