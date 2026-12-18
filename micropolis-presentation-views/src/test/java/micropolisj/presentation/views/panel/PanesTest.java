package micropolisj.presentation.views.panel;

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
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.testing.CityPanels;
import micropolisj.testing.CityReplacement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Graph and message panes rendered without a display. */
class PanesTest {

  @BeforeAll
  static void headless() {
    System.setProperty("java.awt.headless", "true");
    Locale.setDefault(Locale.ENGLISH);
  }

  private static City city() {
    City city = new City(new Random(3));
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
  void graphsPanePaintsAndSwitchesPeriodAndData() {
    City city = city();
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
    assertThat(pane.isVisible()).isTrue();
  }
}
