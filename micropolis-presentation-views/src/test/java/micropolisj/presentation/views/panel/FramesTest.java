package micropolisj.presentation.views.panel;

import static micropolisj.subsystem.platform.Snapshot.parts;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.UIManager;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** Frames around the panels are hairlines of the theme instead of bevels. */
class FramesTest {

  private static City city() {
    return new City(new Random(3));
  }

  private static Color leftEdge(JComponent component) {
    BufferedImage image = Snapshot.picture(component, new Dimension(300, 200));
    return new Color(image.getRGB(0, image.getHeight() / 2));
  }

  @Test
  void framesTheGraph() {
    GraphArea graph = new GraphArea(() -> city().getHistory(), () -> false, Map.of());

    assertThat(leftEdge(graph)).isEqualTo(UIManager.getColor("Component.borderColor"));
  }

  @Test
  void framesTheMiniMap() {
    MicropolisDrawingArea map = CityMaps.drawingArea(city());
    MiniMapPanel miniMap = CityPanels.miniMapPanel(city(), map, new JScrollPane(map));

    assertThat(leftEdge(miniMap)).isEqualTo(UIManager.getColor("Component.borderColor"));
  }

  @Test
  void drawsTheNotificationHeaderWithoutBevel() {
    City city = city();
    NotificationPane pane = CityPanels.notificationPane(city);
    pane.showMessage(MicropolisMessage.FIRE_REPORT, 10, 10);
    JLabel header = parts(pane, JLabel.class).findFirst().orElseThrow();

    BufferedImage image = Snapshot.picture(header, new Dimension(200, 30));

    assertThat(new Color(image.getRGB(0, 0))).isEqualTo(header.getBackground());
  }
}
