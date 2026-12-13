package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import micropolisj.engine.persistence.CityFileFormatException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SaveLoadTest {
  /** The length of a city in the classic layout, without the sections that follow it. */
  private static final int CLASSIC_LENGTH = 27_120;

  @TempDir private Path dir;

  @Test
  void savedCityLoadsIdentically() throws IOException {
    Micropolis original = TestTown.town(5);
    original.getBudget().setCityTax(11);
    TestTown.tick(original, 4000);
    File file = dir.resolve("town.cty").toFile();

    original.save(file);
    Micropolis loaded = new Micropolis(new Random(1));
    loaded.load(file);

    assertThat(Arrays.deepEquals(loaded.getMap(), original.getMap())).isTrue();
    assertThat(loaded.getCityTime()).isEqualTo(original.getCityTime());
    assertThat(loaded.getBudget().getCityTax()).isEqualTo(11);
    assertThat(loaded.getBudget().getTotalFunds()).isEqualTo(original.getBudget().getTotalFunds());
    assertThat(loaded.getOptions().gameLevel()).isEqualTo(original.getOptions().gameLevel());
    assertThat(loaded.getHistory().getRes()).isEqualTo(original.getHistory().getRes());
  }

  @Test
  void aNewlyFoundedCityLoadsAsItWasSaved(@TempDir Path folder) throws IOException {
    Micropolis founded = new Micropolis(new Random(1));
    Path file = folder.resolve("new.cty");
    founded.save(file.toFile());
    Micropolis loaded = new Micropolis(new Random(1));

    loaded.load(file.toFile());

    assertThat(loaded.getEvaluation().getCityScore())
        .isEqualTo(founded.getEvaluation().getCityScore());
  }

  @Test
  void loadedCityKeepsSimulating() throws IOException {
    Micropolis original = TestTown.town(5);
    TestTown.tick(original, 1000);
    File file = dir.resolve("town.cty").toFile();
    original.save(file);

    Micropolis loaded = new Micropolis(new Random(1));
    loaded.load(file);
    int time = loaded.getCityTime();
    TestTown.tick(loaded, 2000);

    assertThat(loaded.getCityTime()).isGreaterThan(time);
  }

  @Test
  void truncatedFileIsRejected() throws IOException {
    Path file = dir.resolve("broken.cty");
    Files.write(file, new byte[100]);

    assertThatThrownBy(() -> new Micropolis(new Random(1)).load(file.toFile()))
        .isInstanceOf(CityFileFormatException.class);
  }

  /** The classic layout of a saved town, as the classic editions write it, padded to a size. */
  private File savedTownPaddedTo(int size) throws IOException {
    File file = dir.resolve("padded.cty").toFile();
    TestTown.town(5).save(file);
    byte[] city = Files.readAllBytes(file.toPath());
    byte[] padded = new byte[size];
    System.arraycopy(city, 0, padded, size >= 27_248 ? 128 : 0, CLASSIC_LENGTH);
    Files.write(file.toPath(), padded);
    return file;
  }

  @ParameterizedTest
  @ValueSource(ints = {27_121, 27_265, 99_120})
  void fileOfAForeignSizeIsRejected(int size) throws IOException {
    File file = savedTownPaddedTo(size);

    assertThatThrownBy(() -> new Micropolis(new Random(1)).load(file))
        .isInstanceOf(CityFileFormatException.class);
  }

  @ParameterizedTest
  @ValueSource(ints = {27_248, 27_264})
  void classicFileWithHeaderAndPaddingLoads(int size) throws IOException {
    File file = savedTownPaddedTo(size);

    assertThatCode(() -> new Micropolis(new Random(1)).load(file)).doesNotThrowAnyException();
  }

  @Test
  void missingFileIsRejected() {
    File missing = dir.resolve("missing.cty").toFile();

    assertThatThrownBy(() -> new Micropolis(new Random(1)).load(missing))
        .isInstanceOf(IOException.class);
  }
}
