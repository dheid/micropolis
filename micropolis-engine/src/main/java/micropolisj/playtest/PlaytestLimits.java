package micropolisj.playtest;

/** How much one unattended session may do. */
record PlaytestLimits(int maxSteps, int maxCommands) {
  private static final int DEFAULT_MAX_STEPS = 1_000_000;
  private static final int DEFAULT_MAX_COMMANDS = 10_000;

  static PlaytestLimits parse(String... options) throws CommandException {
    int maxSteps = DEFAULT_MAX_STEPS;
    int maxCommands = DEFAULT_MAX_COMMANDS;
    for (int i = 0; i < options.length; i += 2) {
      switch (options[i]) {
        case "--max-steps" -> {
          maxSteps = positive(options, i + 1);
        }
        case "--max-commands" -> {
          maxCommands = positive(options, i + 1);
        }
        default -> throw new CommandException("unknown option: " + options[i]);
      }
    }
    return new PlaytestLimits(maxSteps, maxCommands);
  }

  private static int positive(String[] options, int index) throws CommandException {
    if (index >= options.length) {
      throw new CommandException("missing value for " + options[index - 1]);
    }
    try {
      int value = Integer.parseInt(options[index]);
      if (value > 0) {
        return value;
      }
    } catch (NumberFormatException e) {
      throw new CommandException("not a number: " + options[index], e);
    }
    throw new CommandException("not a positive number: " + options[index]);
  }
}
