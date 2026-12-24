package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The last line of a sweep and the comparison of two scripts. */
class PlaytestSweepSummaryTest {

  private static final String SEEDS = "--seeds";
  private static final String COMPARE = "--compare";
  private static final String FOUND = "{\"command\":\"new\",\"seed\":0}\n";
  private static final String PLAY = "{\"command\":\"step\",\"steps\":50,\"stops\":[]}\n";
  private static final String ROAD =
      "{\"command\":\"tool\",\"tool\":\"ROADS\",\"x\":5,\"y\":50,\"toX\":110,\"toY\":50}\n";
  private static final String ZERO = "{\"min\":0,\"q1\":0,\"median\":0,\"q3\":0,\"max\":0}";

  @TempDir private Path folder;

  private String output(String commands, String... args) {
    SessionRun session = new SessionRun(folder);
    session.run(commands, args);
    return session.output();
  }

  /** The output of a comparison with a second script. */
  private String compared(String first, String second, String seeds) throws IOException {
    Path script = Files.writeString(folder.resolve("second.jsonl"), second, UTF_8);
    return output(first, SEEDS, seeds, COMPARE, script.toString());
  }

  @Test
  void endsWithTheSummaryAfterTheLinesOfTheSeeds() {
    assertThat(output(FOUND + PLAY, SEEDS, "1-3", "--summary").lines().skip(3))
        .singleElement()
        .asString()
        .startsWith("{\"summary\":{\"funds\":{\"min\":20000,")
        .endsWith("},\"seeds\":3}");
  }

  @Test
  void findsNoDifferenceBetweenAScriptAndItself() throws IOException {
    assertThat(compared(FOUND + PLAY, FOUND + PLAY, "1-2").lines().skip(2))
        .containsExactly(
            "{\"difference\":{\"funds\":ZERO,\"population\":ZERO,\"demand\":{\"residential\":ZERO,\"commercial\":ZERO,\"industrial\":ZERO},\"score\":ZERO,\"unpowered\":ZERO},\"seeds\":2}"
                .replace("ZERO", ZERO));
  }

  /** The road and its upkeep cost a single session with this seed 2087. */
  @Test
  void printsTheDifferenceOfEachSeed() throws IOException {
    assertThat(compared(FOUND + PLAY, FOUND + ROAD + PLAY, "1-1"))
        .startsWith("{\"seed\":1,\"difference\":{\"funds\":-2087,");
  }

  @Test
  void countsNoSeedWhoseSecondScriptFails() throws IOException {
    assertThat(compared(FOUND + PLAY, FOUND + "{\"command\":\"repay\"}\n" + PLAY, "1-2").lines())
        .last()
        .isEqualTo("{\"seeds\":0}");
  }
}
