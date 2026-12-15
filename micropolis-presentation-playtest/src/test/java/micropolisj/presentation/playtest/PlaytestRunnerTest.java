package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.RunnerFixture.BUDGET;
import static micropolisj.presentation.playtest.RunnerFixture.ONE_COMMAND;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import micropolisj.presentation.playtest.command.BudgetCommand;
import org.junit.jupiter.api.Test;

/** How the runner reads commands, answers them and ends. */
class PlaytestRunnerTest {

  private static final String REJECTED = "{\"command\":\"query\",\"x\":1,\"y\":1}";

  private final RunnerFixture runner = new RunnerFixture();

  @Test
  void endsCleanlyAtTheEndOfTheInput() throws IOException {
    assertThat(runner.run(10, ONE_COMMAND)).isZero();
  }

  @Test
  void answersEveryCommandWithOneJsonLine() throws IOException {
    runner.run(10, ONE_COMMAND + REJECTED + "\n");

    assertThat(runner.output().lines())
        .containsExactly(
            "{\"protocol\":4,\"result\":{\"command\":\"BudgetCommand\"}}",
            "{\"error\":{\"title\":\"Command rejected\",\"detail\":\"no such command\"}}",
            "{\"protocol\":4,\"end\":\"END_OF_INPUT\",\"commands\":2,\"rejected\":1,"
                + "\"steps\":0,\"findings\":[],\"status\":{\"command\":\"summary\"}}");
  }

  @Test
  void countsTheCommandsSkippedAfterAnError() throws IOException {
    runner.run(10, "[" + REJECTED + "," + BUDGET + "," + BUDGET + "]\n");

    assertThat(runner.output()).contains("\"skipped\":2");
  }

  @Test
  void carriesOutNothingOfAnUnreadableLine() throws IOException {
    runner.run(10, "[" + BUDGET + ",{\"command\":\"fly\"}]\n");

    assertThat(runner.getGame().receivedCommands()).isEmpty();
  }

  @Test
  void saysWhatIsWrongWithoutJavaNames() throws IOException {
    runner.run(10, "{\"command\":\"disaster\",\"disaster\":\"RAIN\"}\n");

    assertThat(runner.output().lines().findFirst().orElseThrow())
        .contains("disaster", "EARTHQUAKE")
        .doesNotContain("micropolisj");
  }

  @Test
  void shortensAnOverlongError() throws IOException {
    runner.getGame().setFailure(new IllegalStateException("x".repeat(3000)));

    runner.run(10, ONE_COMMAND);

    assertThat(runner.output().lines().findFirst().orElseThrow()).hasSizeLessThan(700);
  }

  @Test
  void skipsBlankLines() throws IOException {
    runner.run(10, "\n  \n " + BUDGET + " \n");

    assertThat(runner.getGame().receivedCommands()).containsExactly(new BudgetCommand());
  }

  @Test
  void stopsAtQuit() throws IOException {
    runner.run(10, "{\"command\":\"quit\"}\n" + ONE_COMMAND);

    assertThat(runner.getGame().receivedCommands()).isEmpty();
  }

  @Test
  void stopsAtTheCommandLimit() throws IOException {
    runner.run(1, ONE_COMMAND + ONE_COMMAND);

    assertThat(runner.output()).contains("\"end\":\"COMMAND_LIMIT\",\"commands\":1");
  }

  @Test
  void stopsAtTheStepLimit() throws IOException {
    runner.getGame().setStepLimitReached(true);

    runner.run(10, ONE_COMMAND + ONE_COMMAND);

    assertThat(runner.output()).contains("\"end\":\"STEP_LIMIT\",\"commands\":1");
  }
}
