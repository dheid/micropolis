package micropolisj.gui.input;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.util.concurrent.Uninterruptibles;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import micropolisj.engine.Micropolis;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The map is larger than the view, which starts in its middle. */
class MapPanKeysTest {

  private static final Point START = new Point(500, 500);

  // Swing delivers the resize events of the layout on the event thread, so everything happens there
  private static Point positionAfter(String keys) throws ExecutionException {
    FutureTask<Point> task = new FutureTask<>(() -> press(keys));
    SwingUtilities.invokeLater(task);
    return Uninterruptibles.getUninterruptibly(task);
  }

  private static Point positionAfterPressingOnAnotherView(String keys) throws ExecutionException {
    FutureTask<Point> task = new FutureTask<>(() -> pressOnAnotherView(keys));
    SwingUtilities.invokeLater(task);
    return Uninterruptibles.getUninterruptibly(task);
  }

  private static Point pressOnAnotherView(String keys) {
    MicropolisDrawingArea map = CityPanels.drawingArea(new Micropolis(new Random(1)));
    JScrollPane scroll = new JScrollPane(map);
    scroll.setBorder(null);
    scroll.setSize(320, 240);
    scroll.doLayout();
    scroll.getViewport().doLayout();
    JComponent other = new JPanel();
    ContentShortcuts.bindPan(other, scroll);
    Object name = other.getInputMap(JComponent.WHEN_FOCUSED).get(KeyStroke.getKeyStroke(keys));
    other.getActionMap().get(name).actionPerformed(new ActionEvent(other, 0, keys));
    return scroll.getViewport().getViewPosition();
  }

  private static Point press(String keys) {
    MicropolisDrawingArea map = CityPanels.drawingArea(new Micropolis(new Random(1)));
    JScrollPane scroll = new JScrollPane(map);
    // without border and scroll bars, whose widths depend on the theme, the view is the whole pane
    scroll.setBorder(null);
    scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
    scroll.setSize(320, 240);
    scroll.doLayout();
    scroll.getViewport().doLayout();
    scroll.getViewport().setViewPosition(START);
    ContentShortcuts.bindPan(map, scroll);
    Object name = map.getInputMap(JComponent.WHEN_FOCUSED).get(KeyStroke.getKeyStroke(keys));
    Action action = map.getActionMap().get(name);
    action.actionPerformed(new ActionEvent(map, 0, keys));
    return new Point(
        scroll.getViewport().getViewPosition().x - START.x,
        scroll.getViewport().getViewPosition().y - START.y);
  }

  @ParameterizedTest
  @CsvSource({
    "LEFT, -1, 0",
    "RIGHT, 1, 0",
    "UP, 0, -1",
    "DOWN, 0, 1",
    "KP_LEFT, -1, 0",
    "KP_DOWN, 0, 1"
  })
  void movesByAFewTilesWithTheArrows(String keys, int x, int y) throws ExecutionException {
    // three tiles of 16 pixels
    assertThat(positionAfter(keys)).isEqualTo(new Point(x * 48, y * 48));
  }

  @ParameterizedTest
  @CsvSource({"shift LEFT, -1, 0", "shift RIGHT, 1, 0", "shift UP, 0, -1", "shift DOWN, 0, 1"})
  void movesByAScreenWithShiftAndTheArrows(String keys, int x, int y) throws ExecutionException {
    assertThat(positionAfter(keys)).isEqualTo(new Point(x * 320, y * 240));
  }

  /** The mini map takes the same keys for the view of the map it shows a part of. */
  @Test
  void movesTheViewWhileAnotherViewHasTheFocus() throws ExecutionException {
    assertThat(positionAfterPressingOnAnotherView("RIGHT")).isEqualTo(new Point(48, 0));
  }
}
