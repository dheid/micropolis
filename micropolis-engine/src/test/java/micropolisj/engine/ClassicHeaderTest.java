package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Cities of classic editions that start with a header are saved with it. */
class ClassicHeaderTest {
  private static final int HEADER_LENGTH = 128;

  /** The length of a city in the classic layout, without the sections that follow it. */
  private static final int CITY_LENGTH = 27_120;

  @TempDir private Path dir;

  private static byte[] classicCity() {
    Micropolis town = TestTown.town(1);
    TestTown.tick(town, 100);
    return Arrays.copyOf(CityStorage.toBytes(town), CITY_LENGTH);
  }

  private static byte[] withHeader(byte[] city) {
    byte[] content = new byte[HEADER_LENGTH + city.length];
    for (int i = 0; i < HEADER_LENGTH; i++) {
      content[i] = (byte) (i + 1);
    }
    System.arraycopy(city, 0, content, HEADER_LENGTH, city.length);
    return content;
  }

  private Micropolis loaded(Micropolis city, byte[] content) throws IOException {
    CityStorage.open(Files.write(dir.resolve("city.cty"), content), city);
    return city;
  }

  private byte[] savedAfterLoading(byte[] content) throws IOException {
    Path saved = dir.resolve("saved.cty");
    CityStorage.save(loaded(new Micropolis(new Random(1)), content), saved);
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
    Micropolis engine = loaded(new Micropolis(new Random(1)), withHeader(city));

    assertThat(CityStorage.toBytes(loaded(engine, city)))
        .startsWith(Arrays.copyOf(city, HEADER_LENGTH));
  }
}
