package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Runs.YEAR;
import static micropolisj.presentation.playtest.verify.Runs.newMap;
import static micropolisj.presentation.playtest.verify.Submissions.FIRST;
import static micropolisj.presentation.playtest.verify.Submissions.SECOND;
import static micropolisj.presentation.playtest.verify.Submissions.tenYears;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import micropolisj.presentation.client.score.online.RefusalReason;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** How long the whole check may work, and the exit codes. */
class VerifyRunsLimitTest {

  /** The clock of the check moves 2 ms with every question, so a second is 500 frames. */
  private static final String ONE_SECOND = "--max-seconds=1";

  @TempDir private Path directory;

  private Submissions twoRecords() throws IOException {
    Submissions folder = new Submissions(directory);
    folder.add(FIRST, tenYears(0), newMap(11 * YEAR));
    folder.add(SECOND, tenYears(0), newMap(11 * YEAR));
    return folder;
  }

  @Test
  void endsWithItsOwnCodeWhenRecordsAreLeft() throws IOException {
    assertThat(twoRecords().runCheck(ONE_SECOND)).isEqualTo(2);
  }

  @Test
  void givesNoVerdictWhenTheTimeOfTheRunIsUp() throws IOException {
    Submissions folder = twoRecords();

    folder.runCheck(ONE_SECOND);

    assertThat(folder.verdict(FIRST) + folder.verdict(SECOND)).isEmpty();
  }

  @Test
  void refusesARunThatNeedsMoreThanFortyFiveSeconds() throws IOException {
    Submissions folder = new Submissions(directory);
    // 20 years of 1,536 frames are 61 seconds of this clock
    folder.add(FIRST, tenYears(0), newMap(20 * YEAR));

    folder.runCheck();

    assertThat(folder.verdict(FIRST)).contains(RefusalReason.TIMEOUT.name());
  }

  @Test
  void failsForAFolderThatIsNotThere() {
    assertThat(new Submissions(directory.resolve("missing")).runCheck()).isEqualTo(1);
  }

  @Test
  void failsForATimeThatIsNotPositive() {
    assertThat(new Submissions(directory).runCheck("--max-seconds=0")).isEqualTo(1);
  }

  @Test
  void failsWithoutAFolder() {
    assertThat(VerifyRuns.run(new String[0], Clock.systemUTC())).isEqualTo(1);
  }
}
