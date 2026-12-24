package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Random;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunStates;
import micropolisj.gameplay.run.RunYear;
import org.junit.jupiter.api.Test;

/** The simulation closes the years of the run of its city. */
class RunYearsTest {

  private static final int WEEKS_PER_YEAR = 48;

  private static City townWithRun() {
    City city = TownFixture.town(4);
    city.getRun().begin(RunStates.fresh());
    return city;
  }

  /** Simulates until the first week after the given number of years has begun. */
  private static void play(City city, int years) {
    while (city.getSimulation().time().getCityTime() <= years * WEEKS_PER_YEAR) {
      city.getSimulation().step().animate();
    }
  }

  private static List<RunYear> years(City city) {
    return city.getRun().getState().map(RunState::years).orElseThrow();
  }

  private static char[][] mapPlantedWith(long seed, long firstSeed) {
    City city = new City(new Random(firstSeed));
    city.getRun().plant(seed);
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity();
    return city.getCityMap().getTiles();
  }

  @Test
  void theFirstYearHasTheNumbersOfItsEvaluation() {
    City city = townWithRun();

    play(city, 1);

    CityEval evaluation = city.getEvaluation();
    assertThat(years(city))
        .containsExactly(new RunYear(evaluation.getCityPop(), evaluation.getCityScore()));
  }

  @Test
  void theSecondYearFollowsTheFirst() {
    City city = townWithRun();

    play(city, 2);

    CityEval evaluation = city.getEvaluation();
    assertThat(years(city))
        .hasSize(2)
        .endsWith(new RunYear(evaluation.getCityPop(), evaluation.getCityScore()));
  }

  @Test
  void aCityWithoutARunKeepsNone() {
    City city = TownFixture.flatCity(4);

    play(city, 10);

    assertThat(city.getRun().getState()).isEmpty();
  }

  @Test
  void aPlantedSeedAloneGivesTheMap() {
    assertThat(mapPlantedWith(5, 1)).isDeepEqualTo(mapPlantedWith(5, 2));
  }
}
