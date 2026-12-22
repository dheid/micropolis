package micropolisj.presentation.playtest;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import micropolisj.gameplay.City;

/** Builds the cities of Berlin from their scripts and opens city files (docs/BERLIN.md). */
final class BerlinCityFiles {

  /** The names of the city files that the scripts save. */
  static final String CITY_OF_1990 = "berlin.cty";

  static final String CITY_OF_2000 = "berlin-2000.cty";

  private static final Path SCRIPTS = Path.of("src/test/resources/berlin");

  /** In the order they are played, each going on with the city of the one before. */
  private static final List<String> BUILDING_SCRIPTS =
      List.of(
          "1990-network.jsonl",
          "1990-west.jsonl",
          "1990-east.jsonl",
          "1990-grow.jsonl",
          "2000-reunified.jsonl");

  private BerlinCityFiles() {}

  /** Plays the scripts, saving to the folder instead of where their rebuild command saves. */
  static void build(Path folder) throws IOException {
    StringBuilder commands = new StringBuilder(65_536);
    for (String script : BUILDING_SCRIPTS) {
      commands.append(String.join("\n", Files.readAllLines(SCRIPTS.resolve(script)))).append('\n');
    }
    Playtest.run(
        new String[0],
        new ByteArrayInputStream(savingTo(folder, commands.toString()).getBytes(UTF_8)),
        new PrintStream(new ByteArrayOutputStream(), true, UTF_8));
  }

  private static String savingTo(Path folder, String commands) {
    return commands
        .replace("\"build/" + CITY_OF_1990 + "\"", SessionRun.quoted(folder.resolve(CITY_OF_1990)))
        .replace("\"build/" + CITY_OF_2000 + "\"", SessionRun.quoted(folder.resolve(CITY_OF_2000)));
  }

  /** The city that the scripts saved to the folder under the name. */
  static City built(Path folder, String name) throws IOException {
    return open(Files.newInputStream(folder.resolve(name)));
  }

  /** The city that ships with the game at the given resource path. */
  static City shipped(String resource) throws IOException {
    return open(BerlinCityFiles.class.getResourceAsStream(resource));
  }

  static List<Integer> tiles(City city) {
    return IntStream.range(0, city.getCityMap().getHeight())
        .flatMap(y ->
            IntStream.range(0, city.getCityMap().getWidth())
                .map(x -> city.getCityMap().getTile(x, y)))
        .boxed()
        .toList();
  }

  private static City open(InputStream file) throws IOException {
    City city = new City(new Random(1));
    try (InputStream source = checkNotNull(file, "The city file is missing")) {
      city.getStorage().open(source);
    }
    return city;
  }
}
