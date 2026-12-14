package micropolisj.gui.sample;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.IntStream;
import micropolisj.engine.CityStorage;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.TileConstants;
import micropolisj.engine.persistence.MapSanitizer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SampleCityTest {
  /** History and values of the city come before its map (docs/SAVE_FORMAT.md). */
  private static final int MAP_OFFSET = 3120;

  private static final int WIDTH = 120;
  private static final int HEIGHT = 100;

  private static Micropolis open(SampleCity sample) {
    Micropolis city = new Micropolis(new Random(1));
    sample.loadInto(city);
    return city;
  }

  private static int[] tiles(byte[] file) {
    return IntStream.range(0, (file.length - MAP_OFFSET) / 2)
        .map(i ->
            (((file[MAP_OFFSET + 2 * i] & 0xff) << 8) | (file[MAP_OFFSET + 2 * i + 1] & 0xff))
                & TileConstants.LOMASK)
        .toArray();
  }

  private static byte[] shipped(SampleCity sample) throws IOException {
    try (InputStream in = sample.shippedFile()) {
      return in.readAllBytes();
    }
  }

  @Test
  void shipsTheCitiesOfTheOriginalWithoutItsAboutNote() {
    assertThat(SampleCity.values()).hasSize(23);
  }

  @ParameterizedTest
  @EnumSource
  void isAFileOfTheClassicSize(SampleCity sample) throws IOException {
    assertThat(shipped(sample)).hasSize(27_120);
  }

  /** The tiles of the file, without those that no game can have, as loading removes them. */
  private static int[] playable(int... columns) {
    char[][] map = new char[HEIGHT][WIDTH];
    IntStream.range(0, columns.length)
        .forEach(i -> {
          map[i % HEIGHT][i / HEIGHT] = (char) columns[i];
        });
    MapSanitizer.sanitize(map);
    return IntStream.range(0, columns.length).map(i -> map[i % HEIGHT][i / HEIGHT]).toArray();
  }

  @ParameterizedTest
  @EnumSource
  void opensWithTheTilesOfItsFile(SampleCity sample) throws IOException {
    byte[] written = Arrays.copyOf(CityStorage.toBytes(open(sample)), 27_120);

    assertThat(tiles(written)).containsExactly(playable(tiles(shipped(sample))));
  }

  @ParameterizedTest
  @EnumSource
  void canBeSavedAndLoadedAgain(SampleCity sample, @TempDir Path dir) throws IOException {
    Micropolis city = open(sample);
    Path file = dir.resolve("mine.cty");
    CityStorage.save(city, file);
    Micropolis again = new Micropolis(new Random(2));

    CityStorage.open(file, again);

    assertThat(CityStorage.toBytes(again)).isEqualTo(CityStorage.toBytes(city));
  }

  @ParameterizedTest
  @EnumSource
  void simulates(SampleCity sample) {
    Micropolis city = open(sample);
    int before = city.getSimulation().time().getCityTime();

    IntStream.range(0, 2_000).forEach(i -> city.getSimulation().step().animate());

    assertThat(city.getSimulation().time().getCityTime()).isGreaterThan(before);
  }

  @ParameterizedTest
  @EnumSource
  void isDescribed(SampleCity sample) {
    assertThat(sample.description()).isNotBlank();
  }
}
