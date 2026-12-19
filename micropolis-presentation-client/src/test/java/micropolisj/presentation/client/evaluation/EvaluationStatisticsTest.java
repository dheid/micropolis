package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.text.GameFormats;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The statistics the evaluation shows, as formatted texts. */
class EvaluationStatisticsTest {

  private final FakeEvaluation evaluation = new FakeEvaluation();
  private final EvaluationModel model = new EvaluationModel(evaluation, () -> 1);

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void showsThePopulationWithGroupingSeparators() {
    evaluation.setCityPop(1_234_567);

    assertThat(model.getPopulationText()).isEqualTo("1,234,567");
  }

  @Test
  void showsTheMigrationPerYear() {
    evaluation.setDeltaCityPop(-12);

    assertThat(model.getMigrationText()).isEqualTo(GameFormats.perYear(-12));
  }

  @Test
  void showsTheAssessedValueAsFunds() {
    evaluation.setCityAssValue(5000);

    assertThat(model.getAssessedValueText()).isEqualTo(GameFormats.funds(5000));
  }

  @Test
  void showsTheScoreAndItsChange() {
    evaluation.setCityScore(600);
    evaluation.setDeltaCityScore(-20);

    assertThat(model.getScoreText() + " " + model.getScoreChangeText()).isEqualTo("600 -20");
  }

  @Test
  void marksARiseOfTheScoreWithAPlusSign() {
    evaluation.setDeltaCityScore(12);

    assertThat(model.getScoreChangeText()).isEqualTo("+12");
  }

  @Test
  void namesTheCityClassAndTheGameLevel() {
    evaluation.setCityClass(1);

    assertThat(model.getCityClassText() + "/" + model.getGameLevelText()).isEqualTo("Town/Medium");
  }
}
