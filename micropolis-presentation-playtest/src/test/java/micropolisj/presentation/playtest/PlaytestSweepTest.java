package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.LongStream;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PlaytestSweepTest {

  private static final String SEEDS = "--seeds";

  /** A road across the map, which costs more on the maps with more water. */
  private static final String SCRIPT =
      """
      {"command":"new","seed":99}
      {"command":"tool","tool":"ROADS","x":5,"y":50,"toX":110,"toY":50}
      {"command":"step","steps":100}
      """;

  @TempDir private Path folder;

  private static String singleLine(long seed) throws IOException, CommandException {
    PlaytestSession single = new PlaytestSession(1000);
    new PlaytestRunner<>(single, 100, ReportFolder.none())
        .run(
            new BufferedReader(new StringReader(SCRIPT.replace("99", String.valueOf(seed)))),
            new PrintWriter(Writer.nullWriter()));
    return "{\"seed\":"
        + seed
        + ",\"outlook\":"
        + Protocol.JSON.writeValueAsString(single.outlook())
        + "}";
  }

  private String swept(String seeds) {
    SessionRun session = new SessionRun(folder);
    session.run(SCRIPT, SEEDS, seeds);
    return session.output();
  }

  @Test
  void printsOneLinePerSeedLikeASingleSessionWithThatSeed() throws IOException, CommandException {
    assertThat(swept("1-3").lines()).containsExactly(singleLine(1), singleLine(2), singleLine(3));
  }

  @Test
  void printsTheSameInParallelAsOneAfterTheOther() {
    String oneByOne =
        LongStream.rangeClosed(1, 24)
            .mapToObj(seed -> swept(seed + "-" + seed))
            .reduce("", String::concat);

    assertThat(swept("1-24")).isEqualTo(oneByOne);
  }

  @Test
  void readsTheScriptFromAFile() throws IOException {
    Path script = Files.writeString(folder.resolve("script.jsonl"), SCRIPT, UTF_8);
    SessionRun session = new SessionRun(folder);
    session.run("", "--script", script.toString(), SEEDS, "1-2");

    assertThat(session.output()).isEqualTo(swept("1-2"));
  }

  @Test
  void playsTheMovesOfAScenarioWithEachSeed() {
    SessionRun session = new SessionRun(folder);
    session.run("", "--scenario", "first-town", "--max-steps", "5", SEEDS, "1-2");

    assertThat(session.output().lines()).hasSize(2).allMatch(line -> line.contains("outlook"));
  }
}
