package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.stream.IntStream;
import micropolisj.presentation.client.score.online.ListSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/** A large board. The time counts only where the checker runs, in a Linux container. */
@EnabledOnOs(OS.LINUX)
class BuildListsSizeTest {

  @TempDir private Path directory;

  private Checker checker;

  /** Apart from the test, so that its limit does not count the writing of 10,000 files. */
  @BeforeEach
  void acceptFiveThousandRuns() {
    checker = new Checker(directory);
    IntStream.rangeClosed(1, 5000)
        .forEach(number ->
            checker.accept(
                Arrival.of10Years(number, number % 997)
                    .withCountry(number % 2 == 0 ? "DE" : "FR")));
  }

  @Test
  @Timeout(10)
  void buildsListsOfFiveThousandEntriesInTime() {
    assertThat(checker.build().summary(TEN_YEARS + "/all/everyone"))
        .map(ListSummary::count)
        .contains(5000);
  }
}
