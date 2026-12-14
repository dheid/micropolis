package micropolisj.foundation.view;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The appearance of the sprites: which images they use and how many frames they animate. */
class SpriteKindTest {

  @Test
  void theMonsterAnimatesSixteenFrames() {
    assertThat(SpriteKind.GOD.getNumFrames()).isEqualTo(16);
  }
}
