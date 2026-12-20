package micropolisj.presentation.playtest;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The shipped city of the Berlin scenario is the one that its scripts build (docs/BERLIN.md). */
class BerlinScenarioFileTest {

  private static final Path SCRIPTS = Path.of("src/test/resources/berlin");

  private static City shipped;
  private static City built;

  @BeforeAll
  static void buildTheCity(@TempDir Path folder) throws IOException {
    shipped = open(BerlinScenarioFileTest.class.getResourceAsStream("/scenarios/berlin.cty"));
    Path file = folder.resolve("berlin.cty");
    play(script(file));
    built = open(Files.newInputStream(file));
  }

  /** The four scripts, saving to the given file instead of the one of the rebuild command. */
  private static String script(Path file) throws IOException {
    StringBuilder commands = new StringBuilder(65_536);
    for (String name : List.of("network", "west", "east", "grow")) {
      commands.append(
          Files.readAllLines(SCRIPTS.resolve("1990-" + name + ".jsonl")).stream()
              .filter(line -> !line.contains("\"save\""))
              .collect(Collectors.joining("\n", "", "\n")));
    }
    return commands
        .append("{\"command\":\"save\",\"file\":")
        .append(SessionRun.quoted(file))
        .append("}\n")
        .toString();
  }

  private static void play(String commands) {
    Playtest.run(
        new String[0],
        new ByteArrayInputStream(commands.getBytes(UTF_8)),
        new PrintStream(new ByteArrayOutputStream(), true, UTF_8));
  }

  private static City open(InputStream file) throws IOException {
    City city = new City(new Random(1));
    try (InputStream source = checkNotNull(file, "The city file is missing")) {
      city.getStorage().open(source);
    }
    return city;
  }

  private static List<Integer> tiles(City city) {
    return IntStream.range(0, city.getCityMap().getHeight())
        .flatMap(y ->
            IntStream.range(0, city.getCityMap().getWidth())
                .map(x -> city.getCityMap().getTile(x, y)))
        .boxed()
        .toList();
  }

  @Test
  void theShippedMapIsTheOneTheScriptsBuild() {
    assertThat(tiles(shipped)).isEqualTo(tiles(built));
  }

  @Test
  void theCityStartsWithAScoreBelow500() {
    assertThat(shipped.getEvaluation().getCityScore()).isLessThan(500);
  }

  @Test
  void theCityHasTheFundsOfTheScenario() {
    assertThat(shipped.getBudget().getTotalFunds()).isEqualTo(20_000);
  }
}
