package micropolisj.gui.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.MapState;
import org.junit.jupiter.api.Test;

class OverlayMapViewTest {

  private static final char RESIDENTIAL_CENTER = 244;

  @Test
  void marksPoweredZonesInThePowerOverlay() {
    Micropolis city = new Micropolis(new Random(1));
    city.setTile(2, 2, RESIDENTIAL_CENTER);
    city.setTilePower(2, 2, true);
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
}
