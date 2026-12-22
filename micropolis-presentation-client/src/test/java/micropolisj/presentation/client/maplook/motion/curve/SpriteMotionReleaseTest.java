package micropolisj.presentation.client.maplook.motion.curve;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class SpriteMotionReleaseTest {
  private final SpriteMotion motion = new SpriteMotion();

  @Test
  void letsADiscardedSpriteGo() {
    assertThat(recordedSprite().isReleased()).isTrue();
  }

  private ReleaseProbe recordedSprite() {
    CurveSprite ship = new CurveSprite(SpriteKind.SHI, 0, 0, 1);
    ship.step(motion, 8, 0, 1);
    return new ReleaseProbe(ship);
  }
}
