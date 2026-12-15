package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Point;
import java.lang.reflect.InvocationTargetException;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import org.junit.jupiter.api.Test;

class ZoomControllerTest {

  @Test
  void zoomingKeepsTheSpotUnderThePointerInPlace()
      throws InterruptedException, InvocationTargetException {
    GameFixture game = new GameFixture();
    MicropolisDrawingArea map = game.getMap();
    JScrollPane scroll = new JScrollPane(map);
    ZoomController zoom = new ZoomController(map, scroll, game.getSettings());

    SwingUtilities.invokeAndWait(() -> {
      map.selectTileSize(16);
      scroll.setSize(200, 200);
      scroll.doLayout();
      scroll.getViewport().doLayout();
      scroll.getViewport().setViewPosition(new Point(300, 200));
      zoom.step(1, new Point(350, 260));
    });

    // 24 px tiles instead of 16: the map point (350, 260) is now at (525, 390), 50/60 from the edge
    assertThat(scroll.getViewport().getViewPosition()).isEqualTo(new Point(475, 330));
  }
}
