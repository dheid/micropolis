package micropolisj.presentation.playtest.verify;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.NoSuchFileException;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import micropolisj.presentation.playtest.protocol.CommandException;

/**
 * Entry point of the check of submitted runs: replays every record of a folder that has no verdict
 * yet and writes one beside it. {@code docs/HIGHSCORES.md} describes the files and the arguments.
 */
public final class VerifyRuns {

  private static final Logger LOG = System.getLogger(VerifyRuns.class.getName());

  /** Every record has a verdict. */
  private static final int DONE = 0;

  /** The arguments or the folder cannot be used. */
  private static final int FAILED = 1;

  /** Records are left, for another start. */
  private static final int LEFT = 2;

  private VerifyRuns() {}

  public static void main(String[] args) {
    System.setProperty("java.awt.headless", "true");
    Locale.setDefault(Locale.US);
    System.exit(run(args, Clock.systemUTC()));
  }

  static int run(String[] args, Clock clock) {
    try {
      VerifyOptions options = VerifyOptions.parse(args);
      Instant end = options.end(clock.instant());
      SubmissionFolder folder = new SubmissionFolder(options.getFolder());
      return checkAll(folder, new RecordCheck(folder, clock, end), clock, end);
    } catch (NoSuchFileException e) {
      LOG.log(Level.ERROR, "No such folder: " + e.getFile());
      return FAILED;
    } catch (CommandException | IOException e) {
      LOG.log(Level.ERROR, "The check failed: " + e.getMessage());
      return FAILED;
    }
  }

  private static int checkAll(SubmissionFolder folder, RecordCheck check, Clock clock, Instant end)
      throws IOException {
    int left = 0;
    for (String id : folder.openIds()) {
      if (!clock.instant().isBefore(end) || !settle(folder, check, id)) {
        left++;
      }
    }
    if (left > 0) {
      LOG.log(Level.INFO, "Records left for the next start: " + left);
      return LEFT;
    }
    return DONE;
  }

  /** Whether the record has its verdict now. */
  private static boolean settle(SubmissionFolder folder, RecordCheck check, String id) {
    Optional<Verdict> verdict = Isolation.guard(() -> check.verdict(id));
    if (verdict.isEmpty()) {
      return false;
    }
    try {
      folder.write(id, verdict.get());
    } catch (IOException e) {
      LOG.log(Level.ERROR, id + ": the verdict cannot be written");
      return false;
    }
    LOG.log(Level.INFO, id + ": " + verdict.get().outcome());
    return true;
  }
}
