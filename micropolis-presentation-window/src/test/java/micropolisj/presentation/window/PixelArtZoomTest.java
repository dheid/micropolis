package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Objects;
import java.util.Random;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuBar;
import javax.swing.JScrollPane;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.presentation.views.panel.DemandIndicator;
import micropolisj.presentation.views.panel.MiniMapPanel;
import micropolisj.subsystem.platform.InterfaceLook;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.subsystem.render.OverlayMapView;
import micropolisj.testing.CityMaps;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The pixel art around the map follows the interface size, as text and controls do. */
class PixelArtZoomTest {

  private static final char RESIDENTIAL_CENTER = 244;

  private final City city = new City(new Random(1));

  @BeforeEach
  void zoom() {
    InterfaceLook.zoom(2);
  }

  @AfterEach
  void restore() {
    InterfaceLook.zoom(1);
  }

  private static BufferedImage paint(JComponent component) {
    component.setSize(component.getPreferredSize());
    BufferedImage image =
        new BufferedImage(component.getWidth(), component.getHeight(), BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, component.getWidth(), component.getHeight());
    component.paint(graphics);
    graphics.dispose();
    return image;
  }

  @Test
  void enlargesTheDemandIndicator() {
    assertThat(new DemandIndicator().getPreferredSize()).isEqualTo(new Dimension(78, 94));
  }

  @Test
  void drawsTheDemandIndicatorEnlargedWithSharpPixels() {
    BufferedImage large = paint(new DemandIndicator());
    InterfaceLook.zoom(1);
    BufferedImage small = paint(new DemandIndicator());

    BufferedImage doubled = new BufferedImage(78, 94, BufferedImage.TYPE_INT_ARGB);
    for (int y = 0; y < 94; y++) {
      for (int x = 0; x < 78; x++) {
        doubled.setRGB(x, y, small.getRGB(x / 2, y / 2));
      }
    }

    assertThat(large.getRGB(0, 0, 78, 94, null, 0, 78))
        .isEqualTo(doubled.getRGB(0, 0, 78, 94, null, 0, 78));
  }

  @Test
  void enlargesTheMiniMap() {
    assertThat(CityMaps.overlayMapView(city).getPreferredSize()).isEqualTo(new Dimension(720, 600));
  }

  @Test
  void drawsTheMiniMapOverlaysEnlarged() {
    city.getCityMap().setTile(2, 2, RESIDENTIAL_CENTER);
    city.getCityMap().setTilePower(2, 2, /* power= */ true);
    OverlayMapView view = CityMaps.overlayMapView(city);
    view.setMapState(MapState.POWER_OVERLAY);

    // six pixels per tile
    assertThat(paint(view).getRGB(2 * 6 + 5, 2 * 6 + 5)).isEqualTo(0xffff0000);
  }

  @Test
  void movesTheMapToTheClickedPlaceOfTheEnlargedMiniMap() {
    MicropolisDrawingArea area = CityMaps.drawingArea(city);
    JScrollPane scrollPane = new JScrollPane(area);
    scrollPane.setSize(200, 200);
    scrollPane.doLayout();
    scrollPane.getViewport().doLayout();
    OverlayMapView view = CityMaps.overlayMapView(city);
    view.connectView(area, scrollPane);
    view.setSize(view.getPreferredSize());

    view.dispatchEvent(new MouseEvent(view, MouseEvent.MOUSE_PRESSED, 0, 0, 360, 300, 1, false, 1));

    // tile 60 x 50 in the middle of the visible part
    Dimension extent = scrollPane.getViewport().getExtentSize();
    assertThat(scrollPane.getViewport().getViewPosition())
        .isEqualTo(
            new Point(
                60 * area.getTileWidth() - extent.width / 2,
                50 * area.getTileWidth() - extent.height / 2));
  }

  @Test
  void enlargesTheOverlayLegend() {
    MicropolisDrawingArea area = CityMaps.drawingArea(city);
    MiniMapPanel miniMap = CityPanels.miniMapPanel(city, area, new JScrollPane(area));
    JMenuBar menus = Snapshot.parts(miniMap, JMenuBar.class).findFirst().orElseThrow();
    menus.getMenu(1).getItem(0).doClick();
    Icon legend =
        Snapshot.parts(miniMap, JLabel.class)
            .map(JLabel::getIcon)
            .filter(Objects::nonNull)
            .findFirst()
            .orElseThrow();
    int zoomed = legend.getIconWidth();
    InterfaceLook.zoom(1);

    assertThat(zoomed).isEqualTo(2 * legend.getIconWidth());
  }
}
