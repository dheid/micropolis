package micropolisj.playtest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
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

  private final Game<S> game;
  private final int maxCommands;
  private final ReportFolder report;

  private final List<String> findings = new ArrayList<>();
  private final CommandReader reader = new CommandReader();
  private int commandCount;
  private int rejected;

  // whatever the game throws is what the tester is looking for
  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  int run(BufferedReader commands, PrintWriter answers) throws IOException {
    String end;
    int exitCode = NO_FINDINGS;
    try {
      end = play(commands, answers);
    } catch (RuntimeException | AssertionError | StackOverflowError e) {
      LOG.log(Level.ERROR, "Command " + commandCount + " failed", e);
      exitCode = isFromGame(e) ? FINDINGS : INTERNAL_ERROR;
      end = exitCode == FINDINGS ? "CRASH" : "INTERNAL_ERROR";
      String failure = Protocol.limit(e.toString());
      if (exitCode == FINDINGS) {
        findings.add("crash " + failure);
      }
      Problem problem =
          new Problem(exitCode == FINDINGS ? "Game crashed" : "Tester failed", failure);
      write(answers, new Response(null, null, problem, null));
    }
    String json = Protocol.JSON.writeValueAsString(finalAnswer(end, exitCode));
    report.result(json);
    answers.println(json);
    answers.flush();
    return exitCode;
  }

  private FinalAnswer<S> finalAnswer(String end, int exitCode) {
    @Nullable S status = exitCode == NO_FINDINGS ? game.summary() : null;
    return new FinalAnswer<>(
        Protocol.VERSION,
        end,
        commandCount,
        rejected,
        game.stepsTaken(),
        List.copyOf(findings),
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

  private @Nullable String playBatch(List<Command<?>> batch, PrintWriter answers) {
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

  private boolean answer(Command<?> command, int following, PrintWriter answers) {
    try {
      write(answers, new Response(version(), game.execute(command), null, null));
      return true;
    } catch (CommandException e) {
      reject(e, following, answers);
      return false;
    }
  }

  private void reject(CommandException cause, int following, PrintWriter answers) {
    rejected++;
    Problem problem =
        new Problem("Command rejected", Protocol.limit(String.valueOf(cause.getMessage())));
    write(answers, new Response(version(), null, problem, following > 0 ? following : null));
  }

  /** The first answer of a session names the protocol version. */
  private @Nullable Integer version() {
    return commandCount == FIRST_COMMAND ? Protocol.VERSION : null;
  }

  private static void write(PrintWriter answers, Response response) {
    answers.println(Protocol.JSON.writeValueAsString(response));
    answers.flush();
  }

  private static boolean isFromGame(Throwable failure) {
    return Arrays.stream(failure.getStackTrace())
        .anyMatch(frame -> frame.getClassName().startsWith(GAME_PACKAGE));
  }
}
