package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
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
    CityStorage.save(city, file);
    CRC32 crc = new CRC32();
    crc.update(Files.readAllBytes(file), 0, CLASSIC_LENGTH);
    return crc.getValue();
  }

  @Test
  void savedTownIsUnchanged(@TempDir Path dir) throws IOException {
    Micropolis city = TestTown.town(7);
    TestTown.tick(city, 20_000);

    assertThat(digest(city, dir)).isEqualTo(867_039_185L);
  }

  @Test
  void disastersUnfoldUnchanged(@TempDir Path dir) throws IOException {
    Micropolis city = new Micropolis(new Random(5));
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity(5);
    city.getBudget().setTotalFunds(1_000_000);
    city.getDisasters().fire();
    city.getDisasters().flood();
    city.getDisasters().tornado();
    city.getDisasters().monster();
    city.getDisasters().earthquake();
    TestTown.tick(city, 5_000);

    assertThat(digest(city, dir)).isEqualTo(1_283_481_918L);
  }

  @Test
  void poweredTilesAreUnchanged() {
    Micropolis city = TestTown.town(7);
    TestTown.tick(city, 2_000);

    assertThat(Arrays.deepHashCode(city.getCityMap().getTiles())).isEqualTo(1_017_129_699);
  }

  @Test
  void savingALoadedFileReproducesIt(@TempDir Path dir) throws IOException {
    Micropolis city = TestTown.town(7);
    TestTown.tick(city, 20_000);
    long saved = digest(city, dir);
    Micropolis loaded = new Micropolis(new Random(1));
    CityStorage.open(dir.resolve("city.cty"), loaded);

    assertThat(digest(loaded, dir)).isEqualTo(saved);
  }
}
