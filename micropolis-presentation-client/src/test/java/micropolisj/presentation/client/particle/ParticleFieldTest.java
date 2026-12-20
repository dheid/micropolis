package micropolisj.presentation.client.particle;

import static micropolisj.presentation.client.particle.Fields.DRIFT;
import static micropolisj.presentation.client.particle.Fields.after;
import static micropolisj.presentation.client.particle.Fields.field;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class ParticleFieldTest {

  @Test
  void reportsTheSameDotsForTheSameSeedAndCalls() {
    assertThat(after(field(DRIFT, 100), 130, 20))
        .isNotEmpty()
        .isEqualTo(after(field(DRIFT, 100), 130, 20));
  }

  @Test
  void changesNothingWhenNoTimePasses() {
    ParticleField field = field(DRIFT, 100);
    List<Dot> before = after(field, 1000, 1);

    assertThat(after(field, 0, 1)).isEqualTo(before);
  }

  @Test
  void removesAParticleAfterItsLifetime() {
    ParticleField field = field(new ParticleRule(1, 0, 0, 0, 500, -1, 1), 1);
    field.advance(1000);
    field.advance(600);

    assertThat(field.getCount()).isZero();
  }

  @Test
  void removesAParticleThatLeavesTheView() {
    ParticleField field = field(new ParticleRule(1, 0, 2, 0, 5000, -1, 1), 1);
    field.advance(1000);
    field.advance(600);

    assertThat(field.getCount()).isZero();
  }

  @Test
  void letsARisingParticleStartAtTheBottomAndMove() {
    ParticleField field = field(new ParticleRule(1, 0, -0.5f, 0, 5000, 3, 4), 1);
    field.advance(1000);

    assertThat(after(field, 500, 1))
        .singleElement()
        .satisfies(dot ->
            assertThat(dot).extracting(Dot::y, Dot::size, Dot::argb).containsExactly(0.75f, 4f, 3));
  }

  @Test
  void rejectsNegativeTime() {
    assertThatThrownBy(() -> field(DRIFT, 3).advance(-1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
