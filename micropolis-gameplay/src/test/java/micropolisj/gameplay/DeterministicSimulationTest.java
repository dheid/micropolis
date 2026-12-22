package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolResult;
import org.junit.jupiter.api.Test;

/** Golden-master tests: the same seed must always lead to the identical city. */
class DeterministicSimulationTest {

  private static final int TICKS = 40_000;

  /** Six years, in which nobody builds: only the land, the ships and the disasters change. */
  private static final int WILDERNESS_TICKS = 10_000;

  /** One run of the town, with which the golden master and a second run are compared. */
  private static final SimulationSnapshot TOWN = run(buildTown(7), TICKS);

  private static City buildCity(long seed) {
    City city = new City(new Random(seed));
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents())
        .generateNewCity(seed);
    city.getBudget().setTotalFunds(1_000_000);
    return city;
  }

  private static void build(City city, MicropolisTool tool, int x, int y) {
    assertThat(tool.beginStroke(city.getToolTarget(), x, y).apply()).isEqualTo(ToolResult.SUCCESS);
  }

  /** A small town on flat ground: power plant, roads, wires and one zone of each type. */
  private static City buildTown(long seed) {
    City city = new City(new Random(seed));
    city.getSettings().toggleDisasters();
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        city.getCityMap().setTile(x, y, TileConstants.DIRT);
      }
    }
    city.getBudget().setTotalFunds(1_000_000);
    build(city, MicropolisTool.POWERPLANT, 20, 24);
    for (int x = 23; x < 60; x++) {
      build(city, MicropolisTool.WIRE, x, 25);
    }
    for (int x = 20; x < 60; x++) {
      build(city, MicropolisTool.ROADS, x, 21);
    }
    MicropolisTool[] zones = {
      MicropolisTool.RESIDENTIAL, MicropolisTool.COMMERCIAL, MicropolisTool.INDUSTRIAL
    };
    for (int i = 0; i < 9; i++) {
      build(city, zones[i % 3], 25 + i * 4, 23);
    }
    return city;
  }

  private static SimulationSnapshot run(City city, int ticks) {
    for (int i = 0; i < ticks; i++) {
      city.getSimulation().step().animate();
    }
    return new SimulationSnapshot(
        city.getSimulation().time().getCityTime(),
        city.getDemand().getTotalPopulation(),
        city.getCensus().get(CensusCounter.RESIDENTIAL_POPULATION),
        city.getCensus().get(CensusCounter.COMMERCIAL_POPULATION),
        city.getCensus().get(CensusCounter.INDUSTRIAL_POPULATION),
        city.getBudget().getTotalFunds(),
        Arrays.deepHashCode(city.getCityMap().getTiles()));
  }

  @Test
  void sameSeedGeneratesSameTerrain() {
    assertThat(
            Arrays.deepEquals(
                buildCity(42).getCityMap().getTiles(), buildCity(42).getCityMap().getTiles()))
        .isTrue();
  }

  @Test
  void differentSeedsGenerateDifferentTerrain() {
    assertThat(
            Arrays.deepEquals(
                buildCity(1).getCityMap().getTiles(), buildCity(2).getCityMap().getTiles()))
        .isFalse();
  }

  @Test
  void sameSeedYieldsIdenticalCityAfterManyTicks() {
    assertThat(run(buildTown(7), TICKS)).isEqualTo(TOWN);
  }

  @Test
  void generatedTerrainSimulationIsReproducible() {
    assertThat(run(buildCity(99), WILDERNESS_TICKS))
        .isEqualTo(run(buildCity(99), WILDERNESS_TICKS));
  }

  /**
   * Pins the simulation behavior. If a deliberate gameplay change alters these values, verify the
   * change and update the expected snapshot.
   */
  @Test
  void townSimulationMatchesGoldenMaster() {
    assertThat(TOWN).isEqualTo(new SimulationSnapshot(1250, 7, 0, 0, 0, 995_797, -807_058_900));
  }
}
