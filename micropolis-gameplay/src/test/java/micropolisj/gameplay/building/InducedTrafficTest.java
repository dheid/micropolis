package micropolisj.gameplay.building;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

/**
 * A parallel road beside a jammed one eases it for a while, and it fills up again, but no more
 * people come than without the road: not the induced demand of real cities (docs/LEARNINGS.md).
 */
class InducedTrafficTest {

  /** One seed scatters too much to show what the road does. */
  private static final int SEEDS = 6;

  private static final int REFILL_PERCENT = 80;

  private static final InducedTrafficTally WITHOUT_ROAD = tally(false);
  private static final InducedTrafficTally WITH_ROAD = tally(true);

  private static InducedTrafficTally tally(boolean withParallelRoad) {
    return LongStream.rangeClosed(1, SEEDS)
        .mapToObj(seed -> InducedTrafficTown.measure(seed, withParallelRoad))
        .reduce(new InducedTrafficTally(0, 0, 0), InducedTrafficTally::plus);
  }

  @Test
  void theNewRoadEasesTheOldOneInTheFirstYear() {
    assertThat(WITH_ROAD.firstYearTraffic()).isLessThan(WITHOUT_ROAD.firstYearTraffic());
  }

  @Test
  void theOldRoadFillsUpAgainWithinFiveYears() {
    assertThat(WITH_ROAD.fifthYearTraffic() * 100)
        .isGreaterThanOrEqualTo(WITHOUT_ROAD.fifthYearTraffic() * REFILL_PERCENT);
  }

  @Test
  void theNewRoadBringsNoMorePeople() {
    assertThat(WITH_ROAD.population()).isLessThanOrEqualTo(WITHOUT_ROAD.population());
  }
}
