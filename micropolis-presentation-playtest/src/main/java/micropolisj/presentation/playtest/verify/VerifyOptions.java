package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

/** The arguments of the check. */
final class VerifyOptions {

  /** How long the whole check may work; without it, as long as it takes. */
  @Option(names = "--max-seconds")
  private @Nullable Long maxSeconds;

  @Parameters(index = "0")
  private @Nullable Path folder;

  private VerifyOptions() {}

  static VerifyOptions parse(String... arguments) throws CommandException {
    VerifyOptions options = new VerifyOptions();
    try {
      new CommandLine(options).setExpandAtFiles(false).parseArgs(arguments);
    } catch (CommandLine.ParameterException e) {
      throw new CommandException(String.valueOf(e.getMessage()), e);
    }
    if (options.maxSeconds != null && options.maxSeconds <= 0) {
      throw new CommandException("not a positive number for --max-seconds");
    }
    return options;
  }

  Path getFolder() {
    return checkNotNull(folder);
  }

  /** When a check that starts now has to stop. */
  Instant end(Instant start) {
    return maxSeconds == null ? Instant.MAX : start.plus(Duration.ofSeconds(maxSeconds));
  }
}
