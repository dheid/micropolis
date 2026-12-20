package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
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
}
