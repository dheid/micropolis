package micropolisj.presentation.client.particle;

import static micropolisj.presentation.client.particle.Fields.DRIFT;
import static micropolisj.presentation.client.particle.Fields.field;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Several sources drawn as one. */
class ParticleMixTest {
  private final ParticleField first = field(DRIFT, 100);
  private final ParticleField second = field(DRIFT, 100);
  private final ParticleMix mix = new ParticleMix(List.of(first, second));

  @Test
  void advancesEverySource() {
    mix.advance(1000);

    assertThat(List.of(first.getCount(), second.getCount())).allMatch(count -> count > 0);
  }

  @Test
  void givesTheParticlesOfEverySourceInOrder() {
    mix.advance(1000);
    List<Dot> expected = DotList.dotsOf(first);
    expected.addAll(DotList.dotsOf(second));

    assertThat(DotList.dotsOf(mix)).containsExactlyElementsOf(expected);
  }
}
