package micropolisj.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;

// one test per behavior; the commands read best written out
@SuppressWarnings({"PMD.TooManyMethods"})
class PlaytestRunnerTest {

  private final FakeGame game = new FakeGame();
  private final StringWriter answers = new StringWriter();

  private int run(int maxCommands, String commands) throws IOException {
    return new PlaytestRunner(game, maxCommands)
        .run(new BufferedReader(new StringReader(commands)), new PrintWriter(answers));
  }

  private static RuntimeException thrownBy(String className) {
    RuntimeException failure = new IllegalStateException("boom");
    failure.setStackTrace(
        new StackTraceElement[] {new StackTraceElement(className, "run", "X.java", 1)});
    return failure;
  }

  @Test
  void endsCleanlyAtTheEndOfTheInput() throws IOException {
    assertThat(run(10, "a\n")).isZero();
  }

  @Test
  void reportsAFinalStatus() throws IOException {
    run(10, "a\nbad\n");

    assertThat(answers.toString().lines())
        .containsExactly(
            "ok a",
            "error no such command",
            "end reason=eof commands=2 rejected=1 findings=0 summary");
  }

  @Test
  void skipsBlankLinesAndComments() throws IOException {
    run(10, "\n# note\n a \n");

    assertThat(game.receivedCommands()).containsExactly("a");
  }

  @Test
  void stopsAtQuit() throws IOException {
    run(10, "quit\na\n");

    assertThat(game.receivedCommands()).isEmpty();
  }

  @Test
  void stopsAtTheCommandLimit() throws IOException {
    run(1, "a\nb\n");

    assertThat(answers.toString()).contains("reason=max-commands commands=1");
  }

  @Test
  void stopsAtTheStepLimit() throws IOException {
    game.setStepLimitReached(true);

    run(10, "a\nb\n");

    assertThat(answers.toString()).contains("reason=max-steps commands=1");
  }

  @Test
  void aCrashOfTheGameIsAFinding() throws IOException {
    game.setFailure(thrownBy("micropolisj.engine.Micropolis"));

    assertThat(run(10, "a\n")).isEqualTo(1);
  }

  @Test
  void aCrashEndsTheSession() throws IOException {
    game.setFailure(thrownBy("micropolisj.engine.Micropolis"));

    run(10, "a\nb\n");

    assertThat(game.receivedCommands()).containsExactly("a");
  }

  @Test
  void aCrashOfTheTesterIsAnInternalError() throws IOException {
    game.setFailure(thrownBy("micropolisj.playtest.PlaytestSession"));

    assertThat(run(10, "a\n")).isEqualTo(2);
  }
}
