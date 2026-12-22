package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.BRWH;
import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static micropolisj.foundation.map.TileConstants.WOODS;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NightLightsTest {
  @Test
  void aRoadGivesALampLight() {
    assertThat(NightLights.kindOf(ROADS, /* powered= */ false)).isEqualTo(LightKind.LAMP);
  }

  @Test
  void aWideRoadGivesALampLight() {
    assertThat(NightLights.kindOf(WIDE_ROADS, /* powered= */ false)).isEqualTo(LightKind.LAMP);
  }

  @Test
  void aBridgeGivesALampLight() {
    assertThat(NightLights.kindOf(BRWH, /* powered= */ false)).isEqualTo(LightKind.LAMP);
  }

  @Test
  void aPoweredZoneGlowsFaintly() {
    assertThat(NightLights.kindOf(CZB, /* powered= */ true)).isEqualTo(LightKind.GLOW);
  }

  @Test
  void anUnpoweredZoneGivesNoLight() {
    assertThat(NightLights.kindOf(CZB, /* powered= */ false)).isEqualTo(LightKind.NONE);
  }

  @Test
  void aSmallHouseGivesNoLight() {
    assertThat(NightLights.kindOf(HOUSE, /* powered= */ true)).isEqualTo(LightKind.NONE);
  }

  @Test
  void waterGivesNoLight() {
    assertThat(NightLights.kindOf(RIVER, /* powered= */ false)).isEqualTo(LightKind.NONE);
  }

  @Test
  void aForestGivesNoLight() {
    assertThat(NightLights.kindOf(WOODS, /* powered= */ false)).isEqualTo(LightKind.NONE);
  }
}
