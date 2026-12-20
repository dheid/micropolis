package micropolisj.presentation.client.particle;

/** Receives the living particles of a {@link ParticleField}, so that a front end can draw them. */
@FunctionalInterface
public interface ParticleSink {

  /** One particle at x and y in parts of the view, with its edge in tile pixels and its color. */
  void dot(float x, float y, float size, int argb);
}
