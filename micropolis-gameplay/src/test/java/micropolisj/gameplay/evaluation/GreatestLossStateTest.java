package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import org.junit.jupiter.api.Test;

/** Which evaluations know a greatest loss. */
class GreatestLossStateTest {

  /** A town whose tax alone costs far more points than a loss needs to be named. */
  private static City evaluatedTown() {
    City city = TownFixture.town(7);
    TownFixture.tick(city, 700);
    city.getBudget().setCityTax(100);
    city.getEvaluation().cityEvaluation();
    return city;
  }

  @Test
  void anEmptyCityHasNone() {
    CityEval evaluation = new City(new Random(1)).getEvaluation();

    evaluation.cityEvaluation();

    assertThat(evaluation.getGreatestLoss()).isEqualTo(ScoreLoss.NONE);
  }

  @Test
  void aLoadedCityHasNoneUntilItsFirstEvaluation() {
    CityEval evaluation = evaluatedTown().getEvaluation();

    evaluation.forgetProgress();
    evaluation.showLoadedCity();

    assertThat(evaluation.getGreatestLoss()).isEqualTo(ScoreLoss.NONE);
  }

  @Test
  void aCheckpointKeepsTheGreatestLoss() {
    City evaluated = evaluatedTown();
    CityCheckpoint checkpoint = evaluated.getStorage().getCheckpoints().capture();
    City restored = new City(new Random(2));

    restored.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(restored.getEvaluation().getGreatestLoss())
        .isNotEqualTo(ScoreLoss.NONE)
        .isEqualTo(evaluated.getEvaluation().getGreatestLoss());
  }
}
