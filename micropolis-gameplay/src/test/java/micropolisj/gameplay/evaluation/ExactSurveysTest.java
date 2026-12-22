package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.view.CityAverages;
import org.junit.jupiter.api.Test;

class ExactSurveysTest {
  private static final Set<CityRule> RULE_ON = EnumSet.of(CityRule.EXACT_SURVEYS);
  private static final Set<CityRule> RULE_OFF = EnumSet.noneOf(CityRule.class);

  private static ProblemSurvey survey(
      Set<CityRule> rules, int crime, int pollution, Random random) {
    CityAverages averages =
        new CityAverages() {
          @Override
          public int getCrimeAverage() {
            return crime;
          }

          @Override
          public int getPollutionAverage() {
            return pollution;
          }

          @Override
          public int getHomePollutionAverage() {
            return 0;
          }

          @Override
          public int getLandValueAverage() {
            return 0;
          }

          @Override
          public int getTrafficAverage() {
            return 0;
          }
        };
    CityBudget budget = new CityBudget();
    budget.setCityTax(0);
    CityReadings city =
        new CityReadings(
            new Census(), averages, new Demand(), budget, () -> 0, () -> 0, rules::contains);
    ProblemSurvey survey = new ProblemSurvey();
    survey.conduct(city, random);
    return survey;
  }

  @Test
  void votesShareThePercentOfTheSeverities() {
    ProblemSurvey survey = survey(RULE_ON, 100, 50, new ForbiddenRandom());

    assertThat(survey.getProblemVotes())
        .containsEntry(CityProblem.CRIME, 66)
        .containsEntry(CityProblem.POLLUTION, 33);
  }

  @Test
  void theBiggestProblemComesFirst() {
    ProblemSurvey survey = survey(RULE_ON, 100, 50, new ForbiddenRandom());

    assertThat(survey.getProblemOrder()).containsExactly(CityProblem.CRIME, CityProblem.POLLUTION);
  }

  @Test
  void withoutSeveritiesNoProblemIsReported() {
    ProblemSurvey survey = survey(RULE_ON, 0, 0, new ForbiddenRandom());

    assertThat(survey.getProblemOrder()).isEmpty();
  }

  @Test
  void aScoreOf700ApprovesWith69Votes() {
    assertThat(Approval.yesVotes(700, RULE_ON::contains, new ForbiddenRandom())).isEqualTo(69);
  }

  @Test
  void theVotesAreRolledWithoutTheRule() {
    ProblemSurvey survey = survey(RULE_OFF, 100, 50, new Random(5));

    assertThat(survey.getProblemVotes().get(CityProblem.CRIME)).isNotEqualTo(66);
  }

  @Test
  void theApprovalIsRolledWithoutTheRule() {
    assertThat(Approval.yesVotes(700, RULE_OFF::contains, new Random(5))).isNotEqualTo(69);
  }
}
