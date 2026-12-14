package micropolisj.gui.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.MapState;
import org.junit.jupiter.api.Test;

class OverlayMapViewTest {

  private static final char RESIDENTIAL_CENTER = 244;

  /** Defined in tiles.rc, but without an image. */
  private static final char TILE_WITHOUT_IMAGE = 111;

  @Test
  void marksPoweredZonesInThePowerOverlay() {
    Micropolis city = new Micropolis(new Random(1));
    city.setTile(2, 2, RESIDENTIAL_CENTER);
    city.setTilePower(2, 2, /* power= */ true);
    OverlayMapView view = new OverlayMapView(city);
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

  @Test
  void paintsTilesThatHaveNoImage() {
    Micropolis city = new Micropolis(new Random(1));
    city.setTile(2, 2, TILE_WITHOUT_IMAGE);
    OverlayMapView view = new OverlayMapView(city);
    view.setSize(view.getPreferredSize());
    BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, 16, 16);

    assertThatNoException().isThrownBy(() -> view.paint(graphics));
  }
}
