package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.CRC32;
import micropolisj.engine.generation.MapGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins results that cover saving, disasters, the power grid and the budget, so that the code behind
 * them can be restructured safely. Update the values only for deliberate gameplay changes.
 */
class EngineGoldenMasterTest {

  /** The length of a city in the classic layout; CityFileTest pins the sections after it. */
  private static final int CLASSIC_LENGTH = 27_120;

  /** The digest of the classic layout of the saved city, which holds all simulation results. */
  private static long digest(Micropolis city, Path dir) throws IOException {
    Path file = dir.resolve("city.cty");
    city.save(file.toFile());
    CRC32 crc = new CRC32();
    crc.update(Files.readAllBytes(file), 0, CLASSIC_LENGTH);
    return crc.getValue();
  }

  @Test
  void savedTownIsUnchanged(@TempDir Path dir) throws IOException {
    Micropolis city = TestTown.town(7);
    TestTown.tick(city, 20_000);

    assertThat(digest(city, dir)).isEqualTo(3_713_201_109L);
  }

  @Test
  void disastersUnfoldUnchanged(@TempDir Path dir) throws IOException {
    Micropolis city = new Micropolis(new java.util.Random(5));
    new MapGenerator(city).generateNewCity(5);
    city.setFunds(1_000_000);
    city.getDisasters().fire();
    city.getDisasters().flood();
    city.getDisasters().tornado();
    city.getDisasters().monster();
    city.getDisasters().earthquake();
    TestTown.tick(city, 5_000);

    assertThat(digest(city, dir)).isEqualTo(3_562_324_768L);
  }

  @Test
  void poweredTilesAreUnchanged() {
    Micropolis city = TestTown.town(7);
    TestTown.tick(city, 2_000);

    assertThat(Arrays.deepHashCode(city.getMap())).isEqualTo(1_017_129_699);
  }

  @Test
  void savingALoadedFileReproducesIt(@TempDir Path dir) throws IOException {
    Micropolis city = TestTown.town(7);
    TestTown.tick(city, 20_000);
    long saved = digest(city, dir);
    Micropolis loaded = new Micropolis(new java.util.Random(1));
    loaded.load(dir.resolve("city.cty").toFile());

    assertThat(digest(loaded, dir)).isEqualTo(saved);
  }
}
