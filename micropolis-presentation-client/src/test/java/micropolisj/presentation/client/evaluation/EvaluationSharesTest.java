package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.evaluation.CityProblem;
import org.junit.jupiter.api.Test;

/** The shares of the votes as numbers, for the bars that show them. */
class EvaluationSharesTest {
  private final FakeEvaluation evaluation = new FakeEvaluation();
  private final EvaluationModel model = new EvaluationModel(evaluation, () -> 0);

  @Test
  void givesTheShareOfYesVotes() {
    evaluation.setCityYes(45);

    assertThat(model.getYesShare()).isEqualTo(45);
  }

  @Test
  void givesTheShareOfVotesOfAProblem() {
    evaluation.rank(CityProblem.CRIME, 30);

    assertThat(model.getProblems().get(0).votes()).isEqualTo(30);
  }

  @Test
  void knowsNoOpinionWhileNobodyVoted() {
    assertThat(model.hasOpinion()).isFalse();
  }

  @Test
  void knowsTheOpinionOnceSomebodyVoted() {
    evaluation.setCityNo(10);

    assertThat(model.hasOpinion()).isTrue();
  }
}
