package micropolisj.gui.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Locale;
import java.util.Random;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import micropolisj.engine.Micropolis;
import micropolisj.engine.ZoneStatus;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.tool.MicropolisTool;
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
    city.setFunds(1_000_000);
    MicropolisTool.RESIDENTIAL.beginStroke(city, 30, 24).apply();
    for (int i = 0; i < 400; i++) {
      city.animate();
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
  void notificationPaneShowsEveryMessage() {
    Micropolis city = city();
    NotificationPane pane = new NotificationPane(city);
    assertThat(pane.isVisible()).isFalse();
    java.util.ResourceBundle bundle = java.util.ResourceBundle.getBundle("strings.CityMessages");
    for (MicropolisMessage message : MicropolisMessage.values()) {
      if (!bundle.containsKey(message.name() + ".title")) {
        continue; // only some messages open a notification
      }
      pane.showMessage(city, message, 30, 24);
      assertThat(pane.isVisible()).as("%s", message).isTrue();
    }
    paint(pane, 400, 250);
  }

  @Test
  void notificationPaneShowsZoneStatusAndCanBeDismissed() {
    Micropolis city = city();
    NotificationPane pane = new NotificationPane(city);
    ZoneStatus status = city.queryZoneStatus(30, 24);
    pane.showZoneStatus(city, 30, 24, status);
    assertThat(pane.isVisible()).isTrue();
    paint(pane, 400, 250);
    clickAllButtons(pane);
    assertThat(pane.isVisible()).isFalse();
  }

  @Test
  void graphsPanePaintsAndSwitchesPeriodAndData() {
    Micropolis city = city();
    GraphsPane pane = new GraphsPane(city);
    pane.censusChanged();
    paint(pane, 600, 300);
    clickAllButtons(pane);
    paint(pane, 600, 300);
    pane.setEngine(city());
    pane.cityMessage(MicropolisMessage.NEED_RES, null);
    pane.citySound(Sound.BUILD, new CityLocation(0, 0));
    pane.fundsChanged();
    pane.optionsChanged();
    paint(pane, 600, 300);
    assertThat(pane.isVisible()).isFalse();
  }

  @Test
  void messagesPaneAppendsMessagesOnSeparateLines() {
    MessagesPane pane = new MessagesPane();
    pane.appendCityMessage(MicropolisMessage.NEED_RES);
    pane.appendCityMessage(MicropolisMessage.NEED_RES);
    assertThat(pane.getText()).contains("\n");
  }
}
