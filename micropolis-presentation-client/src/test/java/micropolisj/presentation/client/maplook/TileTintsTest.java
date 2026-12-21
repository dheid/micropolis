package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TileTintsTest {
  @Test
  void noneReturnsTheColorItGets() {
    assertThat(TileTints.none().colorOf(2, 0x80123456)).isEqualTo(0x80123456);
  }

  @Test
  void dayLightInTheMiddleOfTheDayIsNone() {
    assertThat(TileTints.dayLight(0.3f)).isSameAs(TileTints.none());
  }

  @Test
  void dayLightInTheMiddleOfTheNightIsTheNightTint() {
    assertThat(TileTints.dayLight(0.8f)).isSameAs(NightTint.night());
  }
}
