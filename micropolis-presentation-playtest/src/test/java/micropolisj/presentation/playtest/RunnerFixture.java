package micropolisj.presentation.playtest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.presentation.playtest.check.Check;
import micropolisj.presentation.playtest.check.Observation;
import micropolisj.presentation.playtest.report.ReportFolder;

/** Runs commands against a fake game and keeps what the runner answered. */
final class RunnerFixture {
  static final String BUDGET = "{\"command\":\"budget\"}";
  static final String ONE_COMMAND = BUDGET + "\n";
  static final String GAME_CLASS = "micropolisj.gameplay.City";

  static final Observation NEGATIVE_FUNDS = Observation.ofCity(Check.FUNDS, "NEGATIVE", "funds -1");

  @Getter(AccessLevel.PACKAGE)
  private final FakeGame game = new FakeGame();

  private final StringWriter answers = new StringWriter();

  String output() {
    return answers.toString();
  }

  int run(int maxCommands, String commands) throws IOException {
    return run(maxCommands, commands, ReportFolder.open(null));
  }

  int run(int maxCommands, String commands, ReportFolder report) throws IOException {
    return new PlaytestRunner<>(game, maxCommands, report)
        .run(new BufferedReader(new StringReader(commands)), new PrintWriter(answers));
  }

  static RuntimeException thrownBy(String className) {
    RuntimeException failure = new IllegalStateException("boom");
    failure.setStackTrace(
        new StackTraceElement[] {new StackTraceElement(className, "run", "X.java", 1)});
    return failure;
  }
}
