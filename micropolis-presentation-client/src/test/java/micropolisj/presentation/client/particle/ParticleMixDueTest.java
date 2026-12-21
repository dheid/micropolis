package micropolisj.presentation.client.particle;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.OptionalLong;
import org.junit.jupiter.api.Test;

/** A mix of resting sources wakes up when the first of them has something to do. */
class ParticleMixDueTest {

  @Test
  void aSourceHasNothingDueByDefault() {
    assertThat(new RestingSource().nextChangeInMillis()).isEmpty();
  }

  @Test
  void takesTheEarliestDueTime() {
    ParticleMix mix = new ParticleMix(List.of(new DueSource(500), new DueSource(300)));

    assertThat(mix.nextChangeInMillis()).hasValue(300);
  }

  @Test
  void ignoresSourcesWithNothingDue() {
    ParticleMix mix = new ParticleMix(List.of(new RestingSource(), new DueSource(400)));

    assertThat(mix.nextChangeInMillis()).hasValue(400);
  }

  @Test
  void hasNothingDueWithoutDueSources() {
    ParticleMix mix = new ParticleMix(List.of(new RestingSource()));

    assertThat(mix.nextChangeInMillis()).isEqualTo(OptionalLong.empty());
  }
}
