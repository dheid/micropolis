package micropolisj.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.SequenceInputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.ServiceLoader;
import org.jspecify.annotations.Nullable;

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
      Path replay = options.getReplay();
      if (replay != null) {
        return new Replay(replay).run(out);
      }
      ReportFolder report = ReportFolder.open(options.getReport());
      SessionRecord session =
          SessionRecord.current(options.getMaxSteps(), options.getMaxCommands());
      report.getSummary().begin(session);
      try (BufferedReader commands = commands(options, in)) {
        return play(
            session,
            new Findings(),
            report,
            new RecordedCityFiles(report),
            commands,
            new PrintWriter(out, false, UTF_8));
      }
    } catch (CommandException | IOException e) {
      LOG.log(Level.ERROR, "Playtest session failed", e);
      return PlaytestRunner.INTERNAL_ERROR;
    }
  }

  /** Plays the commands in a session with the limits of the record. */
  static int play(
      SessionRecord limits,
      Findings findings,
      ReportFolder report,
      CityFiles files,
      BufferedReader commands,
      PrintWriter answers)
      throws IOException {
    CityPainter painter = ServiceLoader.load(CityPainter.class).findFirst().orElse(null);
    PlaytestSession session =
        new PlaytestSession(limits.maxSteps(), findings, System::nanoTime, painter, report, files);
    PlaytestRunner<StatusReport> runner =
        new PlaytestRunner<>(session, limits.maxCommands(), report);
    LogWatch warnings = new LogWatch(findings, session::week);
    try (warnings) {
      return runner.run(commands, answers);
    }
  }

  /** The moves of the scenario, then the commands of the script or the input. */
  private static BufferedReader commands(PlaytestOptions options, InputStream in)
      throws IOException {
    Path script = options.getScript();
    return new BufferedReader(
        new InputStreamReader(
            afterScenario(
                options.getScenario(), script == null ? in : Files.newInputStream(script)),
            UTF_8));
  }

  private static InputStream afterScenario(@Nullable Scenario scenario, InputStream commands) {
    return scenario == null
        ? commands
        : new SequenceInputStream(
            new ByteArrayInputStream(scenario.commandLines().getBytes(UTF_8)), commands);
  }
}
