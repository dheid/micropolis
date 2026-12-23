package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FLOOD;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WaterMirrorMaskTest {
  private static final int FIRST_SHORE = 5;

  @Test
  void riverWaterIsMirrored() {
    assertThat(WaterMirror.maskOf(RIVER)).isEqualTo(255);
  }

  @Test
  void channelWaterIsMirrored() {
    assertThat(WaterMirror.maskOf(CHANNEL)).isEqualTo(255);
  }

  @Test
  void floodWaterIsMirrored() {
    assertThat(WaterMirror.maskOf(FLOOD)).isEqualTo(255);
  }

  @Test
  void landIsNotMirrored() {
    assertThat(WaterMirror.maskOf(DIRT)).isZero();
  }

  @Test
  void aRoadIsNotMirrored() {
    assertThat(WaterMirror.maskOf(ROADS)).isZero();
  }

  @Test
  void mirrorsHalfAsMuchOnAShoreWhichIsHalfLand() {
    assertThat(WaterMirror.maskOf(FIRST_SHORE)).isEqualTo(128);
  }
}
