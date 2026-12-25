package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Runs.YEAR;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The record that the game keeps at a mark gives the checker the value of the entry. */
class PublishedRunTest {

  @TempDir private Path folder;

  private String verdictOf(KeptRun run) throws IOException {
    Path submissions = Files.createDirectory(folder.resolve("submissions"));
    Submissions checker = new Submissions(submissions);
    checker.add(Submissions.FIRST, Submissions.tenYears(run.tenYears().value()), run.keptFile());
    checker.runCheck();
    return checker.verdict(Submissions.FIRST);
  }

  private static String accepted(KeptRun run) {
    return "{\"accepted\":true,\"value\":" + run.tenYears().value() + ",";
  }

  @Test
  void isAcceptedThoughThePlayerGoesOnPlaying() throws IOException {
    KeptRun run = new KeptRun(folder.resolve("game"));
    run.current().run(10 * YEAR);
    run.current().runUntilYears(10);
    run.current().getHand().fire();
    run.current().run(2 * YEAR);

    assertThat(verdictOf(run)).startsWith(accepted(run));
  }

  @Test
  void isAcceptedForAResultReachedAfterSavingAndLoading() throws IOException {
    KeptRun run = new KeptRun(folder.resolve("game"));
    run.current().run(5 * YEAR);
    run.play(run.current().reopened(3));
    run.current().run(5 * YEAR);
    run.current().runUntilYears(10);
    // the keeper hears of the year with the next census
    run.current().run(YEAR);

    assertThat(verdictOf(run)).startsWith(accepted(run));
  }
}
