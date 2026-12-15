package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.awt.Color;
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
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.testing.CityMaps;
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
    MicropolisDrawingArea area = CityMaps.drawingArea(city);
    ToolCursorColors residential =
        new ToolCursorColors(new Color(0, 255, 0), new Color(0, 255, 0, 96));
    ToolCursorColors bulldozer =
        new ToolCursorColors(new Color(0xbf, 0x79, 0x00), new Color(0, 0, 0, 0));
    area.setToolCursor(new CityRect(10, 10, 3, 3), residential, Set.of());
    area.setToolCursor(new CityRect(10, 10, 3, 3), residential, Set.of());
    area.setToolCursor(new CityRect(12, 12, 1, 1), bulldozer, Set.of());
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

  @Test
  void blinkTimerStartsAndStopsWithTheAncestor() {
    MicropolisDrawingArea area = CityMaps.drawingArea(city());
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
    OverlayMapView overview = CityMaps.overlayMapView(city);
    JScrollPane scrollPane = connect(overview, CityMaps.drawingArea(city));

    mouse(overview, MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 0, 300, 250);

    assertThat(scrollPane.getViewport().getViewPosition()).isNotEqualTo(new Point(0, 0));
  }

  @Test
  void overlayMapIgnoresOtherMouseButtons() {
    City city = city();
    OverlayMapView overview = CityMaps.overlayMapView(city);
    JScrollPane scrollPane = connect(overview, CityMaps.drawingArea(city));
    scrollPane.getViewport().setViewPosition(new Point(5, 5));

    mouse(overview, MouseEvent.MOUSE_DRAGGED, MouseEvent.NOBUTTON, 0, 10, 10);
    mouse(overview, MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON2, 0, 10, 10);
    paint(overview);

    assertThat(scrollPane.getViewport().getViewPosition()).isEqualTo(new Point(5, 5));
  }
}
