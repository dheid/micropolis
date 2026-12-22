package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** Wide and normal roads take the shapes that join them (#1144). */
class WideRoadShapeTest {

  // the places of the shapes behind the first tile of the roads
  private static final int HORIZONTAL = 0;
  private static final int VERTICAL = 1;
  private static final int SOUTH_WEST = 4;
  private static final int T_SOUTH = 8;
  private static final int CROSSING = 10;

  private final City city = TownFixture.flatCity(1);

  WideRoadShapeTest() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private void wide(int x, int y) {
    TownFixture.build(city, MicropolisTool.WIDE_ROADS, x, y);
  }

  private void line(int fromX, int y, int toX) {
    for (int x = fromX; x <= toX; x++) {
      wide(x, y);
    }
  }

  private int tile(int x, int y) {
    return city.getCityMap().getTile(x, y);
  }

  @Test
  void laysAStraightLineByADrag() {
    ToolStroke stroke = MicropolisTool.WIDE_ROADS.beginStroke(city.getToolTarget(), 10, 10);
    stroke.dragTo(12, 10);
    stroke.apply();

    assertThat(new int[] {tile(10, 10), tile(11, 10), tile(12, 10)})
        .containsOnly(WIDE_ROADS + HORIZONTAL);
  }

  @Test
  void bendsAtACorner() {
    line(10, 10, 11);
    wide(11, 11);

    assertThat(tile(11, 10)).isEqualTo(WIDE_ROADS + SOUTH_WEST);
  }

  @Test
  void branchesAtAT() {
    line(10, 10, 12);
    wide(11, 11);

    assertThat(tile(11, 10)).isEqualTo(WIDE_ROADS + T_SOUTH);
  }

  @Test
  void crosses() {
    line(10, 10, 12);
    wide(11, 9);
    wide(11, 11);

    assertThat(tile(11, 10)).isEqualTo(WIDE_ROADS + CROSSING);
  }

  @Test
  void turnsANormalRoadTowardsItself() {
    wide(10, 10);
    TownFixture.build(city, MicropolisTool.ROADS, 10, 11);

    assertThat(new int[] {tile(10, 10), tile(10, 11)})
        .containsExactly(WIDE_ROADS + VERTICAL, 66 + VERTICAL);
  }

  @Test
  void isClearedByTheBulldozerAsARoadIs() {
    line(10, 10, 12);
    TownFixture.build(city, MicropolisTool.BULLDOZER, 11, 10);

    assertThat(tile(11, 10)).isZero();
  }
}
