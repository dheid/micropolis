package micropolisj.playtest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;

/** Reads commands, answers each one and ends with a final status and an exit code. */
@RequiredArgsConstructor
final class PlaytestRunner {
  static final int NO_FINDINGS = 0;
  static final int FINDINGS = 1;
  static final int INTERNAL_ERROR = 2;

  private static final Logger LOG = System.getLogger(PlaytestRunner.class.getName());
  private static final String QUIT = "quit";
  private static final String GAME_PACKAGE = "micropolisj.engine.";

  private final Game game;
  private final int maxCommands;
  private int commandCount;
  private int rejected;

  // whatever the game throws is what the tester is looking for
  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  int run(BufferedReader commands, PrintWriter answers) throws IOException {
    String reason;
    int exitCode = NO_FINDINGS;
    try {
      reason = play(commands, answers);
    } catch (RuntimeException | AssertionError | StackOverflowError e) {
      LOG.log(Level.ERROR, "Command " + commandCount + " failed", e);
      exitCode = isFromGame(e) ? FINDINGS : INTERNAL_ERROR;
      reason = exitCode == FINDINGS ? "crash" : "internal-error";
      answers.println((exitCode == FINDINGS ? "finding crash " : "internal error ") + e);
    }
    answers.println(
        "end reason="
            + reason
            + " commands="
            + commandCount
            + " rejected="
            + rejected
            + " findings="
            + (exitCode == FINDINGS ? 1 : 0)
            + " "
            + (exitCode == NO_FINDINGS ? game.summary() : ""));
    answers.flush();
    return exitCode;
  }

  private String play(BufferedReader commands, PrintWriter answers) throws IOException {
    for (String line = commands.readLine(); line != null; line = commands.readLine()) {
      String command = line.strip();
      if (command.isEmpty() || command.startsWith("#")) {
        continue;
      }
      if (QUIT.equals(command)) {
        return QUIT;
      }
      if (commandCount == maxCommands) {
        return "max-commands";
      }
      commandCount++;
      answer(command, answers);
      if (game.isStepLimitReached()) {
        return "max-steps";
      }
    }
    return "eof";
  }

  private void answer(String command, PrintWriter answers) {
    try {
      answers.println(game.execute(command));
    } catch (CommandException e) {
      rejected++;
      answers.println("error " + e.getMessage());
    }
    answers.flush();
  }

  private static boolean isFromGame(Throwable failure) {
    return Arrays.stream(failure.getStackTrace())
        .anyMatch(frame -> frame.getClassName().startsWith(GAME_PACKAGE));
  }
}
