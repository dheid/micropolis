package micropolisj.gui.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Random;
import java.util.stream.Stream;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.gui.platform.InterfaceLook;
import micropolisj.gui.platform.InterfaceTheme;
import micropolisj.testing.CityPanels;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The panes follow a theme that is switched while they are shown. */
class ThemedPanesTest {

  @AfterEach
  void restoreTheDefaultTheme() {
    InterfaceLook.apply(InterfaceTheme.LIGHT);
  }

  private static Stream<JLabel> labels(Component component) {
    if (component instanceof JLabel label) {
      return Stream.of(label);
    }
    return component instanceof Container container
        ? Stream.of(container.getComponents()).flatMap(ThemedPanesTest::labels)
        : Stream.empty();
  }

  private static Color headerAfterSwitching(MicropolisMessage message) {
    Micropolis city = new Micropolis(new Random(3));
    NotificationPane pane = CityPanels.notificationPane(city);
    pane.showMessage(message, 10, 10);
    InterfaceLook.apply(InterfaceTheme.DARK);
    SwingUtilities.updateComponentTreeUI(pane);
    return labels(pane).findFirst().orElseThrow().getBackground();
  }

  @Test
  void disasterHeadersKeepTheAlertColorOfTheTheme() {
    Color header = headerAfterSwitching(MicropolisMessage.FIRE_REPORT);

    assertThat(header).isEqualTo(UIManager.getColor("Micropolis.notification.alert.background"));
  }

  @Test
  void populationHeadersKeepTheMilestoneColorOfTheTheme() {
    Color header = headerAfterSwitching(MicropolisMessage.POP_2K_REACHED);

    assertThat(header)
        .isEqualTo(UIManager.getColor("Micropolis.notification.milestone.background"));
  }

  private static ReleaseProbe discardedAfterSwitching() {
    Micropolis city = new Micropolis(new Random(3));
    NotificationPane pane = CityPanels.notificationPane(city);
    pane.showMessage(MicropolisMessage.FIRE_REPORT, 10, 10);
    InterfaceLook.apply(InterfaceTheme.DARK);
    SwingUtilities.updateComponentTreeUI(pane);
    pane.dispose();
    return new ReleaseProbe(pane);
  }

  @Test
  void aPaneDiscardedAfterSwitchingIsReleased() {
    assertThat(discardedAfterSwitching().isReleased()).isTrue();
  }

  @Test
  void graphIsDrawnOnTheBackgroundOfTheTheme() {
    Micropolis city = new Micropolis(new Random(3));
    GraphArea graph = new GraphArea(city::getHistory, () -> false, Map.of());
    graph.setSize(300, 100);
    new JPanel().add(graph); // the bevel border takes its shades from the parent
    graph.setSize(300, 100);
    BufferedImage image = new BufferedImage(300, 100, BufferedImage.TYPE_INT_RGB);
    InterfaceLook.apply(InterfaceTheme.DARK);

    Graphics2D g = image.createGraphics();
    g.setClip(0, 0, 300, 100);
    graph.printAll(g);
    g.dispose();

    assertThat(new Color(image.getRGB(150, 5)))
        .isEqualTo(UIManager.getColor("Micropolis.graph.background"));
  }
}
