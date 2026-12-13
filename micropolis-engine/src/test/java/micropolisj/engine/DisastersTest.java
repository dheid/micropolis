package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;

class DisastersTest {
  private final Micropolis city = TestTown.flatCity(1);
  private final Disasters disasters = new Disasters(city);

  @Test
  void findsNoPlantToMeltDown() {
    assertThat(disasters.meltdown()).isFalse();
  }

  @Test
  void floodsTheLandBesideARiver() {
    for (int x = 0; x < city.getWidth(); x++) {
      for (int y = 0; y < city.getHeight(); y += 2) {
        city.setTile(x, y, TileConstants.RIVEDGE);
      }
    }
    disasters.flood();

    assertThat(disasters.getFloodCnt()).isPositive();
  }

  @Test
  void aMeltdownLeavesPoweredLandAsItIs() {
    powerEverywhere(TileConstants.ROADS);
    disasters.meltdownAt(30, 30);

    assertThat(city.getTile(40, 40)).isEqualTo(TileConstants.ROADS);
  }

  @Test
  void aFloodSparesPoweredLandBesideARiver() {
    powerEverywhere(TileConstants.DIRT);
    for (int x = 0; x < city.getWidth(); x++) {
      for (int y = 0; y < city.getHeight(); y += 2) {
        city.setTile(x, y, TileConstants.RIVEDGE);
      }
    }
    disasters.flood();

    assertThat(disasters.getFloodCnt()).isZero();
  }

  private void powerEverywhere(char tile) {
    for (int x = 0; x < city.getWidth(); x++) {
      for (int y = 0; y < city.getHeight(); y++) {
        city.setTile(x, y, tile);
        city.setTilePower(x, y, true);
      }
    }
  }
}
