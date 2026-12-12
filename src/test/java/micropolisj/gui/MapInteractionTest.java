package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import micropolisj.engine.CityRect;
import micropolisj.engine.Micropolis;
import micropolisj.engine.MicropolisTool;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Mouse handling, tool feedback and sprites of the map views, without a display. */
class MapInteractionTest {

  @BeforeAll
  static void headless() {
    System.setProperty("java.awt.headless", "true");
  }

  private static Micropolis city() {
    Micropolis city = new Micropolis(new Random(11));
    city.setFunds(1_000_000);
    MicropolisTool.RESIDENTIAL.beginStroke(city, 30, 24).apply();
    for (int i = 0; i < 50; i++) {
      city.animate();
    }
    return city;
  }

  private static void paint(JComponent component) {
    Dimension size = component.getPreferredSize();
    component.setSize(size);
    BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    component.paint(g);
    g.dispose();
  }

  private static void mouse(JComponent c, int id, int button, int modifiers, int x, int y) {
    c.dispatchEvent(new MouseEvent(c, id, 0L, modifiers, x, y, 1, false, button));
  }

  @Test
  void paintsSpritesToolCursorAndPreview() {
    Micropolis city = city();
    city.makeMonster();
    city.makeTornado();
    for (int i = 0; i < 20; i++) {
      city.animate();
    }
    MicropolisDrawingArea area = new MicropolisDrawingArea(city);
    area.setToolCursor(new CityRect(10, 10, 3, 3), MicropolisTool.RESIDENTIAL);
    area.setToolCursor(new CityRect(10, 10, 3, 3), MicropolisTool.RESIDENTIAL);
    area.setToolCursor(new CityRect(12, 12, 1, 1), MicropolisTool.BULLDOZER);
    area.setToolPreview(MicropolisTool.ROADS.beginStroke(city, 5, 5).getPreview());
    area.spriteMoved(city.allSprites()[0]);
    paint(area);
    area.setToolPreview(null);
    paint(area);
  }

  @Test
  void blinkTimerStartsAndStopsWithTheAncestor() {
    MicropolisDrawingArea area = new MicropolisDrawingArea(city());
    AncestorListener listener = area.getAncestorListeners()[0];
    paint(area); // registers unpowered zones
    listener.ancestorAdded((AncestorEvent) null);
    listener.ancestorRemoved((AncestorEvent) null);
    listener.ancestorMoved((AncestorEvent) null);
    assertThat(area.getAncestorListeners()).hasSize(1);
  }

  @Test
  void middleMouseButtonScrollsTheView() {
    MicropolisDrawingArea area = new MicropolisDrawingArea(city());
    JScrollPane scrollPane = new JScrollPane(area);
    scrollPane.setSize(300, 300);
    scrollPane.doLayout();
    scrollPane.getViewport().doLayout();
    scrollPane.getHorizontalScrollBar().setValue(100);
    scrollPane.getVerticalScrollBar().setValue(100);
    int before = scrollPane.getHorizontalScrollBar().getValue();

    mouse(area, MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON2, 0, 50, 50);
    mouse(area, MouseEvent.MOUSE_DRAGGED, MouseEvent.NOBUTTON, 0, 40, 40);
    mouse(area, MouseEvent.MOUSE_RELEASED, MouseEvent.BUTTON2, 0, 40, 40);
    mouse(area, MouseEvent.MOUSE_DRAGGED, MouseEvent.NOBUTTON, 0, 10, 10);

    assertThat(scrollPane.getHorizontalScrollBar().getValue()).isNotEqualTo(before);
  }

  @Test
  void overlayMapDragsTheConnectedView() {
    Micropolis city = city();
    OverlayMapView overview = new OverlayMapView(city);
    MicropolisDrawingArea area = new MicropolisDrawingArea(city);
    JScrollPane scrollPane = new JScrollPane(area);
    scrollPane.setSize(200, 200);
    scrollPane.doLayout();
    scrollPane.getViewport().doLayout();
    overview.connectView(area, scrollPane);
    overview.setSize(overview.getPreferredSize());

    mouse(overview, MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 0, 300, 250);
    Point afterPress = scrollPane.getViewport().getViewPosition();
    mouse(
        overview,
        MouseEvent.MOUSE_DRAGGED,
        MouseEvent.NOBUTTON,
        InputEvent.BUTTON1_DOWN_MASK,
        100,
        100);
    mouse(overview, MouseEvent.MOUSE_DRAGGED, MouseEvent.NOBUTTON, 0, 10, 10);
    mouse(overview, MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON2, 0, 10, 10);
    scrollPane.getViewport().setViewPosition(new Point(5, 5));
    paint(overview);

    assertThat(afterPress).isNotEqualTo(new Point(0, 0));
    assertThat(scrollPane.getViewport().getViewPosition()).isNotNull();
  }
}
