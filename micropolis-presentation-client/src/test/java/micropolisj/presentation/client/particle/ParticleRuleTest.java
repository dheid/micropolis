package micropolisj.presentation.client.particle;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ParticleRuleTest {

  @Test
  void rejectsANegativeSpawnRate() {
    assertThatThrownBy(() -> new ParticleRule(-1, 0, 0, 0, 1, 0, 1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejectsALifetimeOfZero() {
    assertThatThrownBy(() -> new ParticleRule(0, 0, 0, 0, 0, 0, 1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejectsASizeOfZero() {
    assertThatThrownBy(() -> new ParticleRule(0, 0, 0, 0, 1, 0, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
