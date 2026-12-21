package micropolisj.presentation.client.particle;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.random.RandomGenerator;
import lombok.Getter;

/**
 * The living particles of one {@link ParticleRule}. The caller says how much time passes, and the
 * same random seed and calls give the same particles. It allocates nothing after its construction,
 * because a front end advances it for every frame.
 */
public final class ParticleField implements ParticleSource {
  private static final int MILLIS_PER_SECOND = 1000;

  private final ParticleRule rule;
  private final RandomGenerator random;
  private final float[] x;
  private final float[] y;
  private final float[] velocityX;
  private final float[] velocityY;
  private final int[] age;

  /** The number of living particles. */
  @Getter private int count;

  /** Spawn time not used yet, in particles times milliseconds, so that no fraction gets lost. */
  private long unspent;

  public ParticleField(ParticleRule rule, RandomGenerator random, int capacity) {
    this.rule = rule;
    this.random = random;
    x = new float[capacity];
    y = new float[capacity];
    velocityX = new float[capacity];
    velocityY = new float[capacity];
    age = new int[capacity];
  }

  /** Moves and ages the particles, drops those that are gone and then spawns new ones. */
  @Override
  public void advance(int millis) {
    checkArgument(millis >= 0, "Time %s", millis);
    move(millis);
    spawn(millis);
  }

  @Override
  public void forEach(ParticleSink sink) {
    for (int i = 0; i < count; i++) {
      sink.dot(x[i], y[i], rule.size(), rule.argb());
    }
  }

  private void move(int millis) {
    float seconds = millis / (float) MILLIS_PER_SECOND;
    int i = 0;
    while (i < count) {
      x[i] += velocityX[i] * seconds;
      y[i] += velocityY[i] * seconds;
      // compared this way round, a long pause cannot overflow the age
      if (millis > rule.lifetimeMillis() - age[i] || isOutside(x[i]) || isOutside(y[i])) {
        remove(i);
      } else {
        age[i] += millis;
        i++;
      }
    }
  }

  private static boolean isOutside(float position) {
    return position < 0 || position > 1;
  }

  private void remove(int index) {
    count--;
    x[index] = x[count];
    y[index] = y[count];
    velocityX[index] = velocityX[count];
    velocityY[index] = velocityY[count];
    age[index] = age[count];
  }

  private void spawn(int millis) {
    unspent += (long) rule.spawnPerSecond() * millis;
    long due = unspent / MILLIS_PER_SECOND;
    unspent %= MILLIS_PER_SECOND;
    for (long i = Math.min(due, x.length - count); i > 0; i--) {
      add();
    }
  }

  private void add() {
    x[count] = random.nextFloat();
    y[count] = rule.velocityY() >= 0 ? 0 : 1;
    velocityX[count] = jittered(rule.velocityX());
    velocityY[count] = jittered(rule.velocityY());
    age[count] = 0;
    count++;
  }

  private float jittered(float velocity) {
    return velocity + (random.nextFloat() * 2 - 1) * rule.jitter();
  }
}
