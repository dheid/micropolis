package micropolisj.presentation.client.particle;

/**
 * Something that makes particles: it moves them on when time passes and shows the living ones to a
 * sink. A front end draws any number of sources one after the other, see {@link ParticleMix}.
 */
public interface ParticleSource {

  /** Moves and ages the particles by that many milliseconds and spawns new ones. */
  void advance(int millis);

  /** Gives every living particle to the sink. */
  void forEach(ParticleSink sink);
}
