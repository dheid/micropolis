package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.evaluation.CityEval;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/** The evaluation of a grown town stays within its ranges. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CityEvaluationRangeTest {

  /** Grown once for all tests, because growing it takes seconds and the tests only read it. */
  private final CityEval eval = evaluationOfAGrownTown();

  private static CityEval evaluationOfAGrownTown() {
    City city = TownFixture.town(4);
    TownFixture.tick(city, 60_000);
    CityEval eval = city.getEvaluation();
    eval.cityEvaluation();
    return eval;
  }

  @Test
  void scoreIsBetweenZeroAndOneThousand() {
    assertThat(eval.getCityScore()).isBetween(0, 1000);
  }

  @Test
  void cityClassIsAKnownOne() {
    assertThat(eval.getCityClass()).isBetween(0, 5);
  }

  @Test
  void votesAddUpToAtMostOneHundred() {
    assertThat(eval.getCityYes() + eval.getCityNo()).isBetween(0, 100);
  }

  @Test
  void problemsAreRanked() {
    assertThat(eval.getProblemOrder()).isNotNull();
  }

  @Test
  void populationIsNeverNegative() {
    assertThat(eval.getCityPop()).isGreaterThanOrEqualTo(0);
  }
}
