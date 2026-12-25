package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.nio.file.Path;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine;
import picocli.CommandLine.Option;

/** The arguments of the building of the lists. */
final class BuildOptions {

  /** The folder of the submissions and the requests for removal. */
  @Option(names = "--submissions", required = true)
  private @Nullable Path submissions;

  /** The folder of the verdicts; without it, the one of the submissions. */
  @Option(names = "--verdicts")
  private @Nullable Path verdicts;

  /** The file of all entries; without it, there is no entry yet. */
  @Option(names = "--entries")
  private @Nullable Path entries;

  @Option(names = "--out", required = true)
  private @Nullable Path out;

  private BuildOptions() {}

  static BuildOptions parse(String... arguments) throws CommandException {
    BuildOptions options = new BuildOptions();
    try {
      new CommandLine(options).setExpandAtFiles(false).parseArgs(arguments);
    } catch (CommandLine.ParameterException e) {
      throw new CommandException(String.valueOf(e.getMessage()), e);
    }
    return options;
  }

  /**
   * The entries to go on from.
   *
   * @throws IOException if the file cannot be read
   */
  CheckerState state() throws IOException {
    return entries == null ? CheckerState.empty() : CheckerState.read(entries);
  }

  Arrivals arrivals() {
    Path folder = checkNotNull(submissions);
    return new Arrivals(
        new SubmissionFolder(folder), new SubmissionFolder(verdicts == null ? folder : verdicts));
  }

  /**
   * The empty folder to write into.
   *
   * @throws IOException if it is not empty
   */
  BuildOutput output() throws IOException {
    return new BuildOutput(checkNotNull(out));
  }
}
