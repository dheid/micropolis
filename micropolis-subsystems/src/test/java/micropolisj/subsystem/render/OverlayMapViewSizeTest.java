package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.JScrollPane;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;

/** The mini map fits into the room it is given, as in the narrow side panel. */
class OverlayMapViewSizeTest {

  private static final char RESIDENTIAL_CENTER = 244;

  private static BufferedImage paintedPowerOverlay(City city, int width, int height) {
    OverlayMapView view = CityMaps.overlayMapView(city);
    view.setMapState(MapState.POWER_OVERLAY);
    view.setSize(width, height);
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, width, height);
    view.paint(graphics);
    graphics.dispose();
    return image;
  }

  private static City cityWithPoweredZoneAt(int x, int y) {
    City city = new City(new Random(1));
    city.getCityMap().setTile(x, y, RESIDENTIAL_CENTER);
    city.getCityMap().setTilePower(x, y, /* power= */ true);
    return city;
  }

  @Test
  void shrinksTheCityIntoASmallerView() {
    BufferedImage image = paintedPowerOverlay(cityWithPoweredZoneAt(118, 98), 180, 150);

    // half the size: one and a half pixels per tile
    assertThat(image.getRGB(118 * 3 / 2, 98 * 3 / 2)).isEqualTo(0xffff0000);
  }

  @Test
  void keepsTheTileSizeInALargerView() {
    BufferedImage image = paintedPowerOverlay(cityWithPoweredZoneAt(2, 2), 720, 600);

    // twice the size would put the zone of tile 2 x 2 at pixel 12
    assertThat(image.getRGB(2 * 6 + 5, 2 * 6 + 5)).isNotEqualTo(0xffff0000);
  }

  @Test
  void prefersTheGivenWidthWithTheProportionsOfTheCity() {
    OverlayMapView view = CityMaps.overlayMapView(new City(new Random(1)));

    view.preferWidth(240);

    assertThat(view.getPreferredSize()).isEqualTo(new Dimension(240, 200));
  }

  @Test
  void movesTheMapToTheClickedPlaceOfTheShrunkenView() {
    City city = new City(new Random(1));
    MicropolisDrawingArea area = CityMaps.drawingArea(city);
    JScrollPane scrollPane = new JScrollPane(area);
    scrollPane.setSize(200, 200);
    scrollPane.doLayout();
    scrollPane.getViewport().doLayout();
    OverlayMapView view = CityMaps.overlayMapView(city);
    view.connectView(area, scrollPane);
    view.setSize(180, 150);

    view.dispatchEvent(new MouseEvent(view, MouseEvent.MOUSE_PRESSED, 0, 0, 90, 75, 1, false, 1));

    // tile 60 x 50 in the middle of the visible part
    Dimension extent = scrollPane.getViewport().getExtentSize();
    assertThat(scrollPane.getViewport().getViewPosition())
        .isEqualTo(
            new Point(
                60 * area.getTileWidth() - extent.width / 2,
                50 * area.getTileWidth() - extent.height / 2));
  }
}
