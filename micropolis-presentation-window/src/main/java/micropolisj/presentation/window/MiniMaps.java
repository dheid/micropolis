package micropolisj.presentation.window;

import javax.swing.JScrollPane;
import micropolisj.foundation.view.MapSource;
import micropolisj.presentation.client.minimap.MiniMapModel;
import micropolisj.presentation.views.panel.MapScrollViewport;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/**
 * Builds the model of the small map that frames, moves and pans the main map in its scroll pane.
 */
final class MiniMaps {
  private MiniMaps() {}

  static MiniMapModel forMap(MapSource city, MicropolisDrawingArea map, JScrollPane scroll) {
    return new MiniMapModel(city, new MapScrollViewport(map, scroll));
  }
}
