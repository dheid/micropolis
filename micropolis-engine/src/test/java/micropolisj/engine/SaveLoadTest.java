package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Stream;
import micropolisj.engine.persistence.CityFileFormatException;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SaveLoadTest {
  @TempDir private Path dir;

  private static Named<Function<Micropolis, Object>> property(
      String name, Function<Micropolis, Object> property) {
    return Named.of(name, property);
  }

  private static Stream<Named<Function<Micropolis, Object>>> savedProperties() {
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
  void savedCityLoadsIdentically(Function<Micropolis, Object> property) throws IOException {
    Micropolis original = TestTown.town(5);
    original.getBudget().setCityTax(11);
    TestTown.tick(original, 4000);
    Path file = dir.resolve("town.cty");

    CityStorage.save(original, file);
    Micropolis loaded = new Micropolis(new Random(1));
    CityStorage.open(file, loaded);

    assertThat(property.apply(loaded)).isEqualTo(property.apply(original));
  }

  @Test
  void aNewlyFoundedCityLoadsAsItWasSaved(@TempDir Path folder) throws IOException {
    Micropolis founded = new Micropolis(new Random(1));
    Path file = folder.resolve("new.cty");
    CityStorage.save(founded, file);
    Micropolis loaded = new Micropolis(new Random(1));

    CityStorage.open(file, loaded);

    assertThat(loaded.getEvaluation().getCityScore())
        .isEqualTo(founded.getEvaluation().getCityScore());
  }

  @Test
  void loadedCityKeepsSimulating() throws IOException {
    Micropolis original = TestTown.town(5);
    TestTown.tick(original, 1000);
    Path file = dir.resolve("town.cty");
    CityStorage.save(original, file);

    Micropolis loaded = new Micropolis(new Random(1));
    CityStorage.open(file, loaded);
    int time = loaded.getSimulation().time().getCityTime();
    TestTown.tick(loaded, 2000);

    assertThat(loaded.getSimulation().time().getCityTime()).isGreaterThan(time);
  }

  @Test
  void truncatedFileIsRejected() throws IOException {
    Path file = dir.resolve("broken.cty");
    Files.write(file, new byte[100]);

    assertThatThrownBy(() -> CityStorage.open(file, new Micropolis(new Random(1))))
        .isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void missingFileIsRejected() {
    Path missing = dir.resolve("missing.cty");

    assertThatThrownBy(() -> CityStorage.open(missing, new Micropolis(new Random(1))))
        .isInstanceOf(IOException.class);
  }
}
