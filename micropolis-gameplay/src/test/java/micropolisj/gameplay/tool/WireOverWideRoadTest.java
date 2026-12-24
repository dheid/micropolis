package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.LVPOWER;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.VPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_HROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static micropolisj.foundation.map.TileConstants.WIDE_VROADPOWER;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The power line tool crosses straight wide roads as it crosses normal ones. */
class WireOverWideRoadTest {

  private final City city = TownFixture.flatCity(1);

  WireOverWideRoadTest() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private ToolStroke stroke(MicropolisTool tool, int fromX, int fromY, int toX, int toY) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), fromX, fromY);
    stroke.dragTo(toX, toY);
    return stroke;
  }

  private int tile(int x, int y) {
    return city.getCityMap().getTile(x, y);
  }

  @Test
  void crossesAHorizontalWideRoad() {
    stroke(MicropolisTool.WIDE_ROADS, 8, 10, 12, 10).apply();
    stroke(MicropolisTool.WIRE, 10, 8, 10, 12).apply();

    assertThat(new int[] {tile(10, 9), tile(10, 10), tile(10, 11)})
        .containsExactly(LVPOWER, WIDE_HROADPOWER, LVPOWER);
  }

  @Test
  void crossesAVerticalWideRoad() {
    stroke(MicropolisTool.WIDE_ROADS, 10, 8, 10, 12).apply();
    stroke(MicropolisTool.WIRE, 8, 10, 12, 10).apply();

    assertThat(new int[] {tile(9, 10), tile(10, 10), tile(11, 10)})
        .containsExactly(LHPOWER, WIDE_VROADPOWER, LHPOWER);
  }

  @Test
  void leavesTheRoadBesideTheCrossingStraight() {
    stroke(MicropolisTool.WIDE_ROADS, 8, 10, 12, 10).apply();
    stroke(MicropolisTool.WIRE, 10, 8, 10, 12).apply();

    assertThat(new int[] {tile(9, 10), tile(11, 10)}).containsOnly(WIDE_ROADS);
  }

  @Test
  void costsWhatAPieceOfPowerLineCosts() {
    TownFixture.build(city, MicropolisTool.WIDE_ROADS, 10, 10);
    int funds = city.getBudget().getTotalFunds();
    TownFixture.build(city, MicropolisTool.WIRE, 10, 10);

    assertThat(funds - city.getBudget().getTotalFunds()).isEqualTo(5);
  }

  @Test
  void doesNotCrossAJunction() {
    stroke(MicropolisTool.WIDE_ROADS, 8, 10, 12, 10).apply();
    stroke(MicropolisTool.WIDE_ROADS, 10, 8, 10, 12).apply();
    int junction = tile(10, 10);
    TownFixture.build(city, MicropolisTool.WIRE, 10, 10);

    assertThat(tile(10, 10)).isEqualTo(junction);
  }

  @Test
  void marksNoGapWhereTheLineCrossesTheRoad() {
    stroke(MicropolisTool.WIDE_ROADS, 8, 10, 12, 10).apply();

    assertThat(stroke(MicropolisTool.WIRE, 10, 8, 10, 12).getPreview().getBlocked()).isEmpty();
  }

  @Test
  void continuesUnderWaterFromTheCrossing() {
    city.getCityMap().setTile(10, 10, WIDE_VROADPOWER);
    city.getCityMap().setTile(11, 10, RIVER);
    TownFixture.build(city, MicropolisTool.WIRE, 11, 10);

    assertThat(tile(11, 10)).isEqualTo(VPOWER);
  }
}
