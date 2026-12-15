package micropolisj.presentation.window;

import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolPreview;
import micropolisj.presentation.client.tool.ToolMapView;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import org.jspecify.annotations.Nullable;

/** Shows the cursor and the preview of the tools on the Swing map, in the colors of the tool. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class DrawingAreaToolView implements ToolMapView {

  private final MicropolisDrawingArea map;

  @Override
  public void showCursor(CityRect area, @Nullable MicropolisTool tool, Set<CityLocation> blocked) {
    map.setToolCursor(
        area, tool == null ? ToolCursorPalette.plain() : ToolCursorPalette.forTool(tool), blocked);
  }

  @Override
  public void hideCursor() {
    map.clearToolCursor();
  }

  @Override
  public void showPreview(ToolPreview plan) {
    map.setToolPreview(plan);
  }

  @Override
  public void hidePreview() {
    map.setToolPreview(null);
  }
}
