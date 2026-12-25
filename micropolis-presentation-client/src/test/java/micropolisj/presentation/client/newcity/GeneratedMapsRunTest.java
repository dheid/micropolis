package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import micropolisj.gameplay.City;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The run that a city founded on a generated map plays. */
class GeneratedMapsRunTest {
  private static final int HARD_LEVEL = 2;
  private static final long FIRST_NUMBER = 41;
  private static final int FRAMES_PER_YEAR = 48 * 16 * 2;

  /** Founds a city whose own chance is unknown, as in the game. */
  private static City found() {
    List<City> played = new ArrayList<>();
    new GeneratedMaps(
            () -> new City(new Random()),
            () -> GameMode.MODERN,
            (city, name) -> played.add(city),
            new AtomicLong(FIRST_NUMBER)::getAndIncrement)
        .get()
        .play()
        .accept(HARD_LEVEL);
    return played.getFirst();
  }

  private static City afterAYear(City city) {
    for (int frame = 0; frame < FRAMES_PER_YEAR; frame++) {
      city.getSimulation().step().animate();
    }
    return city;
  }

  @Test
  void theSameNumbersGiveTheSameMap() {
    assertThat(found().getCityMap().getTiles()).isDeepEqualTo(found().getCityMap().getTiles());
  }

  @Test
  void theSameNumbersGiveTheSameCityAfterAYear() {
    assertThat(afterAYear(found()).getStorage().toBytes())
        .isEqualTo(afterAYear(found()).getStorage().toBytes());
  }

  @Test
  void aFoundedCityRunsWithTheChosenLevelAndMode() {
    assertThat(found().getRun().getState())
        .contains(
            new RunState(
                FIRST_NUMBER + 1,
                RunStart.NEW_MAP,
                FIRST_NUMBER,
                0,
                HARD_LEVEL,
                GameMode.MODERN,
                GameMode.MODERN.startingRules(),
                List.of()));
  }
}
