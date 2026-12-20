package micropolisj.presentation.client.maplook.motion;

import java.util.random.RandomGenerator;

/**
 * A generator whose every long is the same: 0 makes every float 0, and -1 makes it the largest one
 * below 1, so a test can pick the earliest or the latest of a random choice.
 */
record FixedRandom(long value) implements RandomGenerator {
  static final FixedRandom LOWEST = new FixedRandom(0);
  static final FixedRandom HIGHEST = new FixedRandom(-1);

  @Override
  public long nextLong() {
    return value;
  }
}
