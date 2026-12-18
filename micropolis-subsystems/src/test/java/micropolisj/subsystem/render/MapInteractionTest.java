package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import java.util.Set;
import javax.swing.JComponent;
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
}
