package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.TEN_YEARS;
import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.online.RunStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The time spans and groups of the lists of an entry. */
class BuildListsSpanTest {

  private static final String WEEK_BOARD = "weekly/2026-w53/modern/easy";

  @TempDir private Path directory;

  private static List<String> summaries(Lists lists) {
    return lists.written().stream()
        .filter(path -> path.endsWith("/summary.json"))
        .map(path -> path.substring(0, path.length() - "/summary.json".length()))
        .toList();
  }

  @Test
  void entersTheWeekAndTheQuarterOfTheDayAndAllTimes() {
    Checker checker = new Checker(directory);
    // a Friday that belongs to the last week of the year before
    checker.accept(Arrival.of10Years(1, 500).withDay("2027-01-01"));

    assertThat(summaries(checker.build()))
        .containsExactlyInAnyOrderElementsOf(
            Stream.of("all", "2027-q1", "2026-w53")
                .flatMap(span ->
                    Stream.of("everyone", "platform-desktop")
                        .map(group -> TEN_YEARS + "/" + span + "/" + group))
                .toList());
  }

  @Test
  void entersTheListsOfTheCountryAndOfTheGroup() {
    Checker checker = new Checker(directory);
    checker.accept(
        Arrival.of10Years(1, 500)
            .withPlatform("android")
            .withCountry("DE")
            .withGroup("0123456789abcdef".repeat(4)));

    assertThat(summaries(checker.build()))
        .filteredOn(path -> path.startsWith(TEN_YEARS + "/all/"))
        .containsExactly(
            TEN_YEARS + "/all/country-de",
            TEN_YEARS + "/all/everyone",
            TEN_YEARS + "/all/group-0123456789abcdef0123456789abcdef",
            TEN_YEARS + "/all/platform-android");
  }

  @Test
  void givesTheMapOfAWeekOnlyItsOwnWeek() {
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500).withBoard(WEEK_BOARD));

    assertThat(summaries(checker.build()))
        .containsExactly(
            WEEK_BOARD + "/2026-w53/everyone", WEEK_BOARD + "/2026-w53/platform-desktop");
  }

  @Test
  void takesTheMapOfAWeekUntilSevenDaysAfterIt() {
    Checker checker = new Checker(directory);
    // the week ends on Sunday, the 3rd of January
    checker.accept(Arrival.of10Years(1, 500).withBoard(WEEK_BOARD).withDay("2027-01-10"));

    assertThat(summaries(checker.build())).isNotEmpty();
  }

  @Test
  void refusesARunForAClosedMapOfAWeek() {
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500).withBoard(WEEK_BOARD).withDay("2027-01-11"));

    assertThat(checker.build().statusOf(idOf(1)))
        .map(RunStatus::reason)
        .contains(RefusalReason.CLOSED);
  }

  @Test
  void keepsTheListOfAClosedWeekAsItIs() {
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500).withBoard(WEEK_BOARD));
    checker.build();
    checker.clear();
    checker.accept(Arrival.of10Years(2, 900).withBoard(WEEK_BOARD).withDay("2027-01-11"));

    assertThat(checker.build().written()).containsExactly("status/" + idOf(2) + ".json");
  }
}
