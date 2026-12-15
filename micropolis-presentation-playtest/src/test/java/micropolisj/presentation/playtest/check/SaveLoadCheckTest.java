package micropolisj.presentation.playtest.check;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.playtest.BrokenCities;
import org.junit.jupiter.api.Test;

class SaveLoadCheckTest {

  private final City city = BrokenCities.empty();

  @Test
  void findsNothingInACityThatLoadsAsSaved() {
    MicropolisTool.POWERPLANT.beginStroke(city.getToolTarget(), 10, 10).apply();
    city.getEvaluation().setCityScore(500);
    city.getSimulation().step().animate();

    assertThat(SaveLoadCheck.inspect(InspectedCities.from(city))).isEmpty();
  }

  @Test
  void findsACityThatLoadsDifferently() {
    // no city file stores debts, so loading clears them
    city.getBudget().setTotalFunds(-1);

    assertThat(SaveLoadCheck.inspect(InspectedCities.from(city)))
        .extracting(Observation::kind)
        .containsExactly("UNEQUAL");
  }
}
