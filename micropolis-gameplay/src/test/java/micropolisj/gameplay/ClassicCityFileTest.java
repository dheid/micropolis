package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import micropolisj.gameplay.persistence.AtomicFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClassicCityFileTest {
  /** The length of a city in the classic layout, without the sections that follow it. */
  private static final int CLASSIC_LENGTH = 27_120;

  @TempDir private Path dir;

  private byte[] savedTown() throws IOException {
    Path file = dir.resolve("town.cty");
    AtomicFile.write(file, TownFixture.town(5).getStorage()::save);
    return Files.readAllBytes(file);
  }

  private byte[] loadAndSaveAgain(byte[] content) throws IOException {
    Path file = dir.resolve("loaded.cty");
    Files.write(file, content);
    City city = new City(new Random(1));
    city.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));
    AtomicFile.write(file, city.getStorage()::save);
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

    AtomicFile.write(file, TownFixture.town(5).getStorage()::save);

    assertThat(Files.size(file)).isEqualTo(savedTown().length);
  }
}
