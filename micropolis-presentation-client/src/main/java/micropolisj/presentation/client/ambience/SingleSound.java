package micropolisj.presentation.client.ambience;

import java.time.Duration;

/**
 * A short sound that is heard now and then.
 *
 * @param name the name of its files in the folder of the ambience
 * @param gap how long it is not heard again on average, close up
 * @param reach from how far away it is heard
 */
record SingleSound(String name, Duration gap, Reach reach) {
  /** A sound of a single place. */
  static SingleSound closeUp(String name, int gapSeconds) {
    return new SingleSound(name, Duration.ofSeconds(gapSeconds), Reach.CLOSE_UP);
  }

  /** A sound that carries over a whole district. */
  static SingleSound carrying(String name, int gapSeconds) {
    return new SingleSound(name, Duration.ofSeconds(gapSeconds), Reach.DISTRICT);
  }
}
