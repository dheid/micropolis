package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaveLoadTest {

  @TempDir Path dir;

  @Test
  void savedCityLoadsIdentically() throws IOException {
    Micropolis original = TestTown.town(5);
    original.setCityTax(11);
    TestTown.tick(original, 4000);
    File file = dir.resolve("town.cty").toFile();

    original.save(file);
    Micropolis loaded = new Micropolis(new Random(1));
    loaded.load(file);

    assertThat(Arrays.deepEquals(loaded.getMap(), original.getMap())).isTrue();
    assertThat(loaded.getCityTime()).isEqualTo(original.getCityTime());
    assertThat(loaded.getCityTax()).isEqualTo(11);
    assertThat(loaded.getBudget().getTotalFunds()).isEqualTo(original.getBudget().getTotalFunds());
    assertThat(loaded.getGameLevel()).isEqualTo(original.getGameLevel());
    assertThat(loaded.getHistory().getRes()).isEqualTo(original.getHistory().getRes());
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
        .isInstanceOf(IOException.class);
  }

  @Test
  void missingFileIsRejected() {
    File missing = dir.resolve("missing.cty").toFile();

    assertThatThrownBy(() -> new Micropolis(new Random(1)).load(missing))
        .isInstanceOf(IOException.class);
  }
}
