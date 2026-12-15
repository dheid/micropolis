package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.evaluation.CityProblem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** What the evaluation shows: percentages, problems and statistics as formatted texts. */
class EvaluationModelTest {

  private final FakeEvaluation evaluation = new FakeEvaluation();
  private final EvaluationModel model = new EvaluationModel(evaluation, () -> 0);

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void showsTheShareOfYesVotesAsPercent() {
    evaluation.setCityYes(45);

    assertThat(model.getYesText()).isEqualTo("45%");
  }

  @Test
  void showsTheShareOfNoVotesAsPercent() {
    evaluation.setCityNo(55);

    assertThat(model.getNoText()).isEqualTo("55%");
  }

  @Test
  void listsOnlyProblemsWithVotes() {
    evaluation.rank(CityProblem.CRIME, 30);
    evaluation.rank(CityProblem.POLLUTION, 0);

    assertThat(model.getProblems()).hasSize(1);
  }

  @Test
  void namesAProblemAndItsShareOfVotes() {
    evaluation.rank(CityProblem.CRIME, 30);

    assertThat(model.getProblems().get(0).votesText()).isEqualTo("30%");
  }

  @Test
  void followsTheLatestEvaluation() {
    model.getYesText();
    evaluation.setCityYes(70);

    assertThat(model.getYesText()).isEqualTo("70%");
  }
}
