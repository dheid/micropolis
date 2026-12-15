package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PlaytestTest {

  private static final String SHORT_GAME =
      "{\"command\":\"new\",\"seed\":1}\n{\"command\":\"step\",\"steps\":10,\"stops\":[]}\n";

  private final ByteArrayOutputStream out = new ByteArrayOutputStream();

  private int run(String commands, String... args) {
    return Playtest.run(
        args,
        new ByteArrayInputStream(commands.getBytes(UTF_8)),
        new PrintStream(out, true, UTF_8));
  }

  @Test
  void playsCommandsFromTheInput() {
    assertThat(run(SHORT_GAME)).isZero();
  }

  @Test
  void takesLimitsFromOutside() {
    run(SHORT_GAME, "--max-steps", "5", "--max-commands", "3");

    assertThat(out.toString(UTF_8))
        .contains("\"stoppedBy\":\"STEP_LIMIT\"", "\"end\":\"STEP_LIMIT\"");
  }

  private String output() {
    return out.toString(UTF_8);
  }

  @Test
  void theFirstAnswerNamesTheProtocolVersion() {
    run("{\"command\":\"status\"}\n{\"command\":\"status\"}\n");

    assertThat(output().lines().findFirst().orElseThrow()).startsWith("{\"protocol\":4,");
  }

  @Test
  void runsSeveralCommandsOfOneLine() {
    run("[{\"command\":\"new\",\"seed\":1},{\"command\":\"budget\"},{\"command\":\"status\"}]\n");

    assertThat(output()).contains("\"commands\":3");
  }

  @Test
  void aRejectedCommandSkipsTheRestOfItsLine() {
    run(
        "[{\"command\":\"new\",\"seed\":1},{\"command\":\"tax\",\"percent\":99},{\"command\":\"status\"}]\n");

    assertThat(output()).contains("\"skipped\":1", "\"steps\":0");
  }

  @Test
  void endsWithAMachineReadableAnswer() {
    run(SHORT_GAME);

    assertThat(output().lines().reduce((first, second) -> second).orElseThrow())
        .startsWith(
            "{\"protocol\":4,\"end\":\"END_OF_INPUT\",\"commands\":2,\"rejected\":0,"
                + "\"steps\":10,\"findings\":[],\"status\":{\"date\":");
  }

  @Test
  void theReferencePlaytestStaysWithinItsTokenBudget() throws IOException {
    try (InputStream script = getClass().getResourceAsStream("reference-playtest.jsonl")) {
      run(new String(script.readAllBytes(), UTF_8));
    }

    assertThat(output()).hasSizeLessThan(10_000).contains("\"date\":\"1920-01\"", "\"rejected\":0");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "--bogus 1",
        "--script /no/such/file",
        "--script",
        "--max-steps",
        "--max-steps x",
        "--max-commands 0",
        "--replay /no/such/folder",
        "--replay a --report b",
        "--replay a --scenario first-town",
        "--scenario no-such-scenario",
        "--scenario ../first-town"
      })
  void rejectsUnknownOptions(String options) {
    assertThat(run("", options.split(" "))).isEqualTo(2);
  }
}
