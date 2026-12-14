package micropolisj.gui.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;
import java.util.ResourceBundle;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.testing.CityPanels;
import micropolisj.testing.CityReplacement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Notification, graph and message panes rendered without a display. */
class PanesTest {

  @BeforeAll
  static void headless() {
    System.setProperty("java.awt.headless", "true");
    Locale.setDefault(Locale.ENGLISH);
  }

  private static Micropolis city() {
    Micropolis city = new Micropolis(new Random(3));
    city.getBudget().setTotalFunds(1_000_000);
    MicropolisTool.RESIDENTIAL.beginStroke(city.getToolTarget(), 30, 24).apply();
    for (int i = 0; i < 400; i++) {
      city.getSimulation().step().animate();
    }
    return city;
  }

  private static void layoutAll(Component c) {
    c.doLayout();
    if (c instanceof Container container) {
      for (Component child : container.getComponents()) {
        layoutAll(child);
      }
    }
  }

  private static void paint(JComponent component, int width, int height) {
    component.setSize(new Dimension(width, height));
    layoutAll(component);
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    component.printAll(g);
    g.dispose();
  }

  private static void clickAllButtons(Component c) {
    if (c instanceof AbstractButton button) {
      button.doClick();
    }
    if (c instanceof Container container) {
      for (Component child : container.getComponents()) {
        clickAllButtons(child);
      }
    }
  }

  @Test
  void notificationPaneStartsHidden() {
    assertThat(CityPanels.notificationPane(city()).isVisible()).isFalse();
  }

  @Test
  void notificationPaneShowsEveryMessage() {
    Micropolis city = city();
    NotificationPane pane = CityPanels.notificationPane(city);
    ResourceBundle bundle = ResourceBundle.getBundle("strings.CityMessages", Locale.getDefault());

    // only some messages open a notification
    assertThat(
            Arrays.stream(MicropolisMessage.values())
                .filter(message -> bundle.containsKey(message.name() + ".title"))
                .filter(message -> {
                  pane.setVisible(false);
                  pane.showMessage(message, 30, 24);
                  paint(pane, 400, 250);
                  return !pane.isVisible();
                }))
        .isEmpty();
  }

  @Test
  void notificationPaneShowsZoneStatus() {
    Micropolis city = city();
    NotificationPane pane = CityPanels.notificationPane(city);

    pane.showZoneStatus(30, 24, city.getZoneQuery().statusAt(30, 24));
    paint(pane, 400, 250);

    assertThat(pane.isVisible()).isTrue();
  }

  @Test
  void notificationPaneCanBeDismissed() {
    Micropolis city = city();
    NotificationPane pane = CityPanels.notificationPane(city);
    pane.showZoneStatus(30, 24, city.getZoneQuery().statusAt(30, 24));

    clickAllButtons(pane);

    assertThat(pane.isVisible()).isFalse();
  }

  @Test
  void graphsPanePaintsAndSwitchesPeriodAndData() {
    Micropolis city = city();
    GraphsPane pane = CityPanels.graphsPane(city);
    pane.censusChanged();
    paint(pane, 600, 300);
    clickAllButtons(pane);
    paint(pane, 600, 300);
    CityReplacement.show(pane, city());
    pane.cityMessage(MicropolisMessage.NEED_RES, null);
    pane.citySound(Sound.BUILD, new CityLocation(0, 0));
    pane.fundsChanged();
    pane.optionsChanged();
    paint(pane, 600, 300);
    assertThat(pane.isVisible()).isFalse();
  }
}
