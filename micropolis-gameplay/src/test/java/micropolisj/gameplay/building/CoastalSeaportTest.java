package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.PORT;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class CoastalSeaportTest {

  private static final int X = 32;
  private static final int Y = 32;

  private final CityParts parts = TownFixture.flatParts(1);

  private int coastalSeaports() {
    parts.getMap().setTile(X, Y, PORT);
    new Seaport(parts).processTile(X, Y);
    return parts.getCensus().get(CensusCounter.COASTAL_SEAPORT);
  }

  @Test
  void countsASeaportBesideWater() {
    parts.getMap().setTile(X + 3, Y, RIVER);

    assertThat(coastalSeaports()).isEqualTo(1);
  }

  @Test
  void countsNoSeaportOnDryLand() {
    parts.getMap().setTile(X + 4, Y, RIVER);

    assertThat(coastalSeaports()).isZero();
  }
}
