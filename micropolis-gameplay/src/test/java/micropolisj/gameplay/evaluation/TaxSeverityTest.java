package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TaxSeverityTest {
  private static final Set<CityRule> RULE_ON = EnumSet.of(CityRule.FAIR_TAXES_ACCEPTED);
  private static final Set<CityRule> RULE_OFF = EnumSet.noneOf(CityRule.class);

  private static ProblemSurvey survey(Set<CityRule> rules, int gameLevel, int tax) {
    CityBudget budget = new CityBudget();
    budget.setCityTax(tax);
    CityReadings city =
        new CityReadings(
            new Census(),
            new FlatAverages(),
            new Demand(),
            budget,
            () -> 0,
            () -> gameLevel,
            rules::contains);
    ProblemSurvey survey = new ProblemSurvey();
    survey.conduct(city, new Random(1));
    return survey;
  }

  private static int taxSeverity(Set<CityRule> rules, int gameLevel, int tax) {
    return survey(rules, gameLevel, tax).severities().getOrDefault(CityProblem.TAXES, -1);
  }

  @ParameterizedTest
  @CsvSource({
    "0, 0, 0",
    "0, 5, 0",
    "0, 7, 0",
    "0, 8, 10",
    "0, 9, 40",
    "0, 10, 100",
    "0, 11, 110",
    "0, 20, 200",
    "1, 6, 0",
    "1, 7, 10",
    "2, 5, 0",
    "2, 7, 40",
  })
  void complainsOnlyAsFarAsTheRateSlowsTheGrowth(int gameLevel, int tax, int severity) {
    assertThat(taxSeverity(RULE_ON, gameLevel, tax)).isEqualTo(severity);
  }

  @ParameterizedTest
  @CsvSource({"0", "1", "2"})
  void complainsAboutEveryRateWithoutTheRule(int gameLevel) {
    assertThat(taxSeverity(RULE_OFF, gameLevel, 7)).isEqualTo(70);
  }

  @Test
  void aNeutralRateIsNoNamedProblem() {
    Set<CityRule> rules = EnumSet.of(CityRule.FAIR_TAXES_ACCEPTED, CityRule.EXACT_SURVEYS);

    assertThat(survey(rules, 0, 7).getProblemOrder()).doesNotContain(CityProblem.TAXES);
  }
}
