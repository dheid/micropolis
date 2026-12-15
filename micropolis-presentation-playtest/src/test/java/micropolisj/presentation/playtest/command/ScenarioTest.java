package micropolisj.presentation.playtest.command;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import micropolisj.presentation.playtest.Playtest;
import micropolisj.presentation.playtest.ReplayedCityFiles;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.check.Inspector;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.report.ReportFolder;
import micropolisj.presentation.playtest.report.SessionRecord;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Every shipped scenario plays without a model, so it cannot silently break. */
class ScenarioTest {

  private static final int CHARACTERS_PER_TOKEN = 4;

  @TempDir private Path folder;

  static Stream<String> names() throws IOException, URISyntaxException {
    Path scenarios = Path.of(Scenario.class.getResource("scenarios").toURI());
    try (Stream<Path> files = Files.list(scenarios)) {
      return files
          .map(file -> String.valueOf(file.getFileName()).replace(".json", ""))
          .sorted()
          .toList()
          .stream();
    }
  }

  /** Plays the scripted moves, with saved cities kept in the folder of the test. */
  private String play(Scenario scenario) throws IOException {
    StringWriter answers = new StringWriter();
    try (BufferedReader commands = new BufferedReader(new StringReader(scenario.commandLines()))) {
      Playtest.play(
          SessionRecord.current(scenario.maxSteps(), scenario.maxCommands()),
          new Inspector(new Findings(), System::nanoTime),
          ReportFolder.none(),
          new ReplayedCityFiles(folder, folder),
          commands,
          new PrintWriter(answers));
    }
    return answers.toString();
  }

  @ParameterizedTest
  @MethodSource("names")
  void playsItsScriptToTheEndWithoutRejectionsOrFindings(String name)
      throws IOException, CommandException {
    String last = play(Scenario.named(name)).lines().reduce((a, b) -> b).orElseThrow();

    assertThat(last).contains("\"end\":\"END_OF_INPUT\"", "\"rejected\":0", "\"findings\":[]");
  }

  @ParameterizedTest
  @MethodSource("names")
  void answersWithinItsTokenBudget(String name) throws IOException, CommandException {
    Scenario scenario = Scenario.named(name);

    assertThat(play(scenario).getBytes(UTF_8))
        .hasSizeLessThan(scenario.tokenBudget() * CHARACTERS_PER_TOKEN);
  }

  @ParameterizedTest
  @MethodSource("names")
  void statesAGoal(String name) throws CommandException {
    assertThat(Scenario.named(name).goal()).isNotBlank();
  }
}
