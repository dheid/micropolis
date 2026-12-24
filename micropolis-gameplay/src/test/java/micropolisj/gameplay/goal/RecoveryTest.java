package micropolisj.gameplay.goal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** The goal that needs the past: the population is back at its peak after a slump. */
class RecoveryTest {

  private static GoalProgress recovery(int... populations) {
    return IntStream.of(populations)
        .mapToObj(CityYears::people)
        .reduce(GoalProgress.begin(CityGoal.RECOVERY), GoalProgress::after, (first, last) -> last);
  }

  @Test
  void aCityThatRegainsItsPeakAfterASlumpRecovers() {
    assertThat(recovery(10_000, 7_500, 10_000).reached()).isTrue();
  }

  @Test
  void aSmallDipIsNoSlump() {
    assertThat(recovery(10_000, 8_500, 10_000).reached()).isFalse();
  }

  @Test
  void aSlumpBeginsAtAFallOfAFifth() {
    assertThat(IntStream.of(8_000, 8_001).mapToObj(low -> recovery(10_000, low).fallen()))
        .containsExactly(true, false);
  }

  @Test
  void aCityThatOnlyGrowsHasNothingToRecoverFrom() {
    assertThat(recovery(5_000, 10_000, 20_000))
        .returns(false, GoalProgress::reached)
        .returns(20_000, GoalProgress::peakPopulation);
  }

  @Test
  void thePeakStaysWhileTheCityHasNotRecovered() {
    assertThat(recovery(10_000, 7_500, 9_999))
        .isEqualTo(
            new GoalProgress(
                CityGoal.RECOVERY, 0, /* reached= */ false, 10_000, /* fallen= */ true));
  }

  @Test
  void aVillageHasNoPeakYet() {
    assertThat(recovery(1_999, 0, 1_999)).isEqualTo(GoalProgress.begin(CityGoal.RECOVERY));
  }
}
