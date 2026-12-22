package micropolisj.presentation.playtest;

import com.google.common.base.Throwables;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.answer.FinalAnswer;
import micropolisj.presentation.playtest.answer.Problem;
import micropolisj.presentation.playtest.answer.Response;
import micropolisj.presentation.playtest.check.Finding;
import micropolisj.presentation.playtest.check.GameFailure;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.QuitCommand;
import micropolisj.presentation.playtest.input.CommandReader;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.jspecify.annotations.Nullable;

/** Reads commands, answers each one and ends with a final status and an exit code. */
@RequiredArgsConstructor
public final class PlaytestRunner<S extends Record> {
  public static final int NO_FINDINGS = 0;
  public static final int FINDINGS = 1;
  public static final int INTERNAL_ERROR = 2;

  private static final Logger LOG = System.getLogger(PlaytestRunner.class.getName());
  private static final String RESULT_FILE = "result.json";
  private static final String TRACE_FILE = "crash.txt";
  private static final int FIRST_COMMAND = 1;

  /** New findings beyond these are only counted in an answer; the final one lists all. */
  private static final int MAX_FINDINGS_PER_ANSWER = 10;

  private final Game<S> game;
  private final int maxCommands;
  private final ReportFolder report;

  private final CommandReader reader = new CommandReader();
  private int commandCount;
  private int rejected;

  /** The first rejected command or crash, which alone tells a sweep that a run failed. */
  @Getter(AccessLevel.PACKAGE)
  private @Nullable Problem firstProblem;

  // whatever the game throws is what the tester is looking for
  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  int run(BufferedReader commands, PrintWriter answers) throws IOException {
    String end;
    int exitCode;
    try {
      end = play(commands, answers);
      exitCode = game.findings().hasDefect() ? FINDINGS : NO_FINDINGS;
    } catch (RuntimeException | AssertionError | StackOverflowError e) {
      LOG.log(Level.ERROR, "Command " + commandCount + " failed", e);
      exitCode = GameFailure.isFromGame(e) ? FINDINGS : INTERNAL_ERROR;
      end = exitCode == FINDINGS ? "CRASH" : "INTERNAL_ERROR";
      String failure = Protocol.limit(e.toString());
      if (exitCode == FINDINGS) {
        game.findings().report(GameFailure.observed(e), game.week(), trace(e));
      }
      Problem problem =
          new Problem(exitCode == FINDINGS ? "Game crashed" : "Tester failed", failure);
      write(answers, null, null, problem, null);
    }
    report.getSummary().findings(game.findings().all());
    String json = Protocol.JSON.writeValueAsString(finalAnswer(end));
    report.write(RESULT_FILE, json + "\n");
    answers.println(json);
    answers.flush();
    return exitCode;
  }

  /** Keeps the stack trace of a crash and returns the name of its file, null without a folder. */
  private @Nullable String trace(Throwable failure) throws IOException {
    if (!report.isKept()) {
      return null;
    }
    report.write(TRACE_FILE, Throwables.getStackTraceAsString(failure));
    return TRACE_FILE;
  }

  private FinalAnswer<S> finalAnswer(String end) {
    boolean failed = "CRASH".equals(end) || "INTERNAL_ERROR".equals(end);
    @Nullable S status = failed ? null : game.summary();
    return new FinalAnswer<>(
        Protocol.VERSION,
        end,
        commandCount,
        rejected,
        game.stepsTaken(),
        game.findings().all(),
        report.name(),
        status);
  }

  private String play(BufferedReader commands, PrintWriter answers) throws IOException {
    for (String line = commands.readLine(); line != null; line = commands.readLine()) {
      if (line.isBlank()) {
        continue;
      }
      String end = playLine(line.strip(), answers);
      if (end != null) {
        return end;
      }
    }
    return "END_OF_INPUT";
  }

  /** Carries out the commands of one line and returns why the session ends, or null. */
  private @Nullable String playLine(String line, PrintWriter answers) throws IOException {
    if (commandCount == maxCommands) {
      return "COMMAND_LIMIT";
    }
    report.command(line);
    List<Command<?>> batch;
    try {
      batch = reader.read(line);
    } catch (CommandException e) {
      commandCount++;
      reject(e, 0, answers);
      return null;
    }
    return playBatch(batch, answers);
  }

  private @Nullable String playBatch(List<Command<?>> batch, PrintWriter answers)
      throws IOException {
    for (int i = 0; i < batch.size(); i++) {
      Command<?> command = batch.get(i);
      if (command instanceof QuitCommand) {
        return "QUIT";
      }
      if (commandCount == maxCommands) {
        return "COMMAND_LIMIT";
      }
      commandCount++;
      boolean accepted = answer(command, batch.size() - i - 1, answers);
      if (game.isStepLimitReached()) {
        return "STEP_LIMIT";
      }
      if (!accepted) {
        break;
      }
    }
    return null;
  }

  private boolean answer(Command<?> command, int following, PrintWriter answers)
      throws IOException {
    try {
      write(answers, version(), game.execute(command), null, null);
      return true;
    } catch (CommandException e) {
      reject(e, following, answers);
      return false;
    }
  }

  private void reject(CommandException cause, int following, PrintWriter answers)
      throws IOException {
    rejected++;
    Problem problem =
        new Problem("Command rejected", Protocol.limit(String.valueOf(cause.getMessage())));
    write(answers, version(), null, problem, following > 0 ? following : null);
  }

  /** The first answer of a session names the protocol version. */
  private @Nullable Integer version() {
    return commandCount == FIRST_COMMAND ? Protocol.VERSION : null;
  }

  /** Writes one answer with the new findings and keeps the file of all findings up to date. */
  private void write(
      PrintWriter answers,
      @Nullable Integer protocol,
      @Nullable Record result,
      @Nullable Problem problem,
      @Nullable Integer skipped)
      throws IOException {
    if (firstProblem == null) {
      firstProblem = problem;
    }
    List<Finding> fresh = game.findings().drainNew();
    int shown = Math.min(fresh.size(), MAX_FINDINGS_PER_ANSWER);
    if (!fresh.isEmpty()) {
      report.getSummary().findings(game.findings().all());
    }
    Response response =
        new Response(
            protocol,
            result,
            problem,
            skipped,
            fresh.isEmpty() ? null : fresh.subList(0, shown),
            fresh.size() > shown ? fresh.size() - shown : null);
    answers.println(Protocol.JSON.writeValueAsString(response));
    answers.flush();
  }
}
