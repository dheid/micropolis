package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

class TileAnimationTest {

  @Test
  void animatingAPoweredTileKeepsItPowered() {
    City city = TownFixture.flatCity(1);
    city.getCityMap().setTile(60, 50, TileConstants.FIRE);
    city.getCityMap().setTilePower(60, 50, /* power= */ true);

    city.getSimulation().step().animate();

    assertThat(city.getCityMap().isTilePowered(60, 50)).isTrue();
  }
}
