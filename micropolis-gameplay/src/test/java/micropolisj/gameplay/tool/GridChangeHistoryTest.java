package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** Taking back a wire and doing it again tell the city about the grid like the stroke itself. */
class GridChangeHistoryTest {
  private final City city = TownFixture.flatCity(1);
  private final GridChangeCounter target = new GridChangeCounter(city.getToolTarget());
  private final ToolHistory history = new ToolHistory(1);

  private void wireAndTakeItBack() {
    ToolStroke stroke = MicropolisTool.WIRE.beginStroke(target, 30, 30);
    stroke.dragTo(36, 30);
    history.apply(stroke);
    history.undo(target);
  }

  @Test
  void takingBackAWireIsOneNotification() {
    ToolStroke stroke = MicropolisTool.WIRE.beginStroke(target, 30, 30);
    stroke.dragTo(36, 30);
    history.apply(stroke);
    int before = target.getNotifications();

    history.undo(target);

    assertThat(target.getNotifications() - before).isEqualTo(1);
  }

  @Test
  void doingAWireAgainIsOneNotification() {
    wireAndTakeItBack();
    int before = target.getNotifications();

    history.redo(target);

    assertThat(target.getNotifications() - before).isEqualTo(1);
  }
}
