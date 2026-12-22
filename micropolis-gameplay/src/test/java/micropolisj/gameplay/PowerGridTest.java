package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PowerGridTest {
  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final PowerGrid grid =
      new PowerGrid(parts.getMap(), parts.getCensus(), parts.getCityEvents(), parts.getSettings());

  private void line() {
    for (int x = 10; x < 15; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, 10);
    }
    grid.getPlants().add(new CityLocation(10, 10));
  }

  /** The line of {@link #line} with a branch to the south at its third tile. */
  private void branchingLine() {
    for (int y = 11; y < 15; y++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, 12, y);
    }
    line();
  }

  private void farLine() {
    for (int x = 30; x < 35; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, 30);
    }
    grid.getPlants().add(new CityLocation(30, 30));
  }

  @Test
  void powersTheEndOfALine() {
    line();
    grid.distribute(100);

    assertThat(grid.isPowered(14, 10)).isTrue();
  }

  @Test
  void reportsABrownoutWhenCapacityRunsOut() {
    line();

    assertThat(grid.distribute(2)).isFalse();
  }

  @Test
  void powersNothingWithoutPlants() {
    grid.distribute(100);

    assertThat(grid.isPowered(14, 10)).isFalse();
  }

  @Test
  void powersBothBranchesOfALine() {
    branchingLine();
    grid.distribute(100);

    assertThat(List.of(grid.isPowered(12, 14), grid.isPowered(14, 10))).containsOnly(true);
  }

  /** Returning to a branch costs a tile of capacity, as in the original game. */
  @Test
  void followsTheLastBranchOfALineFirstWhenCapacityRunsOut() {
    branchingLine();
    grid.distribute(8);

    assertThat(List.of(grid.isPowered(12, 14), grid.isPowered(13, 10)))
        .containsExactly(true, false);
  }

  @Test
  void startsWithThePlantFoundLastWhenCapacityRunsOut() {
    line();
    farLine();
    grid.distribute(5);

    assertThat(List.of(grid.isPowered(34, 30), grid.isPowered(10, 10)))
        .containsExactly(true, false);
  }

  @Test
  void followsABranchBeforeTheNextPlantWhenCapacityRunsOut() {
    farLine();
    branchingLine();
    grid.distribute(9);

    assertThat(List.of(grid.isPowered(13, 10), grid.isPowered(30, 30)))
        .containsExactly(true, false);
  }
}
