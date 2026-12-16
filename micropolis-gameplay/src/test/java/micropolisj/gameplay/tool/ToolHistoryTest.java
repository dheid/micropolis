package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** Taking strokes back and applying them again. */
class ToolHistoryTest {

  private static final int X = 30;
  private static final int Y = 30;
  private static final int FUNDS = 10_000;
  private static final int ROAD_COST = 10;
  private static final int LIMIT = 10;

  private final City city = TownFixture.flatCity(1);
  private final ToolHistory history = new ToolHistory(LIMIT);

  ToolHistoryTest() {
    city.getBudget().setTotalFunds(FUNDS);
  }

  private void buildRoad(int x) {
    history.apply(MicropolisTool.ROADS.beginStroke(city.getToolTarget(), x, Y));
  }

  @Test
  void applyReturnsTheResultOfTheStroke() {
    ToolResult result = history.apply(MicropolisTool.ROADS.beginStroke(city.getToolTarget(), X, Y));

    assertThat(result).isEqualTo(ToolResult.SUCCESS);
  }

  @Test
  void undoRestoresTheTiles() {
    buildRoad(X);

    history.undo(city.getToolTarget());

    assertThat(city.getToolTarget().getTile(X, Y)).isEqualTo(DIRT);
  }

  @Test
  void undoRefundsTheCost() {
    buildRoad(X);

    history.undo(city.getToolTarget());

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(FUNDS);
  }

  @Test
  void redoBuildsAgain() {
    buildRoad(X);
    char road = city.getToolTarget().getTile(X, Y);
    history.undo(city.getToolTarget());

    history.redo(city.getToolTarget());

    assertThat(city.getToolTarget().getTile(X, Y)).isEqualTo(road);
  }

  @Test
  void redoChargesAgain() {
    buildRoad(X);
    history.undo(city.getToolTarget());

    history.redo(city.getToolTarget());

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(FUNDS - ROAD_COST);
  }

  @Test
  void redoIsRefusedWithoutFunds() {
    buildRoad(X);
    history.undo(city.getToolTarget());
    city.getBudget().setTotalFunds(0);

    assertThat(history.redo(city.getToolTarget())).isFalse();
  }
}
