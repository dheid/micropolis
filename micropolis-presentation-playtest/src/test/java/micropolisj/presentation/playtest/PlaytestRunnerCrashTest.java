package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.RunnerFixture.BUDGET;
import static micropolisj.presentation.playtest.RunnerFixture.GAME_CLASS;
import static micropolisj.presentation.playtest.RunnerFixture.ONE_COMMAND;
import static micropolisj.presentation.playtest.RunnerFixture.thrownBy;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Path;
import micropolisj.presentation.playtest.command.BudgetCommand;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** How the runner ends when something throws. */
class PlaytestRunnerCrashTest {

  private final RunnerFixture runner = new RunnerFixture();

  @Test
  void escapesTextInTheFinalAnswer() throws IOException {
    RuntimeException failure = new IllegalStateException("tile \"a\\b\"");
    failure.setStackTrace(thrownBy(GAME_CLASS).getStackTrace());
    runner.getGame().setFailure(failure);

    runner.run(10, ONE_COMMAND);

    assertThat(runner.output()).contains("IllegalStateException: tile \\\"a\\\\b\\\"");
  }

  @Test
  void aCrashIsNamedInTheFinalAnswer() throws IOException {
    runner.getGame().setFailure(thrownBy(GAME_CLASS));

    runner.run(10, ONE_COMMAND);

    assertThat(runner.output())
        .contains(
            "\"check\":\"EXCEPTION\",\"kind\":\"IllegalStateException\",\"severity\":\"CRASH\"");
  }

  @Test
  void theSameCrashOfAnotherRunHasTheSameFingerprint() throws IOException {
    runner.getGame().setFailure(thrownBy(GAME_CLASS));
    runner.run(10, ONE_COMMAND);
    String first = runner.getGame().findings().all().getFirst().fingerprint();
    FakeGame other = new FakeGame();
    other.setFailure(thrownBy(GAME_CLASS));

    new PlaytestRunner<>(other, 10, ReportFolder.open(null))
        .run(
            new BufferedReader(new StringReader(BUDGET + "\n" + BUDGET)),
            new PrintWriter(new StringWriter()));

    assertThat(other.findings().all().getFirst().fingerprint()).isEqualTo(first);
  }

  @Test
  void keepsTheStackTraceOfACrashInAFile(@TempDir Path folder) throws IOException {
    runner.getGame().setFailure(thrownBy(GAME_CLASS));

    runner.run(10, ONE_COMMAND, ReportFolder.open(folder));

    assertThat(folder.resolve("crash.txt")).content().contains("IllegalStateException", "X.java:1");
  }

  @Test
  void aCrashOfTheGameIsAFinding() throws IOException {
    runner.getGame().setFailure(thrownBy(GAME_CLASS));

    assertThat(runner.run(10, ONE_COMMAND)).isEqualTo(1);
  }

  @Test
  void aCrashEndsTheSession() throws IOException {
    runner.getGame().setFailure(thrownBy(GAME_CLASS));

    runner.run(10, ONE_COMMAND + ONE_COMMAND);

    assertThat(runner.getGame().receivedCommands()).containsExactly(new BudgetCommand());
  }

  @Test
  void aCrashOfTheTesterIsAnInternalError() throws IOException {
    runner.getGame().setFailure(thrownBy("micropolisj.presentation.playtest.PlaytestSession"));

    assertThat(runner.run(10, ONE_COMMAND)).isEqualTo(2);
  }
}
