package micropolisj.presentation.client.particle;

import static micropolisj.presentation.client.particle.Fields.DRIFT;
import static micropolisj.presentation.client.particle.Fields.after;
import static micropolisj.presentation.client.particle.Fields.field;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ParticleSpawningTest {

  @Test
  void spawnsTheRateOverOneLongCall() {
    assertThat(after(field(DRIFT, 100), 1000, 1)).hasSize(10);
  }

  @Test
  void keepsUnspentTimeOverShortCalls() {
    assertThat(after(field(DRIFT, 100), 25, 40)).hasSize(10);
  }

  @Test
  void neverHoldsMoreThanItsCapacity() {
    assertThat(after(field(DRIFT, 3), 1000, 3)).hasSize(3);
  }

  @Test
  void staysEmptyWithoutASpawnRate() {
    assertThat(after(field(new ParticleRule(0, 0, 0, 0, 500, -1, 1), 3), 1000, 3)).isEmpty();
  }
}
