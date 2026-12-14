package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.evaluation.CityEval;
import org.junit.jupiter.api.Test;

/** The evaluation of a grown town stays within its ranges. */
class CityEvaluationRangeTest {

  private static CityEval evaluationOfAGrownTown() {
    Micropolis city = TestTown.town(4);
    TestTown.tick(city, 60_000);
    CityEval eval = city.getEvaluation();
    eval.cityEvaluation();
    return eval;
  }

  @Test
  void scoreIsBetweenZeroAndOneThousand() {
    assertThat(evaluationOfAGrownTown().getCityScore()).isBetween(0, 1000);
  }

  @Test
  void cityClassIsAKnownOne() {
    assertThat(evaluationOfAGrownTown().getCityClass()).isBetween(0, 5);
  }

  @Test
  void votesAddUpToAtMostOneHundred() {
    CityEval eval = evaluationOfAGrownTown();

    assertThat(eval.getCityYes() + eval.getCityNo()).isBetween(0, 100);
  }

  @Test
  void problemsAreRanked() {
    assertThat(evaluationOfAGrownTown().getProblemOrder()).isNotNull();
  }

  @Test
  void populationIsNeverNegative() {
    assertThat(evaluationOfAGrownTown().getCityPop()).isGreaterThanOrEqualTo(0);
  }
}
