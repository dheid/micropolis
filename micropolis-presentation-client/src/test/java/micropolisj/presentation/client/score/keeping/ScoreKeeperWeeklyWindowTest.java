package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.newcity.GeneratedMaps;
import micropolisj.presentation.client.newcity.NewCityChooser;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.weekly.WeeklyCity;
import micropolisj.presentation.client.score.weekly.WeeklyOffers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The way of a run on the map of the week, from the "new city" window to its board. */
class ScoreKeeperWeeklyWindowTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2027-01-20T10:00:00Z"), ZoneOffset.UTC);
  private static final int TEN_YEARS_AND_A_LITTLE = 10 * 48 + 2;

  @TempDir private Path folder;

  @Test
  void putsAResultOnTheBoardOfTheWeekAfterTenYears() {
    KeptScores scores = new KeptScores(folder, CLOCK, Runnable::run);
    ScoreKeeper keeper = new ScoreKeeper(scores, CLOCK, result -> {});
    WeeklyCity week =
        new WeeklyOffers(CLOCK, scores, Runnable::run)
            .openNow(
                () -> new City(new Random(1)), (city, name) -> playTenYears(keeper, city), () -> 8L)
            .find();
    NewCityChooser chooser =
        new NewCityChooser(
            new GeneratedMaps(
                () -> new City(new Random(1)), () -> GameMode.MODERN, (city, name) -> {}, () -> 1L),
            0,
            /* showCancelOption= */ true,
            () -> {});
    chooser.setFixedMap(week.map());

    chooser.found();

    assertThat(
            scores
                .list()
                .entries(
                    new ScoreBoard(
                        ScoreCategory.WEEKLY,
                        "2027-W03",
                        GameMode.MODERN,
                        week.map().level(),
                        /* aided= */ false)))
        .hasSize(1);
  }

  private static void playTenYears(ScoreKeeper keeper, City city) {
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
    while (city.getSimulation().time().getCityTime() < TEN_YEARS_AND_A_LITTLE) {
      city.getSimulation().step().animate();
    }
  }
}
