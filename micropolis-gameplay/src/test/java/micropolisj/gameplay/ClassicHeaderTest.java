package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import micropolisj.gameplay.persistence.AtomicFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Cities of classic editions that start with a header are saved with it. */
class ClassicHeaderTest {
  private static final int HEADER_LENGTH = 128;

  /** The length of a city in the classic layout, without the sections that follow it. */
  private static final int CITY_LENGTH = 27_120;

  @TempDir private Path dir;

  private static byte[] classicCity() {
    City town = TownFixture.town(1);
    TownFixture.tick(town, 100);
    return Arrays.copyOf(town.getStorage().toBytes(), CITY_LENGTH);
  }

  private static byte[] withHeader(byte[] city) {
    byte[] content = new byte[HEADER_LENGTH + city.length];
    for (int i = 0; i < HEADER_LENGTH; i++) {
      content[i] = (byte) (i + 1);
    }
    System.arraycopy(city, 0, content, HEADER_LENGTH, city.length);
    return content;
  }

  private static City loaded(City city, byte[] content) throws IOException {
    city.getStorage().open(new ByteArrayInputStream(content));
    return city;
  }

  private byte[] savedAfterLoading(byte[] content) throws IOException {
    Path saved = dir.resolve("saved.cty");
    AtomicFile.write(saved, loaded(new City(new Random(1)), content).getStorage()::save);
    return Files.readAllBytes(saved);
  }

  @Test
  void savesAFileWithHeaderAsItWasLoaded() throws IOException {
    byte[] content = withHeader(classicCity());

    assertThat(savedAfterLoading(content)).isEqualTo(content);
  }

  @Test
  void dropsThePaddingAfterTheCityButKeepsTheHeader() throws IOException {
    byte[] content = withHeader(classicCity());
    byte[] padded = Arrays.copyOf(content, content.length + 16);

    assertThat(savedAfterLoading(padded)).isEqualTo(content);
  }

  @Test
  void forgetsTheHeaderWhenACityWithoutOneIsLoaded() throws IOException {
    byte[] city = classicCity();
    City engine = loaded(new City(new Random(1)), withHeader(city));

    assertThat(loaded(engine, city).getStorage().toBytes())
        .startsWith(Arrays.copyOf(city, HEADER_LENGTH));
  }
}
