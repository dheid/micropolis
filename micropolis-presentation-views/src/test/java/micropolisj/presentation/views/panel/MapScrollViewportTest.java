package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Point;
import java.lang.reflect.InvocationTargetException;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.minimap.ViewFrame;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MapScrollViewportTest {
  private static final int SIDE = 200;

  private final MicropolisDrawingArea map = CityMaps.drawingArea(new City(new Random(1)));
  private final JScrollPane scroll = scrollPaneOf(map);
  private final MapScrollViewport viewport = new MapScrollViewport(map, scroll);

  // layout events of the setup are delivered on the event thread later and would count as scrolls
  @BeforeEach
  void settle() throws InvocationTargetException, InterruptedException {
    SwingUtilities.invokeAndWait(() -> {});
  }

  private static JScrollPane scrollPaneOf(MicropolisDrawingArea map) {
    JScrollPane pane = new JScrollPane(map);
    pane.setSize(SIDE, SIDE);
    pane.doLayout();
    pane.getViewport().doLayout();
    return pane;
  }

  private Point position() {
    return scroll.getViewport().getViewPosition();
  }

  @Test
  void framesTheShownPartInTiles() {
    scroll.getViewport().setViewPosition(new Point(2 * map.getTileWidth(), map.getTileWidth()));

    ViewFrame frame = viewport.frame();

    assertThat(new Point((int) frame.x(), (int) frame.y())).isEqualTo(new Point(2, 1));
  }

  @Test
  void centersOnAPlaceInTiles() {
    viewport.centerOn(60, 50);

    assertThat(position())
        .isEqualTo(
            new Point(
                60 * map.getTileWidth() - scroll.getViewport().getExtentSize().width / 2,
                50 * map.getTileWidth() - scroll.getViewport().getExtentSize().height / 2));
  }

  @Test
  void staysInsideTheMapWhenCenteringAtTheEdge() {
    viewport.centerOn(0, 0);

    assertThat(position()).isEqualTo(new Point(0, 0));
  }

  @Test
  void panRightByTheUnitOfTheScrollBar() {
    viewport.pan(1, 0, /* wholeScreen= */ false);

    assertThat(position().x).isEqualTo(scroll.getHorizontalScrollBar().getUnitIncrement(1));
  }

  @Test
  void panDownByAWholeScreen() {
    viewport.pan(0, 1, /* wholeScreen= */ true);

    assertThat(position().y).isEqualTo(scroll.getVerticalScrollBar().getBlockIncrement(1));
  }

  @Test
  void panLeavesTheOtherDirectionAlone() {
    viewport.pan(1, 0, /* wholeScreen= */ false);

    assertThat(position().y).isZero();
  }

  @Test
  void reportsWhenTheViewScrolls() {
    AtomicInteger changes = new AtomicInteger();
    viewport.subscribe(changes::incrementAndGet);

    scroll.getViewport().setViewPosition(new Point(30, 20));

    assertThat(changes).hasValue(1);
  }

  @Test
  void stopsReportingWhenTheListenerLeaves() {
    AtomicInteger changes = new AtomicInteger();
    viewport.subscribe(changes::incrementAndGet).run();

    scroll.getViewport().setViewPosition(new Point(30, 20));

    assertThat(changes).hasValue(0);
  }
}
