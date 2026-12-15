package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.awt.Point;
import java.util.Random;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.game.PlayerView;
import micropolisj.presentation.client.game.PlayerViewState;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;

class ViewTrackerTest {
  @Test
  void reportsTheTileInTheMiddleOfTheVisibleArea() throws Exception {
    PlayerViewState state = new PlayerViewState();
    SwingUtilities.invokeAndWait(() -> {
      MicropolisDrawingArea map = CityMaps.drawingArea(new City(new Random(1)));
      JScrollPane scroll = new JScrollPane(map);
      scroll.getViewport().setExtentSize(new Dimension(160, 160));
      new ViewTracker(map, scroll, state).start();
      scroll.getViewport().setViewPosition(new Point(160, 320));
    });

    PlayerView view = state.getView();
    assertThat(new int[] {view.centerX(), view.centerY()}).isEqualTo(new int[] {15, 25});
  }
}
