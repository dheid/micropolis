package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Stream;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.persistence.CityFileFormatException;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SaveLoadTest {
  @TempDir private Path dir;

  private static Named<Function<City, Object>> property(
      String name, Function<City, Object> property) {
    return Named.of(name, property);
  }

  private static Stream<Named<Function<City, Object>>> savedProperties() {
    return Stream.of(
        property("map", city -> city.getCityMap().getTiles()),
        property("city time", city -> city.getSimulation().time().getCityTime()),
        property("tax rate", city -> city.getBudget().getCityTax()),
        property("funds", city -> city.getBudget().getTotalFunds()),
        property("game level", city -> city.getSettings().getOptions().gameLevel()),
        property("residential history", city -> city.getHistory().getRes()));
  }

  @ParameterizedTest
  @MethodSource("savedProperties")
  void savedCityLoadsIdentically(Function<City, Object> property) throws IOException {
    City original = TownFixture.town(5);
    original.getBudget().setCityTax(11);
    TownFixture.tick(original, 4000);
    Path file = dir.resolve("town.cty");

    AtomicFile.write(file, original.getStorage()::save);
    City loaded = new City(new Random(1));
    loaded.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));

    assertThat(property.apply(loaded)).isEqualTo(property.apply(original));
  }

  @Test
  void aNewlyFoundedCityLoadsAsItWasSaved(@TempDir Path folder) throws IOException {
    City founded = new City(new Random(1));
    Path file = folder.resolve("new.cty");
    AtomicFile.write(file, founded.getStorage()::save);
    City loaded = new City(new Random(1));

    loaded.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));

    assertThat(loaded.getEvaluation().getCityScore())
        .isEqualTo(founded.getEvaluation().getCityScore());
  }

  @Test
  void loadedCityKeepsSimulating() throws IOException {
    City original = TownFixture.town(5);
    TownFixture.tick(original, 1000);
    Path file = dir.resolve("town.cty");
    AtomicFile.write(file, original.getStorage()::save);

    City loaded = new City(new Random(1));
    loaded.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));
    int time = loaded.getSimulation().time().getCityTime();
    TownFixture.tick(loaded, 2000);

    assertThat(loaded.getSimulation().time().getCityTime()).isGreaterThan(time);
  }

  @Test
  void truncatedFileIsRejected() throws IOException {
    Path file = dir.resolve("broken.cty");
    Files.write(file, new byte[100]);

    assertThatThrownBy(() ->
            new City(new Random(1))
                .getStorage()
                .open(new ByteArrayInputStream(Files.readAllBytes(file))))
        .isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void missingFileIsRejected() {
    Path missing = dir.resolve("missing.cty");

    assertThatThrownBy(() ->
            new City(new Random(1))
                .getStorage()
                .open(new ByteArrayInputStream(Files.readAllBytes(missing))))
        .isInstanceOf(IOException.class);
  }
}
