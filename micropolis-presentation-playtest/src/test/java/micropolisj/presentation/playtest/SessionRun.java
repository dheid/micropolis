package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.presentation.playtest.protocol.Protocol;

/** Runs the program in a folder of a test and keeps what it answered. */
@RequiredArgsConstructor
public final class SessionRun {

  /** The center of an empty residential zone. */
  private static final char EMPTY_ZONE = 244;

  private static final String REPORT_OPTION = "--report";

  private final Path folder;
  private final ByteArrayOutputStream out = new ByteArrayOutputStream();

  int run(String commands, String... args) {
    out.reset();
    return Playtest.run(
        args,
        new ByteArrayInputStream(commands.getBytes(UTF_8)),
        new PrintStream(out, true, UTF_8));
  }

  /** The answers of the last run. */
  String output() {
    return out.toString(UTF_8);
  }

  public Path report() {
    return folder.resolve("report");
  }

  /** Plays the commands and keeps the report. */
  int record(String commands) {
    return run(commands, REPORT_OPTION, report().toString());
  }

  /** Founds a city, loads one with a defect and keeps the report. */
  public int recordBroken() throws IOException {
    String load = "{\"command\":\"load\",\"seed\":1,\"file\":" + quoted(brokenCity()) + "}\n";
    return record("{\"command\":\"new\",\"seed\":1}\n" + load);
  }

  public int replay() {
    return run("", "--replay", report().toString());
  }

  /** The path as a JSON string, which needs the backslashes of Windows escaped. */
  static String quoted(Path path) {
    return Protocol.JSON.writeValueAsString(path.toString());
  }

  /** A city with two zone centers side by side, so that their buildings overlap. */
  private Path brokenCity() throws IOException {
    City city = BrokenCities.empty();
    city.getCityMap().setTile(5, 5, EMPTY_ZONE);
    city.getCityMap().setTile(6, 5, EMPTY_ZONE);
    Path file = folder.resolve("broken.cty");
    AtomicFile.write(file, city.getStorage()::save);
    return file;
  }
}
