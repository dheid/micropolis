package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Random;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * A city that nobody changes must settle: with all rules of the modern mode on, its traffic and its
 * population do not swing from year to year without a cause. Players called a traffic model random
 * when the same city was choked one day and empty the next, and trips that flee a jammed road
 * together and return together once it has decayed could make a city pulse.
 */
@TestInstance(Lifecycle.PER_CLASS)
class TrafficStabilityTest {

  private static final int WARM_UP_YEARS = 10;
  private static final int MEASURED_YEARS = 10;
  private static final int WEEKS_PER_YEAR = 48;

  /**
   * The traffic average of the years measured may differ by at most this fraction of its mean
   * between the lowest and the highest year. A third separates a city that settles, whose average
   * moves by a few percent with the cars that happen to be on the road when the year ends, from one
   * that pulses between a jam and empty streets.
   */
  private static final double TRAFFIC_SWING_LIMIT = 1.0 / 3;

  /**
   * The same for the population, which follows the traffic through the growth of the zones: a tenth
   * is far more than a settled city moves and far less than one that loses and regains its people.
   */
  private static final double POPULATION_SWING_LIMIT = 1.0 / 10;

  private int[] traffic;
  private int[] population;

  @BeforeAll
  void runUnchangedCity() throws IOException {
    int[][] series = measuredYears();
    traffic = series[0];
    population = series[1];
  }

  /** The traffic averages and the populations at the end of each measured year of a run. */
  private static int[][] measuredYears() throws IOException {
    CityParts parts = new CityParts(new Random(42));
    City city = new City(parts);
    try (InputStream file = TrafficStabilityTest.class.getResourceAsStream("haight.cty")) {
      city.getStorage().open(file);
    }
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().toggleDisasters();
    int[] averages = new int[MEASURED_YEARS];
    int[] populations = new int[MEASURED_YEARS];
    for (int year = 0; year < WARM_UP_YEARS + MEASURED_YEARS; year++) {
      playUntilYearEnds(city, parts);
      if (year >= WARM_UP_YEARS) {
        averages[year - WARM_UP_YEARS] = parts.getScans().getTrafficAverage();
        populations[year - WARM_UP_YEARS] = parts.getDemand().getTotalPopulation();
      }
    }
    return new int[][] {averages, populations};
  }

  private static void playUntilYearEnds(City city, CityParts parts) {
    int year = parts.getClock().getCityTime() / WEEKS_PER_YEAR;
    while (parts.getClock().getCityTime() / WEEKS_PER_YEAR == year) {
      city.getSimulation().step().animate();
    }
  }

  private static double swingOverMean(int... values) {
    int minimum = Arrays.stream(values).min().orElseThrow();
    int maximum = Arrays.stream(values).max().orElseThrow();
    return (maximum - minimum) / Arrays.stream(values).average().orElseThrow();
  }

  @Test
  void trafficOfAnUnchangedCitySettles() {
    assertThat(swingOverMean(traffic)).isLessThanOrEqualTo(TRAFFIC_SWING_LIMIT);
  }

  @Test
  void populationOfAnUnchangedCitySettles() {
    assertThat(swingOverMean(population)).isLessThanOrEqualTo(POPULATION_SWING_LIMIT);
  }

  @Test
  void aSecondRunGivesTheSameYears() throws IOException {
    assertThat(measuredYears()).isEqualTo(new int[][] {traffic, population});
  }
}
