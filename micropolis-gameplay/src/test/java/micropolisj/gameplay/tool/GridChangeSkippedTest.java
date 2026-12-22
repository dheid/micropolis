package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** An action that touches no tile that conducts, or does nothing, is no notification. */
class GridChangeSkippedTest {
  private static final int FROM_X = 30;
  private static final int TO_X = 36;
  private static final int Y = 30;

  private final City city = TownFixture.flatCity(1);
  private final GridChangeCounter target = new GridChangeCounter(city.getToolTarget());

  private ToolStroke strokeOf(MicropolisTool tool, int toX) {
    ToolStroke stroke = tool.beginStroke(target, FROM_X, Y);
    stroke.dragTo(toX, Y);
    return stroke;
  }

  @Test
  void aRoadOverDirtIsNoNotification() {
    strokeOf(MicropolisTool.ROADS, TO_X).apply();

    assertThat(target.getNotifications()).isZero();
  }

  @Test
  void aParkIsNoNotification() {
    strokeOf(MicropolisTool.PARK, FROM_X).apply();

    assertThat(target.getNotifications()).isZero();
  }

  @Test
  void aStrokeTheCityCannotPayForIsNoNotification() {
    city.getBudget().setTotalFunds(0);

    strokeOf(MicropolisTool.WIRE, TO_X).apply();

    assertThat(target.getNotifications()).isZero();
  }

  @Test
  void takingBackARoadOverDirtIsNoNotification() {
    ToolHistory history = new ToolHistory(1);
    history.apply(strokeOf(MicropolisTool.ROADS, TO_X));
    history.undo(target);

    assertThat(target.getNotifications()).isZero();
  }
}
