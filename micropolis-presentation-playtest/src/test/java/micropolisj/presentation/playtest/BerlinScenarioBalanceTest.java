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

/** The Berlin scenario is a task: doing nothing loses it, a plain plan of reunification wins it. */
class BerlinScenarioBalanceTest {

  private static final Path SCRIPTS = Path.of("src/test/resources/berlin");

  /** The last answer of the session that plays the script. */
  private static String play(String script) throws IOException {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Playtest.run(
        new String[0],
        new ByteArrayInputStream(Files.readString(SCRIPTS.resolve(script)).getBytes(UTF_8)),
        new PrintStream(out, true, UTF_8));
    return out.toString(UTF_8).lines().reduce("", (first, second) -> second);
  }

  @Test
  void doingNothingLoses() throws IOException {
    assertThat(play("balance-idle.jsonl")).contains("\"verdict\":\"lost\"");
  }

  @Test
  void reunitingTheCityWins() throws IOException {
    assertThat(play("balance-reunite.jsonl")).contains("\"verdict\":\"won\"", "\"rejected\":0,");
  }
}
