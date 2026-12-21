package micropolisj.presentation.client.maplook.motion;

import java.util.ArrayList;
import java.util.List;
import micropolisj.presentation.client.particle.ParticleSink;
import micropolisj.presentation.client.particle.ParticleSource;

/** Collects the particles of a source. */
final class PuffList implements ParticleSink {
  private final List<Puff> puffs = new ArrayList<>();

  static List<Puff> puffsOf(ParticleSource source) {
    PuffList list = new PuffList();
    source.forEach(list);
    return list.puffs;
  }

  @Override
  public void dot(float x, float y, float size, int argb) {
    puffs.add(new Puff(x, y, size, argb));
  }
}
