package micropolisj.presentation.client.particle;

import java.util.List;
import java.util.OptionalLong;

/**
 * Several sources as one, so that the weather, the smoke of chimneys and every later effect share
 * the one particle layer of a map. It allocates nothing after its construction.
 */
public final class ParticleMix implements ParticleSource {
  private final ParticleSource[] sources;

  public ParticleMix(List<? extends ParticleSource> sources) {
    this.sources = sources.toArray(new ParticleSource[0]);
  }

  @Override
  public void advance(int millis) {
    for (ParticleSource source : sources) {
      source.advance(millis);
    }
  }

  @Override
  public void forEach(ParticleSink sink) {
    for (ParticleSource source : sources) {
      source.forEach(sink);
    }
  }

  @Override
  public boolean isSettled() {
    for (ParticleSource source : sources) {
      if (!source.isSettled()) {
        return false;
      }
    }
    return true;
  }

  /** The earliest time that a source of the mix needs a frame again, if any does. */
  @Override
  public OptionalLong nextChangeInMillis() {
    long earliest = Long.MAX_VALUE;
    boolean isDue = false;
    for (ParticleSource source : sources) {
      OptionalLong due = source.nextChangeInMillis();
      if (due.isPresent()) {
        earliest = Math.min(earliest, due.getAsLong());
        isDue = true;
      }
    }
    return isDue ? OptionalLong.of(earliest) : OptionalLong.empty();
  }
}
