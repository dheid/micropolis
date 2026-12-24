package micropolisj.gameplay.goal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.Collections;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** How the progress towards a goal of several years goes on from year to year. */
class GoalProgressTest {

  private static final CityYear GOOD = CityYears.budget(5_000, 100);
  private static final CityYear BAD = CityYears.budget(5_000, -100);

  private static GoalProgress budgetAfter(Stream<CityYear> years) {
    return years.reduce(
        GoalProgress.begin(CityGoal.BALANCED_BUDGET), GoalProgress::after, (first, last) -> last);
  }

  private static Stream<CityYear> goodYears(int count) {
    return Collections.nCopies(count, GOOD).stream();
  }

  @Test
  void nineGoodYearsABadOneAndNineGoodOnesBalanceNoBudget() {
    Stream<CityYear> years =
        Stream.of(goodYears(9), Stream.of(BAD), goodYears(9)).flatMap(part -> part);

    assertThat(budgetAfter(years))
        .returns(false, GoalProgress::reached)
        .returns(9, GoalProgress::yearsMet);
  }

  @Test
  void tenGoodYearsInARowBalanceTheBudget() {
    assertThat(budgetAfter(goodYears(10)).reached()).isTrue();
  }

  @Test
  void aBadYearStartsTheCountAgain() {
    assertThat(budgetAfter(Stream.concat(goodYears(3), Stream.of(BAD, GOOD))).yearsMet())
        .isEqualTo(1);
  }

  @Test
  void aReachedGoalStaysReachedAfterABadYear() {
    assertThat(budgetAfter(Stream.concat(goodYears(10), Stream.of(BAD))))
        .returns(true, GoalProgress::reached)
        .returns(10, GoalProgress::yearsMet);
  }

  @Test
  void impossibleNumbersOfAFileAreLimited() {
    assertThat(
            IntStream.of(-3, Integer.MAX_VALUE)
                .mapToObj(number ->
                    new GoalProgress(
                        CityGoal.BALANCED_BUDGET,
                        number,
                        /* reached= */ false,
                        number,
                        /* fallen= */ false)))
        .extracting(GoalProgress::yearsMet, GoalProgress::peakPopulation)
        .containsExactly(tuple(0, 0), tuple(9, GoalProgress.MAX_PEAK));
  }
}
