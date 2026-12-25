package micropolisj.presentation.client.score.weekly;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.KeptScores;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WeeklyOfferTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2027-01-20T10:00:00Z"), ZoneOffset.UTC);
  private static final WeeklyMap WEEK = WeeklyMap.onDay(LocalDate.of(2027, 1, 20));

  @TempDir private Path folder;

  private final List<String> best = new ArrayList<>();

  private KeptScores scores() {
    return new KeptScores(folder, CLOCK, Runnable::run);
  }

  private static WeeklyOffer offer(KeptScores scores) {
    return new WeeklyOffers(CLOCK, scores, Runnable::run)
        .openNow(() -> new City(new Random(1)), (city, name) -> {}, () -> 8L);
  }

  private static ScoreEntry result(int value, boolean aided) {
    ScoreBoard board =
        new ScoreBoard(ScoreCategory.WEEKLY, WEEK.week(), GameMode.MODERN, WEEK.level(), aided);
    return new ScoreEntry(value, board, value, LocalDate.of(2027, 1, 19), "Springfield", List.of());
  }

  private void askForBestWith(ScoreEntry... entries) {
    KeptScores scores = scores();
    for (ScoreEntry entry : entries) {
      scores.list().add(entry);
    }
    WeeklyOffer offer = offer(scores);
    offer.whenBestKnown(offer.find(), best::add);
  }

  @Test
  void offersTheWeekOfTheDayItWasOpened() {
    assertThat(offer(scores()).find().week()).isEqualTo("2027-W03");
  }

  @Test
  void showsTheDifficultyOfTheWeek() {
    assertThat(offer(scores()).find().map().level()).isEqualTo(WEEK.level());
  }

  @Test
  void tellsTheOwnBestOfTheWeek() {
    askForBestWith(
        result(20_000, /* aided= */ false),
        result(35_000, /* aided= */ false),
        result(50_000, /* aided= */ true));

    assertThat(best).containsExactly("Your best: 35,000 points");
  }

  @Test
  void saysNothingWithOnlyAidedResults() {
    askForBestWith(result(50_000, /* aided= */ true));

    assertThat(best).isEmpty();
  }
}
