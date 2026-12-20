package micropolisj.presentation.client.particle;

import java.util.OptionalLong;

/**
 * Something that makes particles: it moves them on when time passes and shows the living ones to a
 * sink. A front end draws any number of sources one after the other, see {@link ParticleMix}.
 */
public interface ParticleSource {

  /** Moves and ages the particles by that many milliseconds and spawns new ones. */
  void advance(int millis);

  /** Gives every living particle to the sink. */
  void forEach(ParticleSink sink);

  /**
   * Whether nothing lives and nothing can be made, so that no frame is needed until something
   * changes. A source that cannot tell is never settled.
   */
  default boolean isSettled() {
    return false;
  }

  /**
   * While the source is settled: after how many milliseconds it needs a frame again without any
   * change of the map, so that the front end waits that long without frames and then calls {@link
   * #advance} with the time that passed. Empty if it waits for nothing but a change.
   */
  default OptionalLong nextChangeInMillis() {
    return OptionalLong.empty();
  }
}
