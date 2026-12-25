package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.City;
import micropolisj.gameplay.build.BuildInfo;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.replay.RunFoundings;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.RunFacts;
import org.junit.jupiter.api.Test;

/** The facts read from a simulated city with two earthquakes and a debt. */
class RunFactsCityTest {

  private static final int DEBT = 5_000;

  private final City city = new City(new Random(1));

  RunFactsCityTest() {
    RunFoundings.begin(city, RunStart.NEW_MAP, 1, 2);
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.MUNICIPAL_LOAN, /* on= */ true);
    city.getBudget().getLoan().borrow(DEBT);
    city.getDisasters().earthquake();
    simulateUntil(60);
    city.getDisasters().earthquake();
    simulateUntil(100);
  }

  private void simulateUntil(int week) {
    while (city.getSimulation().time().getCityTime() < week) {
      city.getSimulation().step().animate();
    }
  }

  private RunState run() {
    return city.getRun().getState().orElseThrow();
  }

  private RunFacts facts(RunState state) {
    return WatchedRun.ofParts(
            city.getCityEvents(),
            city.getRun(),
            city.getEvaluation(),
            city.getSimulation().time(),
            () -> "Springfield",
            city.getHistory().getChronicle(),
            city.getBudget(),
            city.getSettings())
        .facts()
        .apply(state);
  }

  @Test
  void tellsWhatTheCityIsLike() {
    CityEval evaluation = city.getEvaluation();

    assertThat(facts(run()))
        .isEqualTo(
            new RunFacts(
                evaluation.getCityPop(),
                evaluation.getCityScore(),
                evaluation.getCityYes(),
                city.getBudget().getTotalFunds(),
                DEBT,
                city.getBudget().getCityTax(),
                2,
                !city.getSettings().getOptions().noDisasters(),
                evaluation.getProblemOrder().length == 0
                    ? null
                    : evaluation.getProblemOrder()[0].name(),
                run().aids(),
                BuildInfo.current().version()));
  }

  @Test
  void countsNoDisasterFromBeforeTheRun() {
    RunState state = run();
    RunState later =
        new RunState(
            state.id(),
            state.start(),
            state.seed(),
            30,
            state.level(),
            state.mode(),
            Set.of(),
            state.years());

    assertThat(facts(later).disasters()).isEqualTo(1);
  }
}
