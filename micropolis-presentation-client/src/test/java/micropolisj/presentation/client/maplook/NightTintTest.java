package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
import static micropolisj.foundation.map.TileConstants.TINYEXP;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NightTintTest {
  private final TileTint night = NightTint.night();

  @Test
  void darkensAndBluesAPixel() {
    assertThat(night.colorOf(ROADBASE, 0xFF808080)).isEqualTo(0xFF2C334F);
  }

  @Test
  void keepsABrightPixelOfABuilding() {
    assertThat(night.colorOf(HOUSE, 0xFFFFFFC0)).isEqualTo(0xFFFFFFC0);
  }

  @Test
  void darkensABrightPixelOutsideBuildings() {
    assertThat(night.colorOf(ROADBASE, 0xFFFFFFC0)).isEqualTo(0xFF596677);
  }

  @Test
  void darkensADimPixelOfABuilding() {
    assertThat(night.colorOf(HOUSE, 0xFF404040)).isEqualTo(0xFF161927);
  }

  @Test
  void keepsAFlameOfAFire() {
    assertThat(night.colorOf(FIRE, 0xFFFF0000)).isEqualTo(0xFFFF0000);
  }

  @Test
  void keepsAFlameOfTheLastFireFrame() {
    assertThat(night.colorOf(FIRE + 7, 0xFFFFFF00)).isEqualTo(0xFFFFFF00);
  }

  @Test
  void keepsAFlameOfTheLastExplosionFrame() {
    assertThat(night.colorOf(TINYEXP + 7, 0xFFFF7F00)).isEqualTo(0xFFFF7F00);
  }

  @Test
  void darkensTheGroundAroundAFire() {
    assertThat(night.colorOf(FIRE, 0xFFCC7F66)).isEqualTo(0xFF47323F);
  }

  @Test
  void darkensAFlameColorOutsideFireAndExplosions() {
    assertThat(night.colorOf(ROADBASE, 0xFFFF0000)).isEqualTo(0xFF590000);
  }
}
