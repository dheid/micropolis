package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import micropolisj.gameplay.persistence.AtomicFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoadedCityScanTest {

  @Test
  void loadingFindsTheCenterOfTheCity(@TempDir Path dir) throws IOException {
    Path file = dir.resolve("town.cty");
    AtomicFile.write(file, TownFixture.town(7).getStorage()::save);
    City loaded = new City(new Random(1));

    loaded.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));

    // the middle of the power plant and the nine zones of the town, not the middle of the map
    assertThat(loaded.getMapSource().overlays().center().getCenterX()).isEqualTo(38);
  }

  @Test
  void knowsThePopulationBeforeTheFirstStepEvenIfSavedDuringAScan(@TempDir Path dir)
      throws IOException {
    City town = TownFixture.town(7);
    TownFixture.tick(town, 4000);
    Path file = dir.resolve("town.cty");
    AtomicFile.write(file, town.getStorage()::save);
    City loaded = new City(new Random(1));

    loaded.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));

    // the history keeps residents in units of eight, which are twenty inhabitants each
    assertThat(loaded.getPopulation().getAsInt())
        .isCloseTo(town.getPopulation().getAsInt(), within(160));
  }
}
