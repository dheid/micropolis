package micropolisj.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.Path;

/** Entry point of the headless playtest session: commands on the input, answers on the output. */
final class Playtest {
  private static final Logger LOG = System.getLogger(Playtest.class.getName());

  private Playtest() {}

  public static void main(String[] args) {
    System.exit(run(args, System.in, System.out));
  }

  static int run(String[] args, InputStream in, PrintStream out) {
    try {
      PlaytestOptions options = PlaytestOptions.parse(args);
      PlaytestRunner runner =
          new PlaytestRunner<>(
              new PlaytestSession(options.getMaxSteps()),
              options.getMaxCommands(),
              ReportFolder.open(options.getReport()));
      try (BufferedReader commands = commands(options, in)) {
        return runner.run(commands, new PrintWriter(out, false, UTF_8));
      }
    } catch (CommandException | IOException e) {
      LOG.log(Level.ERROR, "Playtest session failed", e);
      return PlaytestRunner.INTERNAL_ERROR;
    }
  }

  private static BufferedReader commands(PlaytestOptions options, InputStream in)
      throws IOException {
    Path script = options.getScript();
    return script == null
        ? new BufferedReader(new InputStreamReader(in, UTF_8))
        : Files.newBufferedReader(script, UTF_8);
  }
}
