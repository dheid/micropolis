package micropolisj.presentation.playtest;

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
import java.util.function.LongFunction;
import micropolisj.presentation.playtest.answer.StatusReport;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.check.Inspector;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.FilmStudio;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.report.Replay;
import micropolisj.presentation.playtest.report.ReportFolder;
import micropolisj.presentation.playtest.report.SessionRecord;
import micropolisj.presentation.playtest.scenario.Scenario;
import micropolisj.presentation.playtest.sweep.SeedRange;
import micropolisj.presentation.playtest.sweep.SeedResult;
import micropolisj.presentation.playtest.sweep.Sweep;
import org.jspecify.annotations.Nullable;

/** Entry point of the headless playtest session: commands on the input, answers on the output. */
public final class Playtest {
  private static final Logger LOG = System.getLogger(Playtest.class.getName());

  private Playtest() {}

  public static void main(String[] args) {
    // failed assertions of the game are findings; this has to happen before its classes load
    ClassLoader.getSystemClassLoader().setPackageAssertionStatus("micropolisj.gameplay", true);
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
      SeedRange seeds = options.getSeeds();
      if (seeds != null) {
        return sweep(new Sweep(seeds, out), options, in);
      }
      ReportFolder report = ReportFolder.open(options.getReport());
      SessionRecord session =
          SessionRecord.current(options.getMaxSteps(), options.getMaxCommands());
      report.getSummary().begin(session);
      try (BufferedReader commands = commands(options, options.getScript(), in)) {
        return play(
            session,
            new Inspector(new Findings(), System::nanoTime, options.getMapCheckInterval()),
            report,
            new RecordedCityFiles(report),
            commands,
            new PrintWriter(out, false, UTF_8));
      }
    } catch (CommandException e) {
      // A wrong command is user input, not a bug: the message says what to fix, no stack trace
      // needed.
      LOG.log(Level.ERROR, "Playtest session failed: " + e.getMessage());
      return PlaytestRunner.INTERNAL_ERROR;
    } catch (IOException e) {
      LOG.log(Level.ERROR, "Playtest session failed", e);
      return PlaytestRunner.INTERNAL_ERROR;
    }
  }

  /** Plays the script, against a second one if there is one. */
  private static int sweep(Sweep sweep, PlaytestOptions options, InputStream in)
      throws IOException, CommandException {
    LongFunction<SeedResult> script = eachSeed(options, options.getScript(), in);
    Path second = options.getCompare();
    if (second != null) {
      return sweep.compare(script, eachSeed(options, second, in));
    }
    return options.isSummary() ? sweep.summarize(script) : sweep.play(script);
  }

  /** Reads a script, so that it can be played with one seed after the other. */
  private static LongFunction<SeedResult> eachSeed(
      PlaytestOptions options, @Nullable Path script, InputStream in)
      throws IOException, CommandException {
    try (BufferedReader commands = commands(options, script, in)) {
      return SweepRun.eachSeed(commands, options);
    }
  }

  /** Plays the commands in a session with the limits of the record. */
  public static int play(
      SessionRecord limits,
      Inspector inspector,
      ReportFolder report,
      CityFiles files,
      BufferedReader commands,
      PrintWriter answers)
      throws IOException {
    CityPainter painter = ServiceLoader.load(CityPainter.class).findFirst().orElse(null);
    FilmStudio studio = ServiceLoader.load(FilmStudio.class).findFirst().orElse(null);
    PlaytestSession session =
        new PlaytestSession(
            limits.maxSteps(), inspector, painter, report, files, studio, VideoEncoder::start);
    PlaytestRunner<StatusReport> runner =
        new PlaytestRunner<>(session, limits.maxCommands(), report);
    return runner.run(commands, answers);
  }

  /** The moves of the scenario, then the commands of the script or the input. */
  private static BufferedReader commands(
      PlaytestOptions options, @Nullable Path script, InputStream in) throws IOException {
    InputStream commands = script == null ? in : Files.newInputStream(script);
    Scenario scenario = options.getScenario();
    return new BufferedReader(
        new InputStreamReader(scenario == null ? commands : scenario.before(commands), UTF_8));
  }
}
