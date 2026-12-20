package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** Which tiles burn. */
class FireLightTest {
  private static final int FIRE_FRAMES = 8;

  @Test
  void everyImageOfTheFireLoopIsAFire() {
    assertThat(IntStream.range(TileConstants.FIRE, TileConstants.FIRE + FIRE_FRAMES))
        .allMatch(FireLight::isFire);
  }

  @Test
  void rubbleIsNoFire() {
    assertThat(FireLight.isFire(TileConstants.RUBBLE)).isFalse();
  }

  @Test
  void theTileAfterTheFireLoopIsNoFire() {
    assertThat(FireLight.isFire(TileConstants.FIRE + FIRE_FRAMES)).isFalse();
  }

  @Test
  void aNumberWithoutATileIsNoFire() {
    assertThat(FireLight.isFire(-1)).isFalse();
  }
}
