package micropolisj.presentation.client.particle;

/** A source that makes nothing and says so. */
final class RestingSource implements ParticleSource {
  @Override
  public void advance(int millis) {
    // nothing lives and nothing is made
  }

  @Override
  public void forEach(ParticleSink sink) {
    // nothing to give
  }

  @Override
  public boolean isSettled() {
    return true;
  }
}
