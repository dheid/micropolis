package micropolisj.presentation.client.particle;

import java.util.List;
import java.util.Random;

/** Builds fields with a fixed seed and lets them run. */
final class Fields {
  static final ParticleRule DRIFT = new ParticleRule(10, 0.1f, 0.2f, 0.05f, 5000, -1, 2);

  private Fields() {}

  static ParticleField field(ParticleRule rule, int capacity) {
    return new ParticleField(rule, new Random(7), capacity);
  }

  static List<Dot> after(ParticleField field, int millis, int calls) {
    for (int i = 0; i < calls; i++) {
      field.advance(millis);
    }
    return DotList.dotsOf(field);
  }
}
