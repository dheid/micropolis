package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Script mode and the report folder of a playtest session. */
class PlaytestFilesTest {

  private static final String SHORT_GAME =
      "{\"command\":\"new\",\"seed\":1}\n{\"command\":\"step\",\"steps\":10}\n";

  private final ByteArrayOutputStream out = new ByteArrayOutputStream();

  private int run(String commands, String... args) {
    return Playtest.run(
        args,
        new ByteArrayInputStream(commands.getBytes(UTF_8)),
        new PrintStream(out, true, UTF_8));
  }

  private String output() {
    return out.toString(UTF_8);
  }

  @Test
  void runsAScriptFile(@TempDir Path folder) throws IOException {
    Path script = Files.writeString(folder.resolve("script.txt"), SHORT_GAME);

    run("", "--script", script.toString());

    assertThat(output()).contains("\"commands\":2");
  }

  @Test
  void aScriptGivesTheSameAnswersAsTheInput(@TempDir Path folder) throws IOException {
    String commands =
        "{\"command\":\"new\",\"seed\":1}\n{\"command\":\"step\",\"steps\":100}\n{\"command\":\"status\",\"full\":true}\n";
    Path script = Files.writeString(folder.resolve("script.txt"), commands);
    run(commands);
    String typed = output();
    out.reset();

    run("", "--script", script.toString());

    assertThat(output()).isEqualTo(typed);
  }

  @Test
  void rejectsAMapCheckIntervalThatIsNotPositive() {
    int exitCode = run(SHORT_GAME, "--map-check-interval", "0");

    assertThat(exitCode).isEqualTo(2);
  }

  @Test
  void keepsTheCommandsInTheReportFolder(@TempDir Path folder) {
    Path report = folder.resolve("report");

    run(SHORT_GAME, "--report", report.toString());

    assertThat(report.resolve("commands.jsonl")).hasContent(SHORT_GAME.strip());
  }

  @Test
  void keepsTheFinalAnswerInTheReportFolder(@TempDir Path folder) {
    run("{\"command\":\"new\",\"seed\":1}\n", "--report", folder.toString());

    assertThat(folder.resolve("result.json")).content().contains("\"end\":\"END_OF_INPUT\"");
  }
}
