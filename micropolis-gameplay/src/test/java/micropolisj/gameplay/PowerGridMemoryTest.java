package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/**
 * A walk that would repeat the one before is not made. To see whether one was, a test cuts the line
 * by writing the tiles directly, which no count of changes sees.
 */
class PowerGridMemoryTest {
  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final PowerGrid grid = parts.getPowerGrid();

  PowerGridMemoryTest() {
    for (int x = 10; x < 15; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, 10);
    }
  }

  private boolean walk(int capacity) {
    grid.addPlant(10, 10);
    return grid.distribute(capacity);
  }

  private void cutUnseen(int x) {
    parts.getMap().getTiles()[10][x] = TileConstants.DIRT;
  }

  @Test
  void keepsThePowerWithoutWalkingAgain() {
    walk(100);
    cutUnseen(12);
    walk(100);

    assertThat(grid.isPowered(14, 10)).isTrue();
  }

  @Test
  void takesThePlantsAsAWalkDoes() {
    walk(100);
    walk(100);

    assertThat(grid.getPlants()).isEmpty();
  }

  @Test
  void clearsTheMarksOfThePlantsAsAWalkDoes() {
    walk(100);
    walk(100);
    grid.addPlant(10, 10);

    assertThat(grid.getPlants()).hasSize(1);
  }

  @Test
  void reportsEveryShortageAgain() {
    walk(2);

    assertThat(walk(2)).isFalse();
  }

  @Test
  void walksAgainAfterAShortage() {
    walk(2);
    cutUnseen(11);
    walk(2);

    assertThat(grid.isPowered(11, 10)).isFalse();
  }
}
