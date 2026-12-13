package micropolisj.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Path;
import micropolisj.playtest.check.Check;
import micropolisj.playtest.check.Observation;
import micropolisj.playtest.command.BudgetCommand;
import micropolisj.playtest.report.ReportFolder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// one test per behavior; the commands read best written out
@SuppressWarnings({"PMD.TooManyMethods"})
class PlaytestRunnerTest {

  private static final String BUDGET = "{\"command\":\"budget\"}";
  private static final String REJECTED = "{\"command\":\"query\",\"x\":1,\"y\":1}";
  private static final String ONE_COMMAND = BUDGET + "\n";
  private static final String GAME_CLASS = "micropolisj.engine.Micropolis";

  private static final Observation NEGATIVE_FUNDS =
      Observation.ofCity(Check.FUNDS, "NEGATIVE", "funds -1");

  private final FakeGame game = new FakeGame();
  private final StringWriter answers = new StringWriter();

  private int run(int maxCommands, String commands) throws IOException {
    return run(ReportFolder.open(null), maxCommands, commands);
  }

  private int run(ReportFolder report, int maxCommands, String commands) throws IOException {
    return new PlaytestRunner<>(game, maxCommands, report)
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
    assertThat(run(10, ONE_COMMAND)).isZero();
  }

  @Test
  void answersEveryCommandWithOneJsonLine() throws IOException {
    run(10, ONE_COMMAND + REJECTED + "\n");

    assertThat(answers.toString().lines())
        .containsExactly(
            "{\"protocol\":4,\"result\":{\"command\":\"BudgetCommand\"}}",
            "{\"error\":{\"title\":\"Command rejected\",\"detail\":\"no such command\"}}",
            "{\"protocol\":4,\"end\":\"END_OF_INPUT\",\"commands\":2,\"rejected\":1,"
                + "\"steps\":0,\"findings\":[],\"status\":{\"command\":\"summary\"}}");
  }

  @Test
  void countsTheCommandsSkippedAfterAnError() throws IOException {
    run(10, "[" + REJECTED + "," + BUDGET + "," + BUDGET + "]\n");

    assertThat(answers.toString()).contains("\"skipped\":2");
  }

  @Test
  void carriesOutNothingOfAnUnreadableLine() throws IOException {
    run(10, "[" + BUDGET + ",{\"command\":\"fly\"}]\n");

    assertThat(game.receivedCommands()).isEmpty();
  }

  @Test
  void saysWhatIsWrongWithoutJavaNames() throws IOException {
    run(10, "{\"command\":\"disaster\",\"disaster\":\"RAIN\"}\n");

    assertThat(answers.toString().lines().findFirst().orElseThrow())
        .contains("disaster", "EARTHQUAKE")
        .doesNotContain("micropolisj");
  }

  @Test
  void shortensAnOverlongError() throws IOException {
    game.setFailure(new IllegalStateException("x".repeat(3000)));

    run(10, ONE_COMMAND);

    assertThat(answers.toString().lines().findFirst().orElseThrow()).hasSizeLessThan(700);
  }

  @Test
  void escapesTextInTheFinalAnswer() throws IOException {
    RuntimeException failure = new IllegalStateException("tile \"a\\b\"");
    failure.setStackTrace(thrownBy(GAME_CLASS).getStackTrace());
    game.setFailure(failure);

    run(10, ONE_COMMAND);

    assertThat(answers.toString()).contains("IllegalStateException: tile \\\"a\\\\b\\\"");
  }

  @Test
  void aCrashIsNamedInTheFinalAnswer() throws IOException {
    game.setFailure(thrownBy(GAME_CLASS));

    run(10, ONE_COMMAND);

    assertThat(answers.toString())
        .contains(
            "\"check\":\"EXCEPTION\",\"kind\":\"IllegalStateException\",\"severity\":\"CRASH\"");
  }

  @Test
  void theSameCrashOfAnotherRunHasTheSameFingerprint() throws IOException {
    game.setFailure(thrownBy(GAME_CLASS));
    run(10, ONE_COMMAND);
    String first = game.findings().all().getFirst().fingerprint();
    FakeGame other = new FakeGame();
    other.setFailure(thrownBy(GAME_CLASS));

    new PlaytestRunner<>(other, 10, ReportFolder.open(null))
        .run(
            new BufferedReader(new StringReader(BUDGET + "\n" + BUDGET)), new PrintWriter(answers));

    assertThat(other.findings().all().getFirst().fingerprint()).isEqualTo(first);
  }

  @Test
  void keepsTheStackTraceOfACrashInAFile(@TempDir Path folder) throws IOException {
    game.setFailure(thrownBy(GAME_CLASS));

    run(ReportFolder.open(folder), 10, ONE_COMMAND);

    assertThat(folder.resolve("crash.txt")).content().contains("IllegalStateException", "X.java:1");
  }

  @Test
  void writesAllFindingsIntoTheReportFolder(@TempDir Path folder) throws IOException {
    game.setObservation(NEGATIVE_FUNDS);

    run(ReportFolder.open(folder), 10, ONE_COMMAND + ONE_COMMAND);

    assertThat(folder.resolve("findings.json"))
        .content()
        .contains("\"id\":\"F1\"", "\"week\":3", "\"count\":2", "\"fingerprint\":");
  }

  @Test
  void namesANewFindingInTheNextAnswerOnly() throws IOException {
    game.setObservation(NEGATIVE_FUNDS);

    run(10, ONE_COMMAND + ONE_COMMAND);

    assertThat(answers.toString().lines().limit(2))
        .extracting(line -> line.contains("\"findings\":["))
        .containsExactly(true, false);
  }

  @Test
  void aBrokenInvariantIsAFinding() throws IOException {
    game.setObservation(NEGATIVE_FUNDS);

    assertThat(run(10, ONE_COMMAND)).isEqualTo(1);
  }

  @Test
  void anAnomalyAloneIsNoFailure() throws IOException {
    game.setObservation(Observation.ofCity(Check.SLOW_STEP, "SLOW_STEP", "900 ms"));

    assertThat(run(10, ONE_COMMAND)).isZero();
  }

  @Test
  void skipsBlankLines() throws IOException {
    run(10, "\n  \n " + BUDGET + " \n");

    assertThat(game.receivedCommands()).containsExactly(new BudgetCommand());
  }

  @Test
  void stopsAtQuit() throws IOException {
    run(10, "{\"command\":\"quit\"}\n" + ONE_COMMAND);

    assertThat(game.receivedCommands()).isEmpty();
  }

  @Test
  void stopsAtTheCommandLimit() throws IOException {
    run(1, ONE_COMMAND + ONE_COMMAND);

    assertThat(answers.toString()).contains("\"end\":\"COMMAND_LIMIT\",\"commands\":1");
  }

  @Test
  void stopsAtTheStepLimit() throws IOException {
    game.setStepLimitReached(true);

    run(10, ONE_COMMAND + ONE_COMMAND);

    assertThat(answers.toString()).contains("\"end\":\"STEP_LIMIT\",\"commands\":1");
  }

  @Test
  void aCrashOfTheGameIsAFinding() throws IOException {
    game.setFailure(thrownBy(GAME_CLASS));

    assertThat(run(10, ONE_COMMAND)).isEqualTo(1);
  }

  @Test
  void aCrashEndsTheSession() throws IOException {
    game.setFailure(thrownBy(GAME_CLASS));

    run(10, ONE_COMMAND + ONE_COMMAND);

    assertThat(game.receivedCommands()).containsExactly(new BudgetCommand());
  }

  @Test
  void aCrashOfTheTesterIsAnInternalError() throws IOException {
    game.setFailure(thrownBy("micropolisj.playtest.PlaytestSession"));

    assertThat(run(10, ONE_COMMAND)).isEqualTo(2);
  }
}
