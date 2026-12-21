package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/**
 * The city is told once per applied action that the grid may have changed, and only if the action
 * touched a tile that conducts, before or after, so that the rule POWER_FLOWS_AT_ONCE scans once
 * per action and not for a road or a park.
 */
class GridChangeNotificationTest {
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
  void aDraggedLineOfWireIsOneNotification() {
    strokeOf(MicropolisTool.WIRE, TO_X).apply();

    assertThat(target.getNotifications()).isEqualTo(1);
  }

  @Test
  void aSingleWireIsOneNotification() {
    strokeOf(MicropolisTool.WIRE, FROM_X).apply();

    assertThat(target.getNotifications()).isEqualTo(1);
  }

  @Test
  void aPowerPlantIsOneNotification() {
    strokeOf(MicropolisTool.POWERPLANT, FROM_X).apply();

    assertThat(target.getNotifications()).isEqualTo(1);
  }

  @Test
  void aZoneIsOneNotification() {
    strokeOf(MicropolisTool.RESIDENTIAL, FROM_X).apply();

    assertThat(target.getNotifications()).isEqualTo(1);
  }

  @Test
  void bulldozingAWireIsOneNotification() {
    city.getCityMap().setTile(FROM_X, Y, LHPOWER);

    strokeOf(MicropolisTool.BULLDOZER, FROM_X).apply();

    assertThat(target.getNotifications()).isEqualTo(1);
  }

  @Test
  void aRoadOverAWireIsOneNotification() {
    city.getCityMap().setTile(FROM_X, Y, LHPOWER);

    strokeOf(MicropolisTool.ROADS, FROM_X).apply();

    assertThat(target.getNotifications()).isEqualTo(1);
  }
}
