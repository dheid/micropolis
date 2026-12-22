package micropolisj.presentation.playtest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.util.concurrent.ForkJoinTask;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.answer.Problem;
import micropolisj.presentation.playtest.answer.StatusReport;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.check.Inspector;
import micropolisj.presentation.playtest.check.Severity;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.report.ReportFolder;
import micropolisj.presentation.playtest.sweep.SeedRange;
import micropolisj.presentation.playtest.sweep.SeedResult;
import micropolisj.presentation.playtest.sweep.SeedSweep;
import micropolisj.presentation.playtest.sweep.SweepLine;
import micropolisj.presentation.playtest.sweep.SweepScript;
import org.jspecify.annotations.Nullable;

/**
 * One run of a sweep: a session of its own, which keeps and paints nothing, founds its city with
 * the seed of the run.
 */
@RequiredArgsConstructor
final class SweepRun implements Game<StatusReport> {

  private final PlaytestSession session;
  private final long seed;

  /**
   * Plays the script once for each seed, as many runs at once as the processors allow, and returns
   * the exit code of the sweep.
   */
  static int sweep(
      SeedRange seeds, PlaytestOptions options, BufferedReader commands, PrintStream out)
      throws IOException, CommandException {
    SweepScript script = SweepScript.read(commands);
    return new SeedSweep(SweepRun::fork, seed -> play(script, options, seed)).run(seeds, out);
  }

  /**
   * Runs a task in the common pool of the JDK, which works on about as many tasks at once as there
   * are processors and never keeps the program running, so there is nothing to close.
   */
  private static void fork(Runnable task) {
    ForkJoinTask.adapt(task).fork();
  }

  /** Plays the script with the seed, with the limits of the options. */
  private static SeedResult play(SweepScript script, PlaytestOptions options, long seed) {
    PlaytestSession session =
        new PlaytestSession(
            options.getMaxSteps(),
            new Inspector(new Findings(), System::nanoTime, options.getMapCheckInterval()),
            null,
            ReportFolder.none(),
            new RecordedCityFiles(ReportFolder.none()));
    SweepRun run = new SweepRun(session, seed);
    PlaytestRunner<StatusReport> runner =
        new PlaytestRunner<>(run, options.getMaxCommands(), ReportFolder.none());
    try {
      int exitCode = runner.run(script.open(), new PrintWriter(Writer.nullWriter()));
      return new SeedResult(run.line(runner.getFirstProblem()), exitCode);
    } catch (IOException e) {
      // neither a string nor a run without a folder can fail to read or write
      throw new UncheckedIOException(e);
    }
  }

  /** The first thing that went wrong, or else the city as the script left it. */
  private SweepLine line(@Nullable Problem problem) {
    if (problem != null) {
      return SweepLine.failed(seed, problem.title() + ": " + problem.detail());
    }
    return findings().all().stream()
        .filter(finding -> finding.severity() != Severity.ANOMALY)
        .findFirst()
        .map(finding ->
            SweepLine.failed(
                seed, finding.check() + " " + finding.kind() + ": " + finding.detail()))
        .orElseGet(this::outcome);
  }

  private SweepLine outcome() {
    try {
      return new SweepLine(seed, session.outlook(), null);
    } catch (CommandException e) {
      return SweepLine.failed(seed, String.valueOf(e.getMessage()));
    }
  }

  @Override
  public Record execute(Command<?> command) throws CommandException {
    return session.execute(SweepScript.withSeed(command, seed));
  }

  @Override
  public boolean isStepLimitReached() {
    return session.isStepLimitReached();
  }

  @Override
  public int stepsTaken() {
    return session.stepsTaken();
  }

  @Override
  public Findings findings() {
    return session.findings();
  }

  @Override
  public int week() {
    return session.week();
  }

  /** Nobody reads the full status of a run. */
  @Override
  public @Nullable StatusReport summary() {
    return null;
  }
}
