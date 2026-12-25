package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.TEN_YEARS;
import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Which files a later run writes. */
class BuildListsChangeTest {

  @TempDir private Path directory;

  private Checker listed() {
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500));
    checker.build();
    checker.clear();
    return checker;
  }

  @Test
  void writesNothingWhenNothingChanged() {
    assertThat(listed().build(Checker.NOW.plus(Duration.ofHours(6))).written()).isEmpty();
  }

  @Test
  void leavesTheListsOfEarlierWeeks() {
    Checker checker = listed();
    checker.accept(Arrival.of10Years(2, 700).withDay("2027-01-12"));

    assertThat(checker.build().written())
        .noneMatch(path -> path.startsWith(TEN_YEARS + "/2027-w01/"));
  }

  @Test
  void writesEverythingAgainThatMayNotHaveBeenStored() {
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500));
    Lists first = checker.build();
    // the courier keeps this state until the lists are stored, so it is what is left after a cut
    checker.setPreviousEntries(first.out().resolve("entries.pending.json"));

    assertThat(checker.build().written()).isEqualTo(first.written());
  }

  @Test
  void removesWhatMayHaveBeenStoredByARunThatWasCutOff() {
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500));
    Lists first = checker.build();
    checker.setPreviousEntries(first.out().resolve("entries.pending.json"));
    checker.remove(idOf(1), Arrival.SECRET);

    assertThat(checker.build().removed()).contains(TEN_YEARS + "/all/everyone/page-1.json");
  }

  @Test
  void keepsAStatusForThirtyDays() {
    Checker checker = listed();

    assertThat(checker.build(Checker.NOW.plus(Duration.ofDays(29))).removed()).isEmpty();
  }

  @Test
  void removesAStatusAfterThirtyDays() {
    Checker checker = listed();

    assertThat(checker.build(Checker.NOW.plus(Duration.ofDays(30))).removed())
        .containsExactly("status/" + idOf(1) + ".json");
  }
}
