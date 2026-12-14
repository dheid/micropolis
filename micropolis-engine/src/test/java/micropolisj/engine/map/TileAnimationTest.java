package micropolisj.engine.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import org.junit.jupiter.api.Test;

class TileAnimationTest {

  @Test
  void animatingAPoweredTileKeepsItPowered() {
    Micropolis city = TestTown.flatCity(1);
    city.getCityMap().setTile(60, 50, TileConstants.FIRE);
    city.getCityMap().setTilePower(60, 50, /* power= */ true);

    city.getSimulation().step().animate();

    assertThat(city.getCityMap().isTilePowered(60, 50)).isTrue();
  }
}
