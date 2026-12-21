package micropolisj.presentation.client.particle;

import java.util.OptionalLong;

/** A source that rests and says after how long it needs a frame again. */
record DueSource(long dueMillis) implements ParticleSource {
  @Override
  public void advance(int millis) {
    // nothing lives
  }

  @Override
  public void forEach(ParticleSink sink) {
    // nothing to give
  }

  @Override
  public boolean isSettled() {
    return true;
  }

  @Override
  public OptionalLong nextChangeInMillis() {
    return OptionalLong.of(dueMillis);
  }
}
