package micropolisj.presentation.window;

import java.awt.Rectangle;
import javax.swing.JScrollPane;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.game.PlayerViewState;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** Reports the visible part of the map and its zoom level to the client as the player moves. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ViewTracker {
  private final MicropolisDrawingArea map;
  private final JScrollPane scroll;
  private final PlayerViewState state;

  /** Starts reporting, after scrolling and after every change of the zoom level. */
  void start() {
    scroll.getViewport().addChangeListener(evt -> report());
  }

  private void report() {
    Rectangle view = scroll.getViewport().getViewRect();
    int tileSize = map.getTileWidth();
    state.showArea(
        Math.max(0, (view.x + view.width / 2) / tileSize),
        Math.max(0, (view.y + view.height / 2) / tileSize),
        tileSize);
  }
}
