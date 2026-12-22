package micropolisj.gameplay.building;

import java.util.Random;
import java.util.random.RandomGenerator;

/**
 * Seeded dice that let no residential zone of a few houses send a trip, so that whatever the trip
 * statistics and the traffic show comes from elsewhere.
 */
final class NoTripDice implements RandomGenerator {

  private static final int RESIDENTIAL_TRIP_ODDS = 36;

  private final Random random = new Random(1);

  @Override
  public int nextInt(int bound) {
    return bound == RESIDENTIAL_TRIP_ODDS ? bound - 1 : random.nextInt(bound);
  }

  @Override
  public long nextLong() {
    return random.nextLong();
  }
}
