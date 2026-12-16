package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** Which strokes the history keeps, and for how long. */
class ToolHistoryLimitTest {

  private static final int X = 30;
  private static final int Y = 30;
  private static final int FUNDS = 10_000;
  private static final int LIMIT = 2;

  private final City city = TownFixture.flatCity(1);
  private final ToolHistory history = new ToolHistory(LIMIT);

  ToolHistoryLimitTest() {
    city.getBudget().setTotalFunds(FUNDS);
  }

  private void buildRoad(int x) {
    history.apply(MicropolisTool.ROADS.beginStroke(city.getToolTarget(), x, Y));
  }

  @Test
  void undoWithoutEditsDoesNothing() {
    assertThat(history.undo(city.getToolTarget())).isFalse();
  }

  @Test
  void aFailedStrokeIsNotRecorded() {
    city.getBudget().setTotalFunds(0);
    buildRoad(X);

    assertThat(history.canUndo()).isFalse();
  }

  @Test
  void aNewEditDropsTheRedo() {
    buildRoad(X);
    history.undo(city.getToolTarget());

    buildRoad(X + 2);

    assertThat(history.canRedo()).isFalse();
  }

  @Test
  void keepsOnlyTheNewestEdits() {
    buildRoad(X);
    buildRoad(X + 2);
    buildRoad(X + 4);
    history.undo(city.getToolTarget());
    history.undo(city.getToolTarget());

    assertThat(history.undo(city.getToolTarget())).isFalse();
  }

  @Test
  void clearForgetsAllEdits() {
    buildRoad(X);

    history.clear();

    assertThat(history.canUndo()).isFalse();
  }

  @Test
  void aStrokeBeyondTheCityIsNotRecorded() {
    history.apply(MicropolisTool.STADIUM.beginStroke(city.getToolTarget(), 0, 0));

    assertThat(history.canUndo()).isFalse();
  }
}
