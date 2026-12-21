package micropolisj.gameplay;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.setting.GameMode;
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
    AtomicFile.write(file, TownFixture.town(5).getStorage()::save);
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

    assertThatThrownBy(() ->
            new City(new Random(1))
                .getStorage()
                .open(new ByteArrayInputStream(Files.readAllBytes(file))))
        .isInstanceOf(CityFileFormatException.class);
  }

  @ParameterizedTest
  @ValueSource(ints = {CLASSIC_LENGTH, 27_248, 27_264})
  void classicFileLoadsTheCityItHolds(int size) throws IOException {
    Path file = savedTownPaddedTo(size);
    City loaded = new City(new Random(1));

    loaded.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));

    assertThat(classicLayout(loaded)).isEqualTo(classicLayout(TownFixture.town(5)));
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
    City loaded = new City(new Random(1));

    loaded.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));

    assertThat(classicLayout(loaded)).isEqualTo(earlier);
  }

  @Test
  void fileOfAnEarlierReleaseKeepsTheClassicRules() throws IOException {
    City loaded = new City(new Random(1));

    loaded.getStorage().open(new ByteArrayInputStream(earlierReleaseCity()));

    assertThat(loaded.getSettings().getOptions().rules()).isEmpty();
  }

  @Test
  void fileOfAnEarlierReleaseLoadsAsModern() throws IOException {
    City loaded = new City(new Random(1));

    loaded.getStorage().open(new ByteArrayInputStream(earlierReleaseCity()));

    assertThat(loaded.getSettings().getOptions().mode()).isEqualTo(GameMode.MODERN);
  }

  /** The saved city without the sections that follow the classic layout. */
  private static byte[] classicLayout(City city) {
    byte[] bytes = city.getStorage().toBytes();
    int header = bytes.length == 27_248 ? 128 : 0;
    return Arrays.copyOfRange(bytes, header, header + CLASSIC_LENGTH);
  }
}
