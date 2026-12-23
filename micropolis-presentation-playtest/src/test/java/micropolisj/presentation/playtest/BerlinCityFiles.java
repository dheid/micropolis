package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Builds the cities of Berlin from their scripts (docs/BERLIN.md). */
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
}
