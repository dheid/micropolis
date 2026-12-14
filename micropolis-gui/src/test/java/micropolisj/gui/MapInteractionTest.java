package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Random;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import micropolisj.engine.City;
import micropolisj.engine.map.CityRect;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.gui.render.OverlayMapView;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** Mouse handling, tool feedback and sprites of the map views, without a display. */
class MapInteractionTest {

  private static City city() {
    City city = new City(new Random(11));
    city.getBudget().setTotalFunds(1_000_000);
    MicropolisTool.RESIDENTIAL.beginStroke(city.getToolTarget(), 30, 24).apply();
    for (int i = 0; i < 50; i++) {
      city.getSimulation().step().animate();
    }
    return city;
  }

  private static void paint(JComponent component) {
    picture(component);
  }

  private static BufferedImage picture(JComponent component) {
    Dimension size = component.getPreferredSize();
    component.setSize(size);
    BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    component.paint(g);
    g.dispose();
    return image;
  }

  private static void mouse(JComponent c, int id, int button, int modifiers, int x, int y) {
    c.dispatchEvent(new MouseEvent(c, id, 0L, modifiers, x, y, 1, false, button));
  }

  @Test
  void paintsSpritesToolCursorAndPreview() {
    City city = city();
    city.getDisasters().monster();
    city.getDisasters().tornado();
    for (int i = 0; i < 20; i++) {
      city.getSimulation().step().animate();
    }
    MicropolisDrawingArea area = CityPanels.drawingArea(city);
    area.setToolCursor(new CityRect(10, 10, 3, 3), MicropolisTool.RESIDENTIAL, Set.of());
    area.setToolCursor(new CityRect(10, 10, 3, 3), MicropolisTool.RESIDENTIAL, Set.of());
    area.setToolCursor(new CityRect(12, 12, 1, 1), MicropolisTool.BULLDOZER, Set.of());
    area.setToolPreview(MicropolisTool.ROADS.beginStroke(city.getToolTarget(), 5, 5).getPreview());
    area.spriteMoved(city.getMapSource().sprites().get()[0]);

    assertThatCode(
            () -> {
              paint(area);
              area.setToolPreview(null);
              paint(area);
            })
        .doesNotThrowAnyException();
  }

  /** The keys mark their tile even where no tool says how the cursor should look. */
  @Test
  void theCursorIsVisibleWithoutATool() {
    City city = city();
    MicropolisDrawingArea area = CityPanels.drawingArea(city);
    ToolController tools =
        new ToolController(area, city::getToolTarget, city::getCityMap, new SilentEffects());

    tools.showAt(10, 10);

    // the frame of a tool that names no color of its own, three pixels before the tile
    assertThat(picture(area).getRGB(10 * 16 - 3, 10 * 16 - 3)).isEqualTo(0xffbf7900);
  }

  @Test
  void blinkTimerStartsAndStopsWithTheAncestor() {
    MicropolisDrawingArea area = CityPanels.drawingArea(city());
    AncestorListener listener = area.getAncestorListeners()[0];
    paint(area); // registers unpowered zones
    listener.ancestorAdded((AncestorEvent) null);
    listener.ancestorRemoved((AncestorEvent) null);
    listener.ancestorMoved((AncestorEvent) null);
    assertThat(area.getAncestorListeners()).hasSize(1);
  }

  private static JScrollPane connect(OverlayMapView overview, MicropolisDrawingArea area) {
    JScrollPane scrollPane = new JScrollPane(area);
    scrollPane.setSize(200, 200);
    scrollPane.doLayout();
    scrollPane.getViewport().doLayout();
    overview.connectView(area, scrollPane);
    overview.setSize(overview.getPreferredSize());
    return scrollPane;
  }

  @Test
  void overlayMapDragsTheConnectedView() {
    City city = city();
    OverlayMapView overview = CityPanels.overlayMapView(city);
    JScrollPane scrollPane = connect(overview, CityPanels.drawingArea(city));

    mouse(overview, MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 0, 300, 250);

    assertThat(scrollPane.getViewport().getViewPosition()).isNotEqualTo(new Point(0, 0));
  }

  @Test
  void overlayMapIgnoresOtherMouseButtons() {
    City city = city();
    OverlayMapView overview = CityPanels.overlayMapView(city);
    JScrollPane scrollPane = connect(overview, CityPanels.drawingArea(city));
    scrollPane.getViewport().setViewPosition(new Point(5, 5));

    mouse(overview, MouseEvent.MOUSE_DRAGGED, MouseEvent.NOBUTTON, 0, 10, 10);
    mouse(overview, MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON2, 0, 10, 10);
    paint(overview);

    assertThat(scrollPane.getViewport().getViewPosition()).isEqualTo(new Point(5, 5));
  }
}
