package micropolisj.gameplay.power;

import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** A coal and a nuclear plant on one line, another coal plant alone, and a place without one. */
class SeparateGridsTest {
  private static final CityLocation COAL = new CityLocation(10, 10);
  private static final CityLocation ALONE = new CityLocation(30, 10);
  private static final CityLocation NUCLEAR_PLANT = new CityLocation(14, 10);
  private static final CityLocation GONE = new CityLocation(50, 10);

  private final CityMap map = TownFixture.flatParts(1).getMap();
  private final boolean[][] listed = new boolean[map.getHeight()][map.getWidth()];
  private final List<CityLocation> plants =
      new ArrayList<>(List.of(GONE, COAL, ALONE, NUCLEAR_PLANT));
  private final List<CityLocation> grid = new ArrayList<>();
  private final SeparateGrids grids;

  SeparateGridsTest() {
    map.setTile(COAL.getX(), COAL.getY(), POWERPLANT);
    for (int x = COAL.getX() + 1; x < NUCLEAR_PLANT.getX(); x++) {
      map.setTile(x, COAL.getY(), LHPOWER);
    }
    map.setTile(NUCLEAR_PLANT.getX(), NUCLEAR_PLANT.getY(), NUCLEAR);
    map.setTile(ALONE.getX(), ALONE.getY(), POWERPLANT);
    listed[GONE.getY()][GONE.getX()] = true;
    grids = new SeparateGrids(map);
  }

  @Test
  void addsUpTheCapacityOfThePlantsOfTheFirstGrid() {
    assertThat(grids.takeFirstGrid(plants, listed, grid)).isEqualTo(2700);
  }

  @Test
  void movesThePlantsOfTheFirstGridToTheOtherList() {
    grids.takeFirstGrid(plants, listed, grid);

    assertThat(grid).containsExactly(COAL, NUCLEAR_PLANT);
  }

  @Test
  void leavesThePlantsOfOtherGridsListed() {
    grids.takeFirstGrid(plants, listed, grid);

    assertThat(plants).containsExactly(ALONE);
  }

  @Test
  void clearsTheMarkOfAPlaceThatIsNoPlantAnyMore() {
    grids.takeFirstGrid(plants, listed, grid);

    assertThat(listed[GONE.getY()][GONE.getX()]).isFalse();
  }

  @Test
  void findsTheNextGridWithTheNextCall() {
    grids.takeFirstGrid(plants, listed, grid);
    grids.takeFirstGrid(plants, listed, grid);

    assertThat(grid).containsExactly(ALONE);
  }
}
