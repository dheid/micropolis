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

class PollutionSeverityTest {
  private static int pollutionSeverity(Set<CityRule> rules) {
    CityReadings city =
        new CityReadings(
            new Census(),
            new FlatAverages(/* pollutionAverage= */ 40, /* homePollutionAverage= */ 7),
            new Demand(),
            new CityBudget(),
            () -> 0,
            () -> 0,
            rules::contains);
    ProblemSurvey survey = new ProblemSurvey();
    survey.conduct(city, new Random(1));
    return survey.severities().getOrDefault(CityProblem.POLLUTION, -1);
  }

  @Test
  void followsTheAirAtTheHomes() {
    assertThat(pollutionSeverity(EnumSet.of(CityRule.POLLUTION_AT_HOMES))).isEqualTo(7);
  }

  @Test
  void followsTheAverageOfTheMapWithoutTheRule() {
    assertThat(pollutionSeverity(EnumSet.noneOf(CityRule.class))).isEqualTo(40);
  }
}
