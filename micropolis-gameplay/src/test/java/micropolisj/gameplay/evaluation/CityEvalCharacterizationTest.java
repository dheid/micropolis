package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** Pins the yearly judgement of towns with different taxes over a long time. */
class CityEvalCharacterizationTest {
  private static final int[] TAX_RATES = {0, 7, 20};

  /** Every problem that these towns ever have has shown up by then. */
  private static final int ROUNDS = 30;

  private static final int TICKS_PER_ROUND = 700;

  @Test
  void judgesTownsUnchanged() {
    StringBuilder judgements = new StringBuilder();
    for (int tax : TAX_RATES) {
      City city = TownFixture.town(7);
      city.getBudget().setCityTax(tax);
      for (int round = 0; round < ROUNDS; round++) {
        TownFixture.tick(city, TICKS_PER_ROUND);
        describe(city, judgements);
      }
    }

    assertThat(judgements.toString().hashCode()).isEqualTo(2_004_224_704);
  }

  private static void describe(City city, StringBuilder out) {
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
