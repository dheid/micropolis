package micropolisj.foundation.audio;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class SoundPlacementTest {
  @Test
  void rejectsAPanBeyondASide() {
    assertThatIllegalArgumentException().isThrownBy(() -> new SoundPlacement(1.5f, 1, 1));
  }

  @Test
  void rejectsALevelThatAmplifies() {
    assertThatIllegalArgumentException().isThrownBy(() -> new SoundPlacement(0, 1.5f, 1));
  }

  @Test
  void rejectsANegativeShareOfTheHighFrequencies() {
    assertThatIllegalArgumentException().isThrownBy(() -> new SoundPlacement(0, 1, -0.5f));
  }
}
