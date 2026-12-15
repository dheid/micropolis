package micropolisj.presentation.views.dialog;

import static micropolisj.presentation.views.dialog.NewCityPanelTest.find;

import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.util.Random;
import javax.swing.SwingUtilities;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.subsystem.render.OverlayMapView;
import micropolisj.testing.CityPanels;

/** A {@link NewCityPanel} laid out at its preferred size, to ask where its parts ended up. */
final class LaidOutNewCity {
  @Getter(AccessLevel.PACKAGE)
  private final NewCityPanel panel;

  LaidOutNewCity(boolean showCancelOption) {
    panel =
        new NewCityPanel(
            showCancelOption,
            GameLevel.MIN_LEVEL,
            CityPanels.generatedMaps(() -> new City(new Random(1)), city -> {}),
            new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, () -> {}),
            address -> true);
    panel.setSize(panel.getPreferredSize());
    layOut(panel);
  }

  private static void layOut(Container root) {
    root.doLayout();
    for (Component c : root.getComponents()) {
      if (c instanceof Container container) {
        layOut(container);
      }
    }
  }

  Rectangle bounds(Component c) {
    return SwingUtilities.convertRectangle(c.getParent(), c.getBounds(), panel);
  }

  Rectangle button(String key) {
    return bounds((Component) NewCityPanelTest.button(panel, key));
  }

  Rectangle arrow(String key) {
    return bounds(NewCityPanelTest.arrow(panel, key));
  }

  Rectangle preview() {
    return bounds(find(panel, OverlayMapView.class).get(0));
  }
}
