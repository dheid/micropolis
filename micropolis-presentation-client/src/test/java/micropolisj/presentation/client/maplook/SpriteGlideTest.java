package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SpriteGlideTest {
  @Test
  void staysAtTheLastPositionAtTheStartOfTheStep() {
    assertThat(SpriteGlide.between(100, 116, 0)).isEqualTo(100);
  }

  @Test
  void isHalfWayAtHalfTheStep() {
    assertThat(SpriteGlide.between(100, 116, 500)).isEqualTo(108);
  }

  @Test
  void reachesTheCurrentPositionAtTheEndOfTheStep() {
    assertThat(SpriteGlide.between(100, 116, 1000)).isEqualTo(116);
  }

  @Test
  void glidesBackWhenTheSpriteMovesBackwards() {
    assertThat(SpriteGlide.between(116, 100, 250)).isEqualTo(112);
  }

  @Test
  void jumpsWhenTheSpriteMovesFarInOneStep() {
    assertThat(SpriteGlide.between(0, 400, 500)).isEqualTo(400);
  }

  @Test
  void rejectsProgressAboveOneThousandPermille() {
    assertThatThrownBy(() -> SpriteGlide.between(0, 16, 1001))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejectsNegativeProgress() {
    assertThatThrownBy(() -> SpriteGlide.between(0, 16, -1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
