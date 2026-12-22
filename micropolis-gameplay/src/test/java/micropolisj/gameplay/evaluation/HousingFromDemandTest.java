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

class HousingFromDemandTest {
  private static final Set<CityRule> RULE_ON = EnumSet.of(CityRule.HOUSING_FROM_DEMAND);
  private static final Set<CityRule> RULE_OFF = EnumSet.noneOf(CityRule.class);

  private static int housingSeverity(Set<CityRule> rules, int residentialValve) {
    Demand demand = new Demand();
    demand.restore(residentialValve, 0, 0);
    CityReadings city =
        new CityReadings(
            new Census(),
            new FlatAverages(),
            demand,
            new CityBudget(),
            () -> 0,
            () -> 0,
            rules::contains);
    ProblemSurvey survey = new ProblemSurvey();
    survey.conduct(city, new Random(1));
    return survey.severities().getOrDefault(CityProblem.HOUSING, -1);
  }

  @Test
  void fullDemandIsTheWorstHousingProblem() {
    assertThat(housingSeverity(RULE_ON, 2000)).isEqualTo(255);
  }

  @Test
  void halfDemandIsHalfTheProblem() {
    assertThat(housingSeverity(RULE_ON, 1000)).isEqualTo(127);
  }

  @Test
  void noDemandIsNoProblem() {
    assertThat(housingSeverity(RULE_ON, -500)).isZero();
  }

  @Test
  void followsTheLandValueWithoutTheRule() {
    assertThat(housingSeverity(RULE_OFF, 2000)).isEqualTo(70);
  }
}
