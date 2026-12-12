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
import java.util.Locale;
import java.util.ServiceLoader;

/** Entry point of the headless playtest session: commands on the input, answers on the output. */
final class Playtest {
  private static final Logger LOG = System.getLogger(Playtest.class.getName());

  private Playtest() {}

  public static void main(String[] args) {
    // failed assertions of the game are findings; this has to happen before its classes load
    ClassLoader.getSystemClassLoader().setPackageAssertionStatus("micropolisj.engine", true);
    // pictures look the same on every machine, with or without a display
    System.setProperty("java.awt.headless", "true");
    Locale.setDefault(Locale.US);
    System.exit(run(args, System.in, System.out));
  }

  static int run(String[] args, InputStream in, PrintStream out) {
    try {
      PlaytestOptions options = PlaytestOptions.parse(args);
      Findings findings = new Findings();
      ReportFolder report = ReportFolder.open(options.getReport());
      CityPainter painter = ServiceLoader.load(CityPainter.class).findFirst().orElse(null);
      PlaytestSession session =
          new PlaytestSession(options.getMaxSteps(), findings, System::nanoTime, painter, report);
      PlaytestRunner<StatusReport> runner =
          new PlaytestRunner<>(session, options.getMaxCommands(), report);
      LogWatch warnings = new LogWatch(findings, session::week);
      try (warnings;
          BufferedReader commands = commands(options, in)) {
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
