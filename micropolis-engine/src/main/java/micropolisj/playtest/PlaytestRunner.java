package micropolisj.playtest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/** Reads commands, answers each one and ends with a final status and an exit code. */
@RequiredArgsConstructor
final class PlaytestRunner<S extends Record> {
  static final int NO_FINDINGS = 0;
  static final int FINDINGS = 1;
  static final int INTERNAL_ERROR = 2;

  private static final Logger LOG = System.getLogger(PlaytestRunner.class.getName());
  private static final int FIRST_COMMAND = 1;
  private static final String GAME_PACKAGE = "micropolisj.engine.";

  /** New findings beyond these are only counted in an answer; the final one lists all. */
  private static final int MAX_FINDINGS_PER_ANSWER = 10;

  private final Game<S> game;
  private final int maxCommands;
  private final ReportFolder report;

  private final CommandReader reader = new CommandReader();
  private int commandCount;
  private int rejected;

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
      exitCode = isFromGame(e) ? FINDINGS : INTERNAL_ERROR;
      end = exitCode == FINDINGS ? "CRASH" : "INTERNAL_ERROR";
      String failure = Protocol.limit(e.toString());
      if (exitCode == FINDINGS) {
        game.findings().report(crash(e), game.week(), report.trace(e));
      }
      Problem problem =
          new Problem(exitCode == FINDINGS ? "Game crashed" : "Tester failed", failure);
      write(answers, null, null, problem, null);
    }
    report.findings(Protocol.JSON.writeValueAsString(game.findings().all()));
    String json = Protocol.JSON.writeValueAsString(finalAnswer(end));
    report.result(json);
    answers.println(json);
    answers.flush();
    return exitCode;
  }

  /** A crash is placed where the game code threw it. */
  private static Observation crash(Throwable failure) {
    String place =
        Arrays.stream(failure.getStackTrace())
            .filter(PlaytestRunner::isGameCode)
            .findFirst()
            .map(frame -> frame.getClassName() + "#" + frame.getMethodName())
            .orElse("");
    return new Observation(
        Check.EXCEPTION, failure.getClass().getSimpleName(), place, null, null, failure.toString());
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
    List<Finding> fresh = game.findings().drainNew();
    int shown = Math.min(fresh.size(), MAX_FINDINGS_PER_ANSWER);
    if (!fresh.isEmpty()) {
      report.findings(Protocol.JSON.writeValueAsString(game.findings().all()));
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

  private static boolean isFromGame(Throwable failure) {
    return Arrays.stream(failure.getStackTrace()).anyMatch(PlaytestRunner::isGameCode);
  }

  private static boolean isGameCode(StackTraceElement frame) {
    return frame.getClassName().startsWith(GAME_PACKAGE);
  }
}
