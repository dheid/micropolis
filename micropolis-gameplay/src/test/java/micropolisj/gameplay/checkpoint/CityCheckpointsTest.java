package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.util.Random;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.generation.MapGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * A restored city goes on like the one it was taken from. Everything periodic in the simulation
 * comes at least once a year, 1,536 steps, so three years after restoring have read all state. The
 * counters of the clock start again after 1,024 weeks, 32,768 steps, which one case passes.
 */
class CityCheckpointsTest {

  /** A generated map with water, on which ships sail, and a town founded where there is room. */
  private static City coastCity() {
    City city = new City(new Random(4));
    city.getSettings().toggleDisasters();
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity(4);
    city.getBudget().setTotalFunds(1_000_000);
    return city;
  }

  @ParameterizedTest
  @CsvSource({"40", "3000", "5000"})
  void restoredGeneratedMapGoesOnLikeTheMapItWasTakenFrom(int after) {
    City original = coastCity();
    BusyCities.strike(original);
    TownFixture.tick(original, 100);
    CityCheckpoint checkpoint = original.getStorage().getCheckpoints().capture();
    TownFixture.tick(original, after);
    City restored = new City(new Random(99));
    restored.getSettings().toggleDisasters();

    restored.getStorage().getCheckpoints().restore(checkpoint);
    TownFixture.tick(restored, after);

    assertThat(restored.getStorage().getCheckpoints().capture())
        .isEqualTo(original.getStorage().getCheckpoints().capture());
  }

  @Test
  void aCheckpointForACopyLeavesTheChanceOfTheCityAsItWas() {
    City looked = BusyCities.town();

    looked.getStorage().getCheckpoints().captureForCopy();

    assertThat(looked.getStorage().getCheckpoints().capture())
        .isEqualTo(BusyCities.town().getStorage().getCheckpoints().capture());
  }

  @Test
  void restoringTellsTheViewsThatTheWholeMapChanged() {
    City city = BusyCities.town();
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
    "32000, 2000",
    "1, 1",
    "47, 5000",
    "9999, 5000"
  })
  void restoredCityGoesOnLikeTheCityItWasTakenFrom(int before, int after) {
    City original = BusyCities.town();
    TownFixture.tick(original, before);
    BusyCities.strike(original);
    TownFixture.tick(original, 30);
    CityCheckpoint checkpoint = original.getStorage().getCheckpoints().capture();
    TownFixture.tick(original, after);
    City restored = new City(new Random(99));
    restored.getSettings().toggleDisasters();
    TownFixture.tick(restored, 555);

    restored.getStorage().getCheckpoints().restore(checkpoint);
    TownFixture.tick(restored, after);

    assertThat(restored.getStorage().getCheckpoints().capture())
        .isEqualTo(original.getStorage().getCheckpoints().capture());
  }
}
