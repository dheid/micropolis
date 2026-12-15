package micropolisj.presentation.views.input;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.Random;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;

/** A keyboard cursor on a map that is larger than the view showing a part of it. */
@Getter
final class CursorFixture {

  static final int VIEW_WIDTH = 320;
  static final int VIEW_HEIGHT = 240;

  private final MicropolisDrawingArea map = CityMaps.drawingArea(new City(new Random(1)));
  private final RecordingCursorTools tools = new RecordingCursorTools();
  private final MapCursor cursor = new MapCursor(map, tools);

  CursorFixture(int viewX, int viewY) {
    JScrollPane scroll = new JScrollPane(map);
    // without border and scroll bars, whose widths depend on the theme, the view is the whole pane
    scroll.setBorder(null);
    scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
    scroll.setSize(VIEW_WIDTH, VIEW_HEIGHT);
    scroll.doLayout();
    scroll.getViewport().doLayout();
    scroll.getViewport().setViewPosition(new Point(viewX, viewY));
  }

  Rectangle tile(int x, int y) {
    return map.getTileBounds(x, y);
  }

  boolean shows(int x, int y) {
    return map.getVisibleRect().contains(tile(x, y));
  }
}
