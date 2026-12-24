package micropolisj.gameplay.run;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RunPointsTest {

  @Test
  void aCityNobodyLikesHasNoPoints() {
    assertThat(RunPoints.ofYear(50_000, 0)).isZero();
  }

  @Test
  void anEmptyCityHasNoPoints() {
    assertThat(RunPoints.ofYear(0, 1000)).isZero();
  }

  @Test
  void theRatingIsTheShareOfThePopulationThatCounts() {
    assertThat(RunPoints.ofYear(50_000, 700)).isEqualTo(35_000);
  }

  @Test
  void theBestRatingCountsEveryInhabitant() {
    assertThat(RunPoints.ofYear(50_000, 1000)).isEqualTo(50_000);
  }

  @Test
  void aFractionIsRoundedDown() {
    assertThat(RunPoints.ofYear(3, 999)).isEqualTo(2);
  }

  @Test
  void theLargestPopulationDoesNotOverflow() {
    assertThat(RunPoints.ofYear(Integer.MAX_VALUE, 1000)).isEqualTo(Integer.MAX_VALUE);
  }
}
