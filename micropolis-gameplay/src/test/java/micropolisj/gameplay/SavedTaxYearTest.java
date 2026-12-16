package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A city saved in the middle of a tax year settles that year after loading as without it. */
class SavedTaxYearTest {

  /** A week in the middle of the first tax year, which ends in week 48. */
  private static final int MIDDLE_OF_THE_YEAR = 12;

  private static final int AFTER_THE_SETTLEMENT = 49;

  @TempDir private Path dir;

  /** A city whose only expenses are its roads, so that chance never changes the year. */
  private static City roadsOnly() {
    City city = TownFixture.flatCity(1);
    for (int x = 20; x < 90; x++) {
      TownFixture.buildOk(city, MicropolisTool.ROADS, x, 10);
    }
    return city;
  }

  private static void tickUntil(City city, int cityTime) {
    while (city.getSimulation().time().getCityTime() < cityTime) {
      TownFixture.tick(city, 1);
    }
  }

  private City savedAndLoaded(City city) throws IOException {
    Path file = dir.resolve("middle.cty");
    AtomicFile.write(file, city.getStorage()::save);
    City loaded = new City(new Random(1));
    loaded.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));
    return loaded;
  }

  @Test
  void loadedCityKeepsTheBookingsOfTheYear() throws IOException {
    City original = roadsOnly();
    tickUntil(original, MIDDLE_OF_THE_YEAR);

    City loaded = savedAndLoaded(original);

    assertThat(loaded.getBudget().getTaxYear()).isEqualTo(original.getBudget().getTaxYear());
  }

  @Test
  void loadedCitySettlesTheYearAsTheSavedOne() throws IOException {
    City original = roadsOnly();
    tickUntil(original, MIDDLE_OF_THE_YEAR);
    City loaded = savedAndLoaded(original);

    tickUntil(original, AFTER_THE_SETTLEMENT);
    tickUntil(loaded, AFTER_THE_SETTLEMENT);

    assertThat(loaded.getBudget().getTotalFunds()).isEqualTo(original.getBudget().getTotalFunds());
  }
}
