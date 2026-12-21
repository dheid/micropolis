package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LightKindTest {
  @Test
  void aFloodlightIsStrongerThanALamp() {
    assertThat(LightKind.FLOODLIGHT.getStrength()).isGreaterThan(LightKind.LAMP.getStrength());
  }

  @Test
  void aLampIsStrongerThanTheGlowOfAZone() {
    assertThat(LightKind.LAMP.getStrength()).isGreaterThan(LightKind.GLOW.getStrength());
  }

  @Test
  void theGlowOfAZoneCanBeSeen() {
    assertThat(LightKind.GLOW.getStrength()).isPositive();
  }

  @Test
  void noLightIsStrongerThanAPixelCanHold() {
    assertThat(LightKind.FLOODLIGHT.getStrength()).isLessThanOrEqualTo(255);
  }

  @Test
  void noTileGivesLightWithoutAKind() {
    assertThat(LightKind.NONE.getStrength()).isZero();
  }

  @Test
  void aLampIsWarmerThanAFloodlight() {
    assertThat(warmth(LightKind.LAMP)).isGreaterThan(warmth(LightKind.FLOODLIGHT));
  }

  @Test
  void theGlowHasTheColorOfTheLamps() {
    assertThat(LightKind.GLOW.getRgb()).isEqualTo(LightKind.LAMP.getRgb());
  }

  private static int warmth(LightKind kind) {
    int red = kind.getRgb() >> 16 & 0xff;
    int blue = kind.getRgb() & 0xff;
    return red - blue;
  }
}
