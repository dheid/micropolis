package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.weekly.WeeklyMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** What a run on the map of a week gives. */
class ScoreKeeperWeeklyTest {

  private static final WeeklyMap WEEK = WeeklyMap.onDay(FakeRunCity.DAY);

  @TempDir private Path folder;

  @Test
  void entersThePointsOfTheTenthYearOnTheBoardOfTheWeek() {
    FakeRunCity city = new FakeRunCity(folder).playingWeek(WEEK.seed(), WEEK.level(), 9).followed();

    city.closeYears(10);

    assertThat(city.entries(ScoreCategory.WEEKLY, WEEK.week(), /* aided= */ false))
        .extracting(ScoreEntry::value)
        .containsExactly(1000);
  }

  @ParameterizedTest
  @EnumSource(
      value = ScoreCategory.class,
      names = {"AFTER_10_YEARS", "AFTER_25_YEARS", "AFTER_50_YEARS"})
  void entersNoOtherYearsOfAWeeklyRun(ScoreCategory category) {
    FakeRunCity city = new FakeRunCity(folder).playingWeek(WEEK.seed(), WEEK.level(), 9).followed();

    city.closeYears(50);

    assertThat(city.entries(category, "", /* aided= */ false)).isEmpty();
  }

  @Test
  void entersNoRaceOfAWeeklyRun() {
    FakeRunCity city = new FakeRunCity(folder).playingWeek(WEEK.seed(), WEEK.level(), 0).followed();

    city.tell(MicropolisMessage.POP_10K_REACHED);

    assertThat(city.getEntered()).isEmpty();
  }

  @Test
  void entersNothingForASeedOfNoWeek() {
    FakeRunCity city = new FakeRunCity(folder).playingWeek(99, WEEK.level(), 9).followed();

    city.closeYears(10);

    assertThat(city.getEntered()).isEmpty();
  }
}
