package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static micropolisj.gameplay.persistence.SectionedCity.section;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import micropolisj.gameplay.statistics.ChronicleContent;
import micropolisj.gameplay.statistics.ChronicleEntry;
import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

/** A whole city file with tiles of the modern mode. */
class ExtendedTilesFileTest {

  private static final ChronicleContent CHRONICLE =
      new ChronicleContent(
          List.of(new ChronicleEntry(ChronicleEvent.FOUNDED, 0)), Set.of(), /* inDeficit= */ false);

  private static byte[] saved(char[]... map) {
    return CityFile.toBytes(
        ExampleCity.VALUES.withChronicle(CHRONICLE), new History(), map, (x, y) -> false);
  }

  private static char[][] mapWithModernTiles(int count) {
    char[][] map = new char[HEIGHT][WIDTH];
    IntStream.range(0, count).forEach(x -> map[0][x] = 1024);
    return map;
  }

  private static int placeOf(byte[] file, String text) {
    return new String(file, ISO_8859_1).indexOf(text);
  }

  @Test
  void keepsTheChronicleAsTheLastSection() {
    byte[] file = saved(mapWithModernTiles(1));

    assertThat(placeOf(file, "XTIL")).isBetween(1, placeOf(file, "CHRN"));
  }

  @Test
  void neverMakesAFileThatOlderReleasesTakeForOneWithAHeader() {
    assertThat(IntStream.rangeClosed(0, WIDTH))
        .map(count -> saved(mapWithModernTiles(count)).length)
        .noneMatch(length -> length >= 27_248 && length <= 27_264);
  }

  @Test
  void restoresTheNumberOfAKnownTileFromTheSections() throws IOException {
    // one entry: the first cell and the number 1024
    byte[] entries =
        ByteBuffer.allocate(8).putInt(1).putShort((short) 0).putShort((short) 1024).array();
    byte[] section = section("XTIL", entries.length, entries);
    ByteBuffer file =
        ByteBuffer.allocate(10 + section.length)
            .put("SECTIONS".getBytes(StandardCharsets.US_ASCII))
            .putShort((short) 1)
            .put(section);
    char[][] map = new char[HEIGHT][WIDTH];

    CityFileSections.read(
        new DataInputStream(new ByteArrayInputStream(file.array())),
        ExampleCity.VALUES,
        new History(),
        map,
        number -> number == 1024);

    assertThat(map[0][0]).isEqualTo((char) 1024);
  }
}
