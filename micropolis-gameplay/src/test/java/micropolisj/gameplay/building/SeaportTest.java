package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.PORT;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class SeaportTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static CityParts cityWith(long seed, char centerTile) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getMap().setTile(X, Y, centerTile);
    return parts;
  }

  @Test
  void seaportIsCounted() {
    CityParts parts = cityWith(15, PORT);

    new Seaport(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.SEAPORT)).isEqualTo(1);
  }

  @Test
  void seaportSpawnsNoShipWithoutPower() {
    CityParts parts = cityWith(16, PORT);

    new Seaport(parts).processTile(X, Y);

    assertThat(parts.getSprites().has(SpriteKind.SHI)).isFalse();
  }
}
