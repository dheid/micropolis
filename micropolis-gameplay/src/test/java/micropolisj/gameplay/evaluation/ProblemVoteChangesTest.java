package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.Set;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

/** How the votes on the problems changed since the evaluation before. */
class ProblemVoteChangesTest {
  private static final Set<CityRule> RULES = EnumSet.of(CityRule.EXACT_SURVEYS);

  /** Lets the citizens vote: with exact surveys the shares are those of the two severities. */
  private static void vote(ProblemSurvey survey, int crime, int pollution) {
    CityBudget budget = new CityBudget();
    budget.setCityTax(0);
    survey.conduct(
        new CityReadings(
            new Census(),
            new CrimeAndPollution(crime, pollution),
            new Demand(),
            budget,
            () -> 0,
            () -> 0,
            RULES::contains),
        new ForbiddenRandom());
  }

  private static ProblemSurvey twoSurveys() {
    ProblemSurvey survey = new ProblemSurvey();
    vote(survey, 21, 79);
    vote(survey, 12, 88);
    return survey;
  }

  private static ProblemSurvey restored(StateLayout layout) {
    StateCursor writing = StateCursor.writing();
    twoSurveys().sync(writing);
    ProblemSurvey survey = twoSurveys();
    survey.sync(StateCursor.reading(writing.written(), layout));
    return survey;
  }

  @Test
  void aProblemNamedLessOftenHasANegativeChange() {
    assertThat(twoSurveys().getProblemVoteChanges()).containsEntry(CityProblem.CRIME, -9);
  }

  @Test
  void aProblemWithoutVotesBeforeGainsAllItHasNow() {
    ProblemSurvey survey = new ProblemSurvey();
    vote(survey, 0, 100);
    vote(survey, 5, 95);

    assertThat(survey.getProblemVoteChanges()).containsEntry(CityProblem.CRIME, 5);
  }

  @Test
  void theFirstSurveyHasNoChanges() {
    ProblemSurvey survey = new ProblemSurvey();
    vote(survey, 21, 79);

    assertThat(survey.getProblemVoteChanges()).isEmpty();
  }

  @Test
  void aSurveyWithoutAnyVoteIsAnEarlierOne() {
    ProblemSurvey survey = new ProblemSurvey();
    vote(survey, 0, 0);
    vote(survey, 5, 95);

    assertThat(survey.getProblemVoteChanges()).containsEntry(CityProblem.CRIME, 5);
  }

  @Test
  void aForgottenSurveyIsNoEarlierOne() {
    ProblemSurvey survey = twoSurveys();
    survey.clear();
    vote(survey, 21, 79);

    assertThat(survey.getProblemVoteChanges()).isEmpty();
  }

  @Test
  void aCheckpointRestoresTheEarlierVotes() {
    assertThat(restored(StateLayout.CURRENT).getProblemVoteChanges())
        .containsEntry(CityProblem.CRIME, -9);
  }

  @Test
  void aCheckpointFromBeforeTheEarlierVotesHasNoChanges() {
    assertThat(restored(StateLayout.POWER_HISTORY).getProblemVoteChanges()).isEmpty();
  }
}
