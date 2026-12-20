package micropolisj.presentation.client.particle;

import static com.google.common.base.Preconditions.checkArgument;

/**
 * How the particles of one kind appear and move. Positions and velocities are parts of the view: x
 * and y run from 0 to 1, and a velocity of 0.5 crosses half the view in a second.
 *
 * @param spawnPerSecond new particles in a second
 * @param velocityX velocity to the right
 * @param velocityY velocity downwards
 * @param jitter largest random change of each velocity component of a new particle
 * @param lifetimeMillis time after which a particle is gone
 * @param argb color of the dot
 * @param size edge of the dot in tile pixels
 */
public record ParticleRule(
    int spawnPerSecond,
    float velocityX,
    float velocityY,
    float jitter,
    int lifetimeMillis,
    int argb,
    float size) {

  public ParticleRule {
    checkArgument(spawnPerSecond >= 0, "Spawn rate %s", spawnPerSecond);
    checkArgument(lifetimeMillis > 0, "Lifetime %s", lifetimeMillis);
    checkArgument(size > 0, "Size %s", size);
  }
}
