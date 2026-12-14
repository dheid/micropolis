package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoadedCityScanTest {

  @Test
  void loadingFindsTheCenterOfTheCity(@TempDir Path dir) throws IOException {
    Path file = dir.resolve("town.cty");
    TestTown.town(7).save(file.toFile());
    Micropolis loaded = new Micropolis(new Random(1));

    loaded.load(file.toFile());

    // the middle of the power plant and the nine zones of the town, not the middle of the map
    assertThat(loaded.getOverlays().center().getCenterX()).isEqualTo(38);
  }
}
