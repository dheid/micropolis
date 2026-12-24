package micropolisj.presentation.client.forecast;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import org.junit.jupiter.api.Test;

class PlacementTest {
  private final City city = new ForecastTown().getCity();

  private ToolStroke parks(boolean straight) {
    ToolStroke stroke = MicropolisTool.PARK.beginStroke(city.getToolTarget(), 40, 40);
    stroke.dragTo(44, 42);
    stroke.setStraight(straight);
    return stroke;
  }

  @Test
  void repeatsADraggedStroke() {
    ToolStroke stroke = parks(/* straight= */ false);

    assertThat(Placement.from(stroke).strokeOn(city.getToolTarget()).getBounds())
        .isEqualTo(stroke.getBounds());
  }

  @Test
  void repeatsAStraightStroke() {
    ToolStroke stroke = parks(/* straight= */ true);

    assertThat(Placement.from(stroke).strokeOn(city.getToolTarget()).getBounds())
        .isEqualTo(stroke.getBounds());
  }
}
