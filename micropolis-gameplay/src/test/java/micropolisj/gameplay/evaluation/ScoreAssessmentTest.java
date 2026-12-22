package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.EnumSet;
import java.util.Set;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

class ScoreAssessmentTest {
  private static double score(int deltaCityPop, Set<CityRule> rules) {
    CityReadings city =
        new CityReadings(
            new Census(),
            new FlatAverages(),
            new Demand(),
            new CityBudget(),
            () -> 0,
            () -> 0,
            rules::contains);
    return ScoreAssessment.assess(city, new ProblemSurvey(), 500, deltaCityPop).score();
  }

  @Test
  void countsALossByTheRulesOfTheCity() {
    Set<CityRule> rules = EnumSet.of(CityRule.LOSSES_COUNT_BY_SHARE);

    int tax = new CityBudget().getCityTax();

    assertThat(score(-500, rules)).isCloseTo((score(0, rules) + tax) * 0.5 - tax, within(1e-9));
  }
}
