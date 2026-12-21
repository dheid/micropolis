package micropolisj.presentation.client.particle;

import java.util.ArrayList;
import java.util.List;

/** Collects the dots of a field. */
final class DotList implements ParticleSink {
  private final List<Dot> dots = new ArrayList<>();

  static List<Dot> dotsOf(ParticleSource field) {
    DotList list = new DotList();
    field.forEach(list);
    return list.dots;
  }

  @Override
  public void dot(float x, float y, float size, int argb) {
    dots.add(new Dot(x, y, size, argb));
  }
}
