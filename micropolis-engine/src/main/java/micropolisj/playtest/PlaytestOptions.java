package micropolisj.playtest;

import java.nio.file.Path;
import lombok.AccessLevel;
import lombok.Getter;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine;
import picocli.CommandLine.Option;

/** How much one unattended session may do, and where it reads from and writes to. */
@Getter(AccessLevel.PACKAGE)
final class PlaytestOptions {

  @Option(names = "--max-steps", defaultValue = "1000000")
  private int maxSteps;

  @Option(names = "--max-commands", defaultValue = "10000")
  private int maxCommands;

  @Option(names = "--script")
  private @Nullable Path script;

  @Option(names = "--report")
  private @Nullable Path report;

  @Option(names = "--replay")
  private @Nullable Path replay;

  private PlaytestOptions() {}

  static PlaytestOptions parse(String... arguments) throws CommandException {
    PlaytestOptions options = new PlaytestOptions();
    try {
      new CommandLine(options).setExpandAtFiles(false).parseArgs(arguments);
    } catch (CommandLine.ParameterException e) {
      throw new CommandException(String.valueOf(e.getMessage()), e);
    }
    requirePositive("--max-steps", options.maxSteps);
    requirePositive("--max-commands", options.maxCommands);
    if (options.replay != null && (options.script != null || options.report != null)) {
      throw new CommandException("--replay takes its commands and report from its folder");
    }
    return options;
  }

  private static void requirePositive(String option, int value) throws CommandException {
    if (value <= 0) {
      throw new CommandException("not a positive number for " + option + ": " + value);
    }
  }
}
