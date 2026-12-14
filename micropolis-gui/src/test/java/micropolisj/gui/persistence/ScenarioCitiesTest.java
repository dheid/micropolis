package micropolisj.gui.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import micropolisj.engine.Micropolis;
import micropolisj.engine.scenario.Scenario;
import org.junit.jupiter.api.Test;

class ScenarioCitiesTest {

  private Optional<Scenario> picked = Optional.empty();
  private final List<Scenario> played = new ArrayList<>();
  private final List<String> paused = new ArrayList<>();
  private boolean mayDiscard = true;

  private ScenarioCities scenarios() {
    return new ScenarioCities(
        () -> new Micropolis(new Random(1)),
        action -> {
          paused.add("paused");
          action.run();
        },
        () -> mayDiscard,
        (city, scenario) -> played.add(scenario),
        () -> picked);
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
    List<Micropolis> cities = new ArrayList<>();
    new ScenarioCities(
            () -> new Micropolis(new Random(1)),
            Runnable::run,
            () -> true,
            (city, scenario) -> cities.add(city),
            () -> picked)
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

    assertThat(paused).containsExactly("paused");
  }

  @Test
  void playsNothingWhenThePlayerLeavesTheList() {
    picked = Optional.empty();

    assertThat(scenarios().open(() -> picked)).isFalse();
  }

  @Test
  void keepsTheCityWhenItsChangesMayNotBeDiscarded() {
    picked = Optional.of(Scenario.DETROIT);
    mayDiscard = false;

    scenarios().load();

    assertThat(played).isEmpty();
  }
}
