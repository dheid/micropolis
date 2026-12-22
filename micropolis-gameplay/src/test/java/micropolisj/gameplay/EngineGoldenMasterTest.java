package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import java.util.zip.CRC32;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.persistence.AtomicFile;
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
  private static long digest(City city, Path dir) throws IOException {
    Path file = dir.resolve("city.cty");
    AtomicFile.write(file, city.getStorage()::save);
    CRC32 crc = new CRC32();
    crc.update(Files.readAllBytes(file), 0, CLASSIC_LENGTH);
    return crc.getValue();
  }

  @Test
  void savedTownIsUnchanged(@TempDir Path dir) throws IOException {
    City city = TownFixture.town(7);
    TownFixture.tick(city, 20_000);

    assertThat(digest(city, dir)).isEqualTo(3_976_991_790L);
  }

  @Test
  void disastersUnfoldUnchanged(@TempDir Path dir) throws IOException {
    City city = new City(new Random(5));
    city.getSettings().toggleDisasters();
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity(5);
    city.getBudget().setTotalFunds(1_000_000);
    city.getDisasters().fire();
    city.getDisasters().flood();
    city.getDisasters().tornado();
    city.getDisasters().monster();
    city.getDisasters().earthquake();
    TownFixture.tick(city, 5_000);

    assertThat(digest(city, dir)).isEqualTo(2_778_324_704L);
  }

  @Test
  void poweredTilesAreUnchanged() {
    City city = TownFixture.town(7);
    TownFixture.tick(city, 2_000);

    assertThat(Arrays.deepHashCode(city.getCityMap().getTiles())).isEqualTo(1_574_315_747);
  }

  @Test
  void savingALoadedFileReproducesIt(@TempDir Path dir) throws IOException {
    City city = TownFixture.town(7);
    TownFixture.tick(city, 20_000);
    long saved = digest(city, dir);
    City loaded = new City(new Random(1));
    loaded.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(dir.resolve("city.cty"))));

    assertThat(digest(loaded, dir)).isEqualTo(saved);
  }
}
