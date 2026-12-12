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
}
