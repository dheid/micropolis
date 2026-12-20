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
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import micropolisj.gameplay.City;

/** Builds the cities of Berlin from their scripts and opens city files (docs/BERLIN.md). */
final class BerlinCityFiles {

  private static final Path SCRIPTS = Path.of("src/test/resources/berlin");

  private BerlinCityFiles() {}

  /** Plays the scripts, saving to {@code file} instead of where their rebuild command saves. */
  static City build(Path file, String... scripts) throws IOException {
    StringBuilder commands = new StringBuilder(65_536);
    for (String script : scripts) {
      commands.append(
          Files.readAllLines(SCRIPTS.resolve(script)).stream()
              .filter(line -> !line.contains("\"save\""))
              .collect(Collectors.joining("\n", "", "\n")));
    }
    commands
        .append("{\"command\":\"save\",\"file\":")
        .append(SessionRun.quoted(file))
        .append("}\n");
    Playtest.run(
        new String[0],
        new ByteArrayInputStream(commands.toString().getBytes(UTF_8)),
        new PrintStream(new ByteArrayOutputStream(), true, UTF_8));
    return open(Files.newInputStream(file));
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
