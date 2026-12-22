package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.maplook.effect.HeatHaze;
import micropolisj.presentation.client.maplook.motion.ZoneLevels;
import micropolisj.presentation.client.maplook.terrain.FrameBlend;
import micropolisj.presentation.client.maplook.terrain.GroundVariation;
import micropolisj.presentation.client.maplook.terrain.TreeSway;
import micropolisj.presentation.client.maplook.terrain.WaterDepth;
import org.junit.jupiter.api.Test;

/** A number of the modern mode is not taken for the classic tile in its low ten bits. */
class ModernTileLookTest {
  private static final int MODERN = 1024;
  private static final int SMOKING_CHIMNEY = 884;

  @Test
  void isNoWood() {
    assertThat(TreeSway.isTree(MODERN + TileConstants.WOODS_LOW)).isFalse();
  }

  @Test
  void isNoNaturalGround() {
    assertThat(GroundVariation.isNaturalGround(MODERN)).isFalse();
  }

  @Test
  void isNoWater() {
    assertThat(WaterDepth.isWater(MODERN + TileConstants.RIVER)).isFalse();
  }

  @Test
  void blendsNoImages() {
    assertThat(FrameBlend.blends(MODERN + SMOKING_CHIMNEY)).isFalse();
  }

  @Test
  void heatsNoAir() {
    assertThat(HeatHaze.heatOf(MODERN + TileConstants.POWERPLANT)).isZero();
  }

  @Test
  void isNoZoneLevel() {
    assertThat(ZoneLevels.levelOf(MODERN + TileConstants.RESCLR)).isEqualTo(ZoneLevels.NO_LEVEL);
  }

  @Test
  void isUpscaledAsAnyBuilding() {
    assertThat(UpscaleChoice.isUpscaled(MODERN + TileConstants.WOODS_LOW)).isTrue();
  }
}
