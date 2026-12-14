package micropolisj.gui.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.awt.Graphics2D;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.UIManager;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.MapState;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

class OverlayMapViewTest {

  private static final char RESIDENTIAL_CENTER = 244;

  /** Defined in tiles.rc, but without an image. */
  private static final char TILE_WITHOUT_IMAGE = 111;

  @Test
  void marksPoweredZonesInThePowerOverlay() {
    Micropolis city = new Micropolis(new Random(1));
    city.getCityMap().setTile(2, 2, RESIDENTIAL_CENTER);
    city.getCityMap().setTilePower(2, 2, /* power= */ true);
    OverlayMapView view = CityPanels.overlayMapView(city);
    view.setMapState(MapState.POWER_OVERLAY);
    view.setSize(view.getPreferredSize());
    BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, 16, 16);

    view.paint(graphics);
    graphics.dispose();

    // three pixels per tile
    assertThat(image.getRGB(2 * 3, 2 * 3)).isEqualTo(0xffff0000);
  }

  private static BufferedImage painted(OverlayMapView view) {
    view.setSize(view.getPreferredSize());
    BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, 16, 16);
    view.paint(graphics);
    graphics.dispose();
    return image;
  }

  // a window would have to be open for the focus itself, which no headless test has
  private static void focus(OverlayMapView view, int event) {
    FocusListener listener = view.getFocusListeners()[0];
    if (event == FocusEvent.FOCUS_GAINED) {
      listener.focusGained(new FocusEvent(view, event));
    } else {
      listener.focusLost(new FocusEvent(view, event));
    }
  }

  @Test
  void showsAFocusRingWhileItHasTheFocus() {
    OverlayMapView view = CityPanels.overlayMapView(new Micropolis(new Random(1)));

    focus(view, FocusEvent.FOCUS_GAINED);

    assertThat(painted(view).getRGB(0, 0))
        .isEqualTo(UIManager.getColor("Component.focusColor").getRGB());
  }

  @Test
  void dropsTheFocusRingWithTheFocus() {
    OverlayMapView view = CityPanels.overlayMapView(new Micropolis(new Random(1)));
    focus(view, FocusEvent.FOCUS_GAINED);

    focus(view, FocusEvent.FOCUS_LOST);

    assertThat(painted(view).getRGB(0, 0))
        .isNotEqualTo(UIManager.getColor("Component.focusColor").getRGB());
  }

  @Test
  void takesTheKeyboardFocusSoThatItsKeysWork() {
    assertThat(CityPanels.overlayMapView(new Micropolis(new Random(1))).isFocusable()).isTrue();
  }

  @Test
  void paintsTilesThatHaveNoImage() {
    Micropolis city = new Micropolis(new Random(1));
    city.getCityMap().setTile(2, 2, TILE_WITHOUT_IMAGE);
    OverlayMapView view = CityPanels.overlayMapView(city);
    view.setSize(view.getPreferredSize());
    BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, 16, 16);

    assertThatNoException().isThrownBy(() -> view.paint(graphics));
  }
}
