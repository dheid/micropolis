package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MiniMapPulseTest {
  @Test
  void startsAsAFullyVisiblePoint() {
    assertThat(MiniMapPulse.after(0)).isEqualTo(new MiniMapPulse(0f, 1f));
  }

  @Test
  void hasItsFullSizeAndNoOpacityAfterTheCycle() {
    assertThat(MiniMapPulse.after(MiniMapPulse.PULSE_MILLIS))
        .isEqualTo(new MiniMapPulse(MiniMapPulse.PULSE_TILES, 0f));
  }

  @Test
  void growsAndFadesInBetween() {
    MiniMapPulse middle = MiniMapPulse.after(MiniMapPulse.PULSE_MILLIS / 2);

    assertThat(middle.radiusTiles()).isEqualTo(MiniMapPulse.PULSE_TILES / 2f);
  }

  @Test
  void fadesInBetween() {
    assertThat(MiniMapPulse.after(MiniMapPulse.PULSE_MILLIS / 2).opacity()).isEqualTo(0.5f);
  }

  @Test
  void startsAgainAfterTheCycle() {
    assertThat(MiniMapPulse.after(MiniMapPulse.PULSE_MILLIS + MiniMapPulse.PULSE_MILLIS / 2))
        .isEqualTo(MiniMapPulse.after(MiniMapPulse.PULSE_MILLIS / 2));
  }

  @Test
  void growsToSixTilesInOneAndAFifthSeconds() {
    assertThat(new int[] {MiniMapPulse.PULSE_TILES, MiniMapPulse.PULSE_MILLIS})
        .containsExactly(6, 1200);
  }
}
