package micropolisj.presentation.playtest.verify;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import micropolisj.presentation.playtest.protocol.Protocol;
import tools.jackson.core.JacksonException;

/**
 * Entry point that turns the submissions of a folder, as the server stores them, into the two files
 * that {@link VerifyRuns} reads of each run. The same parser reads them here and when the lists are
 * built, so that the board that is replayed is the board that is listed. A damaged submission is
 * left out; {@link BuildLists} refuses it.
 */
public final class SplitRuns {

  private static final Logger LOG = System.getLogger(SplitRuns.class.getName());

  /** Every usable submission has its two files. */
  private static final int DONE = 0;

  /** The argument or the folder cannot be used. */
  private static final int FAILED = 1;

  private static final int ARGUMENTS = 1;

  private SplitRuns() {}

  public static void main(String[] args) {
    System.setProperty("java.awt.headless", "true");
    Locale.setDefault(Locale.US);
    System.exit(run(args));
  }

  static int run(String... args) {
    if (args.length != ARGUMENTS) {
      LOG.log(Level.ERROR, "Usage: SplitRuns <folder>");
      return FAILED;
    }
    try {
      splitAll(new SubmissionFolder(Path.of(args[0])));
      return DONE;
    } catch (NoSuchFileException e) {
      LOG.log(Level.ERROR, "No such folder: " + e.getFile());
      return FAILED;
    } catch (IOException | UncheckedIOException e) {
      LOG.log(Level.ERROR, "Cannot split the submissions", e);
      return FAILED;
    }
  }

  private static void splitAll(SubmissionFolder folder) throws IOException {
    for (String id : folder.ids(SubmissionFolder.SUBMITTED_RUN)) {
      Optional<byte[]> json =
          folder.read(id, SubmissionFolder.SUBMITTED_RUN, SubmittedRun.MAX_BYTES);
      if (json.isPresent()) {
        split(folder, id, json.get());
      }
    }
  }

  private static void split(SubmissionFolder folder, String id, byte[] json) throws IOException {
    SubmittedRun run;
    try {
      run = SubmittedRun.parse(id, json);
    } catch (JacksonException | IllegalArgumentException e) {
      // the message of a parser may quote the file of a stranger
      LOG.log(Level.WARNING, "Damaged submission " + id);
      return;
    }
    folder.write(id, SubmissionFolder.MOVES, run.decodedMoves());
    folder.write(
        id,
        SubmissionFolder.JSON,
        Protocol.JSON.writeValueAsBytes(new Submission(run.scoreBoard(), run.value())));
  }
}
