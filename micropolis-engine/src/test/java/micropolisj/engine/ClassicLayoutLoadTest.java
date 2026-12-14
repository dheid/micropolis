package micropolisj.engine;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import micropolisj.engine.persistence.CityFileFormatException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** City files in the classic layout, with and without header. */
class ClassicLayoutLoadTest {
  /** The length of a city in the classic layout, without the sections that follow it. */
  private static final int CLASSIC_LENGTH = 27_120;

  @TempDir private Path dir;

  /** The classic layout of a saved town, as the classic editions write it, padded to a size. */
  private Path savedTownPaddedTo(int size) throws IOException {
    Path file = dir.resolve("padded.cty");
    CityStorage.save(TestTown.town(5), file);
    byte[] city = Files.readAllBytes(file);
    byte[] padded = new byte[size];
    System.arraycopy(city, 0, padded, size >= 27_248 ? 128 : 0, CLASSIC_LENGTH);
    Files.write(file, padded);
    return file;
  }

  @ParameterizedTest
  @ValueSource(ints = {27_121, 27_265, 99_120})
  void fileOfAForeignSizeIsRejected(int size) throws IOException {
    Path file = savedTownPaddedTo(size);

    assertThatThrownBy(() -> CityStorage.open(file, new Micropolis(new Random(1))))
        .isInstanceOf(CityFileFormatException.class);
  }

  @ParameterizedTest
  @ValueSource(ints = {CLASSIC_LENGTH, 27_248, 27_264})
  void classicFileLoadsTheCityItHolds(int size) throws IOException {
    Path file = savedTownPaddedTo(size);
    Micropolis loaded = new Micropolis(new Random(1));

    CityStorage.open(file, loaded);

    assertThat(classicLayout(loaded)).isEqualTo(classicLayout(TestTown.town(5)));
  }

  private byte[] earlierReleaseCity() throws IOException {
    try (InputStream in = getClass().getResourceAsStream("classic-before-version-1.cty")) {
      return checkNotNull(in).readAllBytes();
    }
  }

  /**
   * A city saved by the release before format version 1 (commit 388b04f): a generated map with a
   * powered town, simulated for 6,000 steps. Loading and saving it must give back the same bytes.
   */
  @Test
  void fileOfAnEarlierReleaseLoadsUnchanged() throws IOException {
    byte[] earlier = earlierReleaseCity();
    Path file = Files.write(dir.resolve("earlier.cty"), earlier);
    Micropolis loaded = new Micropolis(new Random(1));

    CityStorage.open(file, loaded);

    assertThat(classicLayout(loaded)).isEqualTo(earlier);
  }

  /** The saved city without the sections that follow the classic layout. */
  private static byte[] classicLayout(Micropolis city) {
    byte[] bytes = CityStorage.toBytes(city);
    int header = bytes.length == 27_248 ? 128 : 0;
    return Arrays.copyOfRange(bytes, header, header + CLASSIC_LENGTH);
  }
}
