package micropolisj.presentation.playtest;

import java.nio.file.Path;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.scenario.Scenario;
import micropolisj.presentation.playtest.sweep.SeedRange;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine;
import picocli.CommandLine.Option;

/** How much one unattended session may do, and where it reads from and writes to. */
@Getter(AccessLevel.PACKAGE)
final class PlaytestOptions {

  private static final int DEFAULT_MAX_STEPS = 1_000_000;
  private static final int DEFAULT_MAX_COMMANDS = 10_000;

  @Option(names = "--max-steps")
  private @Nullable Integer maxSteps;

  @Option(names = "--max-commands")
  private @Nullable Integer maxCommands;

  @Option(names = "--scenario")
  private @Nullable String scenarioName;

  private @Nullable Scenario scenario;

  @Option(names = "--script")
  private @Nullable Path script;

  @Option(names = "--report")
  private @Nullable Path report;

  @Option(names = "--replay")
  private @Nullable Path replay;

  @Option(names = "--seeds")
  private @Nullable String seedRange;

  /** Whether a sweep ends with a summary; a comparison always does. */
  @Option(names = "--summary")
  private boolean summary;

  /** The second script of a comparison. */
  @Option(names = "--compare")
  private @Nullable Path compare;

  /** Simulation steps between two checks of the map. */
  @Option(names = "--map-check-interval", defaultValue = "1")
  private int mapCheckInterval;

  private @Nullable SeedRange seeds;

  private PlaytestOptions() {}

  static PlaytestOptions parse(String... arguments) throws CommandException {
    PlaytestOptions options = new PlaytestOptions();
    try {
      new CommandLine(options).setExpandAtFiles(false).parseArgs(arguments);
    } catch (CommandLine.ParameterException e) {
      throw new CommandException(String.valueOf(e.getMessage()), e);
    }
    if (options.replay != null
        && (options.script != null || options.report != null || options.scenarioName != null)) {
      throw new CommandException("--replay takes its commands and report from its folder");
    }
    options.seeds = options.parseSeeds();
    if (options.scenarioName != null) {
      options.scenario = Scenario.named(options.scenarioName);
    }
    requirePositive("--max-steps", options.getMaxSteps());
    requirePositive("--max-commands", options.getMaxCommands());
    requirePositive("--map-check-interval", options.mapCheckInterval);
    return options;
  }

  /** The seeds of a sweep, null without one. A sweep keeps no report folder. */
  private @Nullable SeedRange parseSeeds() throws CommandException {
    if (seedRange == null) {
      if (summary || compare != null) {
        throw new CommandException("--summary and --compare need --seeds");
      }
      return null;
    }
    if (report != null || replay != null) {
      throw new CommandException("--seeds cannot be combined with --report or --replay");
    }
    return SeedRange.parse(seedRange);
  }

  /** The limit given on the command line, else the one of the scenario. */
  int getMaxSteps() {
    if (maxSteps != null) {
      return maxSteps;
    }
    return scenario == null ? DEFAULT_MAX_STEPS : scenario.maxSteps();
  }

  int getMaxCommands() {
    if (maxCommands != null) {
      return maxCommands;
    }
    return scenario == null ? DEFAULT_MAX_COMMANDS : scenario.maxCommands();
  }

  private static void requirePositive(String option, int value) throws CommandException {
    if (value <= 0) {
      throw new CommandException("not a positive number for " + option + ": " + value);
    }
  }
}
