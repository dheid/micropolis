package micropolisj.presentation.views.panel;

import static com.google.common.base.Preconditions.checkNotNull;

import java.awt.Rectangle;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.event.ChangeListener;
import micropolisj.presentation.client.minimap.MiniMapViewport;
import micropolisj.presentation.client.minimap.ViewFrame;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.subsystem.render.ViewCentering;

/** The main map in its scroll pane, as the small map frames, moves and pans it. */
public final class MapScrollViewport implements MiniMapViewport {
  // suppliers instead of the Swing components: the view keeps no reference to a mutable object
  private final IntSupplier tileWidth;
  private final Supplier<JViewport> viewport;
  private final Supplier<JScrollBar> horizontalBar;
  private final Supplier<JScrollBar> verticalBar;

  public MapScrollViewport(MicropolisDrawingArea map, JScrollPane scroll) {
    checkNotNull(map);
    checkNotNull(scroll);
    tileWidth = map::getTileWidth;
    viewport = scroll::getViewport;
    horizontalBar = scroll::getHorizontalScrollBar;
    verticalBar = scroll::getVerticalScrollBar;
  }

  @Override
  public ViewFrame frame() {
    Rectangle shown = viewport.get().getViewRect();
    double tile = tileWidth.getAsInt();
    return new ViewFrame(shown.x / tile, shown.y / tile, shown.width / tile, shown.height / tile);
  }

  @Override
  public void centerOn(double tileX, double tileY) {
    int tile = tileWidth.getAsInt();
    ViewCentering.centerOn(viewport.get(), (int) (tileX * tile), (int) (tileY * tile));
  }

  // setting the value moves at once, so there is no animation that "reduce motion" would have to
  // stop
  @Override
  public void pan(int directionX, int directionY, boolean wholeScreen) {
    move(horizontalBar.get(), directionX, wholeScreen);
    move(verticalBar.get(), directionY, wholeScreen);
  }

  private static void move(JScrollBar bar, int direction, boolean wholeScreen) {
    if (direction != 0) {
      int step = wholeScreen ? bar.getBlockIncrement(direction) : bar.getUnitIncrement(direction);
      bar.setValue(bar.getValue() + direction * step);
    }
  }

  @Override
  public Runnable subscribe(Runnable changed) {
    ChangeListener listener = event -> changed.run();
    viewport.get().addChangeListener(listener);
    return () -> viewport.get().removeChangeListener(listener);
  }
}
