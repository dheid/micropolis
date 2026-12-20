package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.util.Random;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CityCheckpointsTest {

  /**
   * A town with traffic by rail, ships, planes and a helicopter, struck by the roaming disasters,
   * so that every kind of state is in use.
   */
  private static City busyCity() {
    City city = TownFixture.town(7);
    TownFixture.buildOk(city, MicropolisTool.AIRPORT, 70, 50);
    TownFixture.buildOk(city, MicropolisTool.SEAPORT, 30, 60);
    TownFixture.buildOk(city, MicropolisTool.POLICE, 45, 30);
    TownFixture.buildOk(city, MicropolisTool.FIRE, 50, 30);
    for (int x = 20; x < 60; x++) {
      TownFixture.buildOk(city, MicropolisTool.RAIL, x, 36);
    }
    return city;
  }

  private static void strike(City city) {
    city.getDisasters().monster();
    city.getDisasters().tornado();
    city.getDisasters().fire();
    city.getDisasters().flood();
  }

  /** A generated map with water, on which ships sail, and a town founded where there is room. */
  private static City coastCity() {
    City city = new City(new Random(4));
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity(4);
    city.getBudget().setTotalFunds(1_000_000);
    return city;
  }

  @ParameterizedTest
  @CsvSource({"40", "3000", "30000"})
  void restoredGeneratedMapGoesOnLikeTheMapItWasTakenFrom(int after) {
    City original = coastCity();
    strike(original);
    TownFixture.tick(original, 100);
    CityCheckpoint checkpoint = original.getStorage().getCheckpoints().capture();
    TownFixture.tick(original, after);
    City restored = new City(new Random(99));

    restored.getStorage().getCheckpoints().restore(checkpoint);
    TownFixture.tick(restored, after);

    assertThat(restored.getStorage().getCheckpoints().capture())
        .isEqualTo(original.getStorage().getCheckpoints().capture());
  }

  @Test
  void restoringTellsTheViewsThatTheWholeMapChanged() {
    City city = busyCity();
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    AtomicInteger redraws = new AtomicInteger();
    city.getMapEvents().subscribe(new WholeMapCounter(redraws));

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(redraws).hasValue(1);
  }

  @Test
  void needsAGeneratorThatCanBeSeededAgain() {
    City city = new City(new SplittableRandom(1));

    assertThatIllegalStateException()
        .isThrownBy(() -> city.getStorage().getCheckpoints().capture());
  }

  @ParameterizedTest
  @CsvSource({
    "3, 40",
    "1001, 7",
    "1237, 500",
    "5000, 4000",
    "20000, 20000",
    "1, 1",
    "47, 9000",
    "9999, 30000"
  })
  void restoredCityGoesOnLikeTheCityItWasTakenFrom(int before, int after) {
    City original = busyCity();
    TownFixture.tick(original, before);
    strike(original);
    TownFixture.tick(original, 30);
    CityCheckpoint checkpoint = original.getStorage().getCheckpoints().capture();
    TownFixture.tick(original, after);
    City restored = new City(new Random(99));
    TownFixture.tick(restored, 555);

    restored.getStorage().getCheckpoints().restore(checkpoint);
    TownFixture.tick(restored, after);

    assertThat(restored.getStorage().getCheckpoints().capture())
        .isEqualTo(original.getStorage().getCheckpoints().capture());
  }
}
