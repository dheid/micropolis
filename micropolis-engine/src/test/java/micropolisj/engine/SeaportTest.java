package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.PORT;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SeaportTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
  }

  @Test
  void seaportIsCounted() {
    Micropolis city = cityWith(15, PORT);

    new Seaport(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.SEAPORT)).isEqualTo(1);
  }

  @Test
  void seaportSpawnsNoShipWithoutPower() {
    Micropolis city = cityWith(16, PORT);

    new Seaport(city).processTile(X, Y);

    assertThat(city.hasSprite(SpriteKind.SHI)).isFalse();
  }
}
