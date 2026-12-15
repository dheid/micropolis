package micropolisj.gameplay.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class CityFileStreamTest {
  private static final int WIDTH = 120;
  private static final int HEIGHT = 100;

  @Test
  void readsBackTheValuesFromAStream() throws IOException {
    byte[] bytes =
        CityFile.toBytes(
            ExampleCity.VALUES, new History(), new char[HEIGHT][WIDTH], (x, y) -> false);

    assertThat(
            CityFile.read(new ByteArrayInputStream(bytes), new char[HEIGHT][WIDTH], new History()))
        .isEqualTo(ExampleCity.VALUES);
  }
}
