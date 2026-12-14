package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClassicCityFileTest {
  /** The length of a city in the classic layout, without the sections that follow it. */
  private static final int CLASSIC_LENGTH = 27_120;

  @TempDir private Path dir;

  private byte[] savedTown() throws IOException {
    Path file = dir.resolve("town.cty");
    CityStorage.save(TestTown.town(5), file);
    return Files.readAllBytes(file);
  }

  private byte[] loadAndSaveAgain(byte[] content) throws IOException {
    Path file = dir.resolve("loaded.cty");
    Files.write(file, content);
    Micropolis city = new Micropolis(new Random(1));
    CityStorage.open(file, city);
    CityStorage.save(city, file);
    return Files.readAllBytes(file);
  }

  @Test
  void readsTheCityAfterTheClassic128ByteHeader() throws IOException {
    byte[] plain = Arrays.copyOf(savedTown(), CLASSIC_LENGTH);
    ByteArrayOutputStream withHeader = new ByteArrayOutputStream();
    withHeader.write(new byte[128]);
    withHeader.write(plain);

    byte[] savedWithHeader = loadAndSaveAgain(withHeader.toByteArray());

    assertThat(Arrays.copyOfRange(savedWithHeader, 128, savedWithHeader.length))
        .isEqualTo(Arrays.copyOf(loadAndSaveAgain(plain), CLASSIC_LENGTH));
  }

  @Test
  void savingReplacesALongerFile() throws IOException {
    Path file = dir.resolve("old.cty");
    Files.write(file, new byte[100_000]);

    CityStorage.save(TestTown.town(5), file);

    assertThat(Files.size(file)).isEqualTo(savedTown().length);
  }
}
