package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.replay.RunFoundings;
import micropolisj.gameplay.run.RunStart;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The keeper watching a simulated city. */
class ScoreKeeperCityTest {

  private static final int WEEKS_PER_YEAR = 48;

  @TempDir private Path folder;

  private final List<EnteredResult> entered = new ArrayList<>();

  private ScoreKeeper keeper() {
    KeptScores scores = new KeptScores(folder, Clock.systemUTC(), Runnable::run);
    return new ScoreKeeper(scores, Clock.systemUTC(), entered::add);
  }

  private static void follow(ScoreKeeper keeper, City city) {
    keeper.follow(
        WatchedRun.ofParts(
            city.getCityEvents(),
            city.getRun(),
            city.getEvaluation(),
            city.getSimulation().time(),
            () -> "Springfield",
            city.getHistory().getChronicle(),
            city.getBudget(),
            city.getSettings()));
  }

  private static City foundedCity() {
    City city = new City(new Random(1));
    RunFoundings.begin(city, RunStart.NEW_MAP, 1, 2);
    return city;
  }

  /** Simulates until the city is this many weeks old. */
  private static void simulateUntil(City city, int week) {
    while (city.getSimulation().time().getCityTime() < week) {
      city.getSimulation().step().animate();
    }
  }

  @Test
  void entersOneResultInTenSimulatedYearsAndALittleMore() {
    City city = foundedCity();
    follow(keeper(), city);

    simulateUntil(city, 11 * WEEKS_PER_YEAR);

    assertThat(entered).hasSize(1);
  }

  @Test
  void entersTheTenthYearInTheWeekItCloses() {
    City city = foundedCity();
    follow(keeper(), city);

    simulateUntil(city, 10 * WEEKS_PER_YEAR + 2);

    assertThat(entered).hasSize(1);
  }

  @Test
  void entersNothingAgainForTheSavedCityLoadedAgain() throws IOException {
    City city = foundedCity();
    simulateUntil(city, 10 * WEEKS_PER_YEAR + 2);
    City loaded = new City(new Random(1));
    loaded.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));
    follow(keeper(), loaded);

    simulateUntil(loaded, 11 * WEEKS_PER_YEAR);

    assertThat(entered).isEmpty();
  }

  @Test
  void releasesTheCityThatAnotherReplaced() {
    ScoreKeeper keeper = keeper();
    ReleaseProbe replaced = followAndReplace(keeper);

    assertThat(replaced.isReleased()).isTrue();
  }

  private static ReleaseProbe followAndReplace(ScoreKeeper keeper) {
    City city = foundedCity();
    follow(keeper, city);
    follow(keeper, foundedCity());
    return new ReleaseProbe(city);
  }
}
