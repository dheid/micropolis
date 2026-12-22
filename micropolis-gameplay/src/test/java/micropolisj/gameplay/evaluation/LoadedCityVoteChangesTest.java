package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** The changes of the votes of a city that replaces another one. */
class LoadedCityVoteChangesTest {

  @Test
  void theCityBeforeIsNoEarlierEvaluation() {
    City city = TownFixture.town(7);
    TownFixture.tick(city, 700);
    CityEval evaluation = city.getEvaluation();
    evaluation.cityEvaluation();

    evaluation.forgetProgress();
    evaluation.cityEvaluation();

    assertThat(evaluation.getProblemVoteChanges()).isEmpty();
  }
}
