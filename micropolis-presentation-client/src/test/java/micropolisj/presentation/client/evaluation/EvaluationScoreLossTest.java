package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.evaluation.ScoreLoss;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The line of the modern mode with what else costs the city the most points (#1382). */
class EvaluationScoreLossTest {

  private final City city = new City(new Random(1));
  private final FakeEvaluation evaluation = new FakeEvaluation();
  private final EvaluationModel model =
      EvaluationModel.create(evaluation, city.getSettings(), city.getCensus());

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void namesTheGreatestLossInTheModernMode() {
    city.getSettings().setMode(GameMode.MODERN);
    evaluation.setGreatestLoss(ScoreLoss.UNPOWERED_ZONES);

    assertThat(model.getScoreLossText()).contains("Also costs points: zones without power");
  }

  @Test
  void showsNothingWithoutALossWorthTelling() {
    city.getSettings().setMode(GameMode.MODERN);
    evaluation.setGreatestLoss(ScoreLoss.NONE);

    assertThat(model.getScoreLossText()).isEmpty();
  }

  @Test
  void showsNothingInTheClassicMode() {
    city.getSettings().setMode(GameMode.CLASSIC);
    evaluation.setGreatestLoss(ScoreLoss.UNPOWERED_ZONES);

    assertThat(model.getScoreLossText()).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = "NONE")
  void hasWordsForEveryLoss(ScoreLoss loss) {
    city.getSettings().setMode(GameMode.MODERN);
    evaluation.setGreatestLoss(loss);

    assertThat(model.getScoreLossText()).isPresent();
  }
}
