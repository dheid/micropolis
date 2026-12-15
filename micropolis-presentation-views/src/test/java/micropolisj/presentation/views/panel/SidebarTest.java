package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.GridBagLayout;
import java.util.Random;
import javax.swing.JScrollPane;
import micropolisj.gameplay.City;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;

class SidebarTest {
  private final City city = new City(new Random(1));
  private final MicropolisDrawingArea map = CityMaps.drawingArea(city);
  private final SpeedControls speed = new SpeedControls(chosen -> {});
  private final MiniMapPanel miniMap =
      new MiniMapPanel(city.getMapSource(), map, new JScrollPane(map));
  private final Sidebar sidebar =
      new Sidebar(
          new DemandButton(new DemandIndicator()),
          new StatusPanel(),
          speed,
          miniMap,
          new MessagesPane(),
          new NotificationPane(city.getMapSource()));

  @Test
  void keepsTheSpeedControlsAboveTheMiniMap() {
    GridBagLayout layout = (GridBagLayout) sidebar.getLayout();

    assertThat(layout.getConstraints(speed).gridy).isLessThan(layout.getConstraints(miniMap).gridy);
  }
}
