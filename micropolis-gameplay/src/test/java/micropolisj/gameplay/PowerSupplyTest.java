package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.view.PowerSupply;
import org.junit.jupiter.api.Test;

/** How much of the capacity of the power plants is in use (#1286). */
class PowerSupplyTest {
  private static final int COAL = 700;

  private final CityParts parts = TownFixture.flatParts(1);
  private final PowerGrid grid = parts.getPowerGrid();

  /** A coal plant at the start of a straight line of conducting tiles, the plant counted. */
  private void line(int tiles) {
    for (int x = 1; x < tiles; x++) {
      parts.getMap().setTile(10 + x, 10, LHPOWER);
    }
    parts.getMap().setTile(10, 10, POWERPLANT);
    grid.addPlant(10, 10);
  }

  private static List<Integer> values(PowerSupply supply) {
    return List.of(supply.getPowerCapacity(), supply.getPowerUse(), supply.getPowerUsePercent());
  }

  @Test
  void countsTheReachedTilesAgainstTheCapacity() {
    line(100);
    grid.distribute(COAL);

    assertThat(values(grid)).containsExactly(COAL, 100, 14);
  }

  @Test
  void usesTheWholeCapacityInABrownout() {
    line(100);
    grid.distribute(50);

    assertThat(values(grid)).containsExactly(50, 50, 100);
  }

  @Test
  void isAllZeroWithoutAPlant() {
    grid.distribute(0);

    assertThat(values(grid)).containsExactly(0, 0, 0);
  }

  @Test
  void countsTheWalkNearestFirst() {
    parts.getSettings().switchRule(CityRule.NEAREST_POWER_FIRST, /* on= */ true);
    line(100);
    grid.distribute(COAL);

    assertThat(values(grid)).containsExactly(COAL, 100, 14);
  }

  @Test
  void describesTheLastDistributionOnly() {
    line(100);
    grid.distribute(COAL);
    grid.distribute(COAL);

    assertThat(values(grid)).containsExactly(COAL, 0, 0);
  }

  @Test
  void addsUpSeparateGridsAndTakesTheShareOfTheFullest() {
    TwoGrids town = new TwoGrids();
    town.getGrid().distribute(TwoGrids.POOL);

    assertThat(values(town.getGrid())).containsExactly(TwoGrids.POOL, 800, 100);
  }

  @Test
  void isKeptByACheckpoint() {
    City city = new City(parts);
    line(100);
    grid.distribute(COAL);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    grid.distribute(0);
    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(values(city.getCensus().getPowerSupply())).containsExactly(COAL, 100, 14);
  }
}
