package micropolisj.gameplay.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CityFileTest {
  private static final int WIDTH = 120;
  private static final int HEIGHT = 100;

  /** A tile number that no tile of the game has. */
  private static final char UNKNOWN_TILE = 1023;

  @TempDir private Path dir;

  private static History history() {
    History history = new History();
    history.getRes()[3] = 42;
    return history;
  }

  private static char[][] map() {
    char[][] map = new char[HEIGHT][WIDTH];
    map[7][5] = TileConstants.ROADS;
    return map;
  }

  private Path written(char[][] map, CityRecord city) throws IOException {
    Path file = dir.resolve("city.cty");
    CityFile.write(file, city, history(), map, (x, y) -> false);
    return file;
  }

  private static CityRecord read(Path file) throws IOException {
    return CityFile.read(file, new char[HEIGHT][WIDTH], new History());
  }

  @Test
  void readsBackTheValuesItWrites() throws IOException {
    Path file = written(map(), ExampleCity.VALUES);

    assertThat(read(file)).isEqualTo(ExampleCity.VALUES);
  }

  @Test
  void readsBackTheHistoryItWrites() throws IOException {
    Path file = written(map(), ExampleCity.VALUES);
    History loaded = new History();

    CityFile.read(file, new char[HEIGHT][WIDTH], loaded);

    assertThat(loaded.getRes()).isEqualTo(history().getRes());
  }

  @Test
  void readsBackTheMapItWrites() throws IOException {
    Path file = written(map(), ExampleCity.VALUES);
    char[][] loaded = new char[HEIGHT][WIDTH];

    CityFile.read(file, loaded, new History());

    assertThat(loaded).isDeepEqualTo(map());
  }

  @Test
  void replacesValuesTheSimulationCannotProduce() throws IOException {
    Path file = written(map(), ExampleCity.VALUES.withCityScore(5000));

    assertThat(read(file).cityScore()).isEqualTo(500);
  }

  @Test
  void replacesUnknownTilesByDirt() throws IOException {
    char[][] map = map();
    map[0][0] = UNKNOWN_TILE;
    Path file = written(map, ExampleCity.VALUES);
    char[][] loaded = new char[HEIGHT][WIDTH];

    CityFile.read(file, loaded, new History());

    assertThat(loaded[0][0]).isEqualTo(TileConstants.DIRT);
  }

  @Test
  void keepsTheBytesOfTheFileInMemory() throws IOException {
    Path file = written(map(), ExampleCity.VALUES);

    assertThat(CityFile.toBytes(ExampleCity.VALUES, history(), map(), (x, y) -> false))
        .isEqualTo(Files.readAllBytes(file));
  }
}
