package micropolisj.presentation.window;

import static micropolisj.subsystem.platform.InterfaceLook.zoomFactor;

import javax.swing.JScrollPane;
import micropolisj.foundation.view.MapSource;
import micropolisj.presentation.client.minimap.MiniMapModel;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.compose.minimap.MiniMapPanel;
import micropolisj.presentation.views.panel.MapScrollViewport;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** Builds the small map that frames, moves and pans the main map in its scroll pane. */
final class MiniMaps {
  private MiniMaps() {}

  static MiniMapPanel forMap(
      MapSource city, MicropolisDrawingArea map, JScrollPane scroll, UserSettings settings) {
    return new MiniMapPanel(
        new MiniMapModel(city, new MapScrollViewport(map, scroll)),
        settings.getOptions().theme(),
        zoomFactor());
  }
}
