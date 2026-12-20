package micropolisj.presentation.client.particle;

import static micropolisj.presentation.client.particle.Fields.DRIFT;
import static micropolisj.presentation.client.particle.Fields.field;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** A mix needs frames as long as one of its sources does. */
class ParticleMixSettlingTest {

  @Test
  void isSettledWhenEverySourceIs() {
    ParticleMix mix = new ParticleMix(List.of(new RestingSource(), new RestingSource()));

    assertThat(mix.isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileOneSourceIsNot() {
    ParticleMix mix = new ParticleMix(List.of(new RestingSource(), field(DRIFT, 100)));

    assertThat(mix.isSettled()).isFalse();
  }

  @Test
  void aFieldIsNeverSettled() {
    assertThat(field(DRIFT, 100).isSettled()).isFalse();
  }
}
