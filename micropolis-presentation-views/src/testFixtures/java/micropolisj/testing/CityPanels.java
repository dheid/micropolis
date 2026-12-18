package micropolisj.testing;

import java.awt.Dimension;
import javax.swing.JComponent;
import javax.swing.JPanel;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.minimap.MiniMapLayout;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.views.panel.GraphsPane;
import micropolisj.subsystem.platform.Spacing;

/** The panels and dialogs of a city, built from its parts as the main window does. */
public final class CityPanels {

  private static final int STAND_IN_WIDTH = 240;
  private static final int STAND_IN_HEIGHT = 200;

  private CityPanels() {}

  /**
   * A panel of the evaluation's size for the side panel tests: the evaluation itself is Compose and
   * lives in the compose module.
   */
  public static JComponent evaluationStandIn() {
    JPanel panel = new JPanel();
    panel.setPreferredSize(
        new Dimension(Spacing.length(STAND_IN_WIDTH), Spacing.length(STAND_IN_HEIGHT)));
    return panel;
  }

  public static GraphsPane graphsPane(City city) {
    return new GraphsPane(city.getHistory(), city.getCityEvents());
  }

  public static NotificationBoard notificationBoard(City city) {
    return new NotificationBoard(city.getMapSource());
  }

  /**
   * A panel as large as the mini map, which Compose draws in the window module, for the layout
   * tests of the panels around it.
   */
  public static JComponent miniMapStandIn() {
    JPanel panel = new JPanel();
    panel.setPreferredSize(
        new Dimension(
            Spacing.length(MiniMapLayout.WIDTH),
            Spacing.length(MiniMapLayout.heightFor(120, 100))));
    return panel;
  }
}
