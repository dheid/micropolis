package micropolisj.presentation.client.tool;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.SiteNeed;
import micropolisj.gameplay.tool.ToolPreview;
import org.jspecify.annotations.Nullable;

/** Records what the tools show on the map, so that tests can check it. */
@Getter
public class RecordingToolMapView implements ToolMapView {
  private final List<CityRect> cursors = new ArrayList<>();
  private final List<@Nullable MicropolisTool> cursorTools = new ArrayList<>();
  private final List<Set<CityLocation>> blockedTiles = new ArrayList<>();
  private final List<String> events = new ArrayList<>();

  @Override
  public void showCursor(
      CityRect area,
      @Nullable MicropolisTool tool,
      Set<CityLocation> blocked,
      Set<SiteNeed> missing) {
    cursors.add(area);
    cursorTools.add(tool);
    blockedTiles.add(blocked);
    events.add("cursor");
  }

  @Override
  public void showReach(ReachKind kind, Set<CityLocation> places) {
    // the reach is tested with the layer of the large map, which keeps it
  }

  @Override
  public void hideCursor() {
    events.add("cursor hidden");
  }

  @Override
  public void showPreview(ToolPreview plan) {
    events.add("preview");
  }

  @Override
  public void hidePreview() {
    events.add("preview hidden");
  }
}
