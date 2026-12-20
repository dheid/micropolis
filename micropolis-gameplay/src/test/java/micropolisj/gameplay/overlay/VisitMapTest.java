package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class VisitMapTest {

  private final VisitMap visits = new VisitMap(16, 16);

  private void arrivals(int count, int x, int y) {
    IntStream.range(0, count).forEach(i -> visits.addVisit(x, y));
  }

  @Test
  void countsEveryVisit() {
    arrivals(3, 0, 0);

    assertThat(visits.valueAt(1, 1)).isEqualTo(48);
  }

  @Test
  void halvesOnDecay() {
    arrivals(3, 0, 0);

    visits.decay();

    assertThat(visits.valueAt(0, 0)).isEqualTo(24);
  }

  @Test
  void neverExceedsTheMaximum() {
    arrivals(20, 0, 0);

    assertThat(visits.valueAt(0, 0)).isEqualTo(255);
  }

  @Test
  void findsTheMostVisitedRoadAroundAZone() {
    arrivals(1, 4, 6);
    arrivals(2, 10, 8);

    assertThat(visits.highestAround(8, 8)).isEqualTo(32);
  }

  @Test
  void looksOnlyWithinTheMapAroundAZoneAtTheBorder() {
    arrivals(1, 2, 0);

    assertThat(visits.highestAround(1, 1)).isEqualTo(16);
  }
}
