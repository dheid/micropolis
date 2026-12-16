package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

class DisastersTest {
  private final CityParts parts = TownFixture.flatParts(1);
  private final Disasters disasters = new Disasters(parts);

  @Test
  void findsNoPlantToMeltDown() {
    assertThat(disasters.meltdown()).isFalse();
  }

  @Test
  void floodsTheLandBesideARiver() {
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      for (int y = 0; y < parts.getMap().getHeight(); y += 2) {
        parts.getMap().setTile(x, y, TileConstants.RIVEDGE);
      }
    }
    disasters.flood();

    assertThat(disasters.getFloodCnt()).isPositive();
  }

  @Test
  void aMeltdownContaminatesPoweredLand() {
    powerEverywhere(TileConstants.LHPOWER);
    disasters.meltdownAt(30, 30);

    assertThat(anyTileIs(TileConstants.RADTILE)).isTrue();
  }

  @Test
  void aFloodSpillsOntoPoweredLandBesideARiver() {
    powerEverywhere(TileConstants.LHPOWER);
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      for (int y = 0; y < parts.getMap().getHeight(); y += 2) {
        parts.getMap().setTile(x, y, TileConstants.RIVEDGE);
      }
    }
    disasters.flood();

    assertThat(disasters.getFloodCnt()).isPositive();
  }

  private boolean anyTileIs(char tile) {
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      for (int y = 0; y < parts.getMap().getHeight(); y++) {
        if (parts.getMap().getTile(x, y) == tile) {
          return true;
        }
      }
    }
    return false;
  }

  private void powerEverywhere(char tile) {
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      for (int y = 0; y < parts.getMap().getHeight(); y++) {
        parts.getMap().setTile(x, y, tile);
        parts.getMap().setTilePower(x, y, /* power= */ true);
      }
    }
  }
}
