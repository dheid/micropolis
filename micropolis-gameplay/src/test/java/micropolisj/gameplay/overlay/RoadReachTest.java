package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** A station at 16,16 sends its strength along the road north of it, row 14. */
class RoadReachTest {

  private static final int STRENGTH = 3200;

  private final CityMap map = TownFixture.flatParts(1).getMap();
  private final OverlayGrid grid =
      new OverlayGrid(map.getWidth(), map.getHeight(), OverlayGrid.EIGHTH);
  private final RoadReach reach = new RoadReach(map.getWidth(), map.getHeight());

  private void road(int fromX, int toX, char tile) {
    for (int x = fromX; x <= toX; x++) {
      map.setTile(x, 14, tile);
    }
  }

  private void spread() {
    reach.spread(map, 16, 16, STRENGTH, grid);
  }

  @Test
  void fallsFromCellToCellAlongAStraightRoad() {
    road(17, 70, TileConstants.ROADS);

    spread();

    assertThat(new int[] {grid.cellAt(3, 1), grid.cellAt(4, 1), grid.cellAt(5, 1)})
        .containsExactly(2500, 1700, 900);
  }

  @Test
  void endsThirtyTwoRoadTilesFromTheStation() {
    road(17, 70, TileConstants.ROADS);

    spread();

    assertThat(new int[] {grid.cellAt(6, 1), grid.cellAt(7, 1)}).containsExactly(100, 0);
  }

  @Test
  void coversOnlyItsOwnCellWithoutARoad() {
    spread();

    assertThat(grid)
        .satisfies(cells -> {
          for (int row = 0; row < cells.getRows(); row++) {
            for (int column = 0; column < cells.getColumns(); column++) {
              assertThat(cells.cellAt(column, row))
                  .isEqualTo(column == 2 && row == 2 ? STRENGTH : 0);
            }
          }
        });
  }

  @Test
  void doesNotCrossAGapInTheRoad() {
    road(17, 30, TileConstants.ROADS);
    road(33, 70, TileConstants.ROADS);

    spread();

    assertThat(grid.cellAt(5, 1)).isZero();
  }

  @Test
  void doesNotFollowRails() {
    road(17, 70, TileConstants.RAILBASE);

    spread();

    assertThat(grid.cellAt(3, 1)).isZero();
  }

  @Test
  void keepsTheLargestStrengthInACell() {
    spread();

    reach.spread(map, 16, 16, 100, grid);

    assertThat(grid.cellAt(2, 2)).isEqualTo(STRENGTH);
  }

  @Test
  void searchesAgainAfterTheFirstSearch() {
    road(17, 70, TileConstants.ROADS);
    spread();
    grid.clear();

    spread();

    assertThat(grid.cellAt(5, 1)).isEqualTo(900);
  }
}
