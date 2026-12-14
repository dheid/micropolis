package micropolisj.engine.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import org.junit.jupiter.api.Test;

/** Pins the yearly judgement of towns with different taxes over a long time. */
class CityEvalCharacterizationTest {
  private static final int[] TAX_RATES = {0, 7, 20};
  private static final int ROUNDS = 60;
  private static final int TICKS_PER_ROUND = 700;

  @Test
  void judgesTownsUnchanged() {
    StringBuilder judgements = new StringBuilder();
    for (int tax : TAX_RATES) {
      Micropolis city = TestTown.town(7);
      city.getBudget().setCityTax(tax);
      for (int round = 0; round < ROUNDS; round++) {
        TestTown.tick(city, TICKS_PER_ROUND);
        describe(city, judgements);
      }
    }

    assertThat(judgements.toString().hashCode()).isEqualTo(1_317_695_124);
  }

  private static void describe(Micropolis city, StringBuilder out) {
    CityEval eval = city.getEvaluation();
    eval.cityEvaluation();
    out.append(eval.getCityScore())
        .append(' ')
        .append(eval.getDeltaCityScore())
        .append(' ')
        .append(eval.getCityYes())
        .append(' ')
        .append(eval.getCityNo())
        .append(' ')
        .append(eval.getCityClass())
        .append(' ')
        .append(eval.getCityAssValue())
        .append(' ')
        .append(eval.getCityPop())
        .append(' ')
        .append(eval.getDeltaCityPop())
        .append(Arrays.toString(eval.getProblemOrder()));
    for (CityProblem problem : eval.getProblemOrder()) {
      out.append(eval.getProblemVotes().get(problem));
    }
    out.append('\n');
  }
}
