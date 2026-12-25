package micropolisj.presentation.client.persistence;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.scenario.Scenario;
import org.junit.jupiter.api.Test;

class ScenarioCitiesTest {

  private Optional<Scenario> picked = Optional.empty();
  private final List<Scenario> played = new ArrayList<>();
  private final RunningPause pause = new RunningPause();
  private boolean mayDiscard = true;

  private ScenarioCities scenarios() {
    return new ScenarioCities(
        () -> new City(new Random(1)),
        pause,
        () -> completedStage(mayDiscard),
        (city, scenario) -> played.add(scenario),
        () -> completedStage(picked),
        () -> 1L);
  }

  @Test
  void playsTheScenarioThePlayerPicked() {
    picked = Optional.of(Scenario.BOSTON);

    scenarios().load();

    assertThat(played).containsExactly(Scenario.BOSTON);
  }

  @Test
  void startsTheScenarioInACityOfItsOwn() {
    picked = Optional.of(Scenario.BERN);
    List<City> cities = new ArrayList<>();
    new ScenarioCities(
            () -> new City(new Random(1)),
            pause,
            () -> completedStage(true),
            (city, scenario) -> cities.add(city),
            () -> completedStage(picked),
            () -> 1L)
        .load();

    assertThat(cities)
        .singleElement()
        .satisfies(city ->
            assertThat(city.getEvaluation().getScenario().getScenario()).contains(Scenario.BERN));
  }

  @Test
  void pausesTheGameWhileThePlayerPicks() {
    picked = Optional.of(Scenario.TOKYO);

    scenarios().load();

    assertThat(pause.getEvents()).containsExactly(RunningPause.PAUSED, RunningPause.RESUMED);
  }

  @Test
  void playsNothingWhenThePlayerLeavesTheList() {
    picked = Optional.empty();

    assertThat(scenarios().open(() -> completedStage(picked))).isCompletedWithValue(false);
  }

  @Test
  void keepsTheCityWhenItsChangesMayNotBeDiscarded() {
    picked = Optional.of(Scenario.DETROIT);
    mayDiscard = false;

    scenarios().load();

    assertThat(played).isEmpty();
  }
}
