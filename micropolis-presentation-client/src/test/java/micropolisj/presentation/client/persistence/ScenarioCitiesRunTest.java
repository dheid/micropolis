package micropolisj.presentation.client.persistence;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import micropolisj.gameplay.City;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.Scenario;
import org.junit.jupiter.api.Test;

/** The run that a started scenario plays. */
class ScenarioCitiesRunTest {
  private static final long FIRST_NUMBER = 41;
  private static final int FRAMES_PER_YEAR = 48 * 16 * 2;

  /** Starts a scenario in a city whose own chance is unknown, as in the game. */
  private static City start() {
    List<City> played = new ArrayList<>();
    new ScenarioCities(
            () -> new City(new Random()),
            new RunningPause(),
            () -> completedStage(true),
            (city, scenario) -> played.add(city),
            () -> completedStage(Optional.of(Scenario.BOSTON)),
            new AtomicLong(FIRST_NUMBER)::getAndIncrement)
        .load();
    return played.getFirst();
  }

  private static City afterAYear(City city) {
    for (int frame = 0; frame < FRAMES_PER_YEAR; frame++) {
      city.getSimulation().step().animate();
    }
    return city;
  }

  @Test
  void aStartedScenarioRunsFromItsWeek() {
    City city = start();

    assertThat(city.getRun().getState())
        .contains(
            new RunState(
                FIRST_NUMBER + 1,
                RunStart.SCENARIO,
                FIRST_NUMBER,
                city.getSimulation().time().getCityTime(),
                city.getSettings().getOptions().gameLevel(),
                city.getSettings().getOptions().mode(),
                city.getSettings().getOptions().rules(),
                List.of()));
  }

  @Test
  void theSameNumbersGiveTheSameScenarioAfterAYear() {
    assertThat(afterAYear(start()).getStorage().toBytes())
        .isEqualTo(afterAYear(start()).getStorage().toBytes());
  }
}
