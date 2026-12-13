package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;

class DisastersTest {
  private final CityParts parts = TestTown.flatParts(1);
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
  void aMeltdownLeavesPoweredLandAsItIs() {
    powerEverywhere(TileConstants.ROADS);
    disasters.meltdownAt(30, 30);

    assertThat(parts.getMap().getTile(40, 40)).isEqualTo(TileConstants.ROADS);
  }

  @Test
  void aFloodSparesPoweredLandBesideARiver() {
    powerEverywhere(TileConstants.DIRT);
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      for (int y = 0; y < parts.getMap().getHeight(); y += 2) {
        parts.getMap().setTile(x, y, TileConstants.RIVEDGE);
      }
    }
    disasters.flood();

    assertThat(disasters.getFloodCnt()).isZero();
  }

  private void powerEverywhere(char tile) {
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      for (int y = 0; y < parts.getMap().getHeight(); y++) {
        parts.getMap().setTile(x, y, tile);
        parts.getMap().setTilePower(x, y, true);
      }
    }
  }
}
