package micropolisj.presentation.client.minimap;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.OverlayView;

/** The sections shaded over the small map, those of the maps of change included. */
@RequiredArgsConstructor
public final class MiniMapSections {
  private final YearStartOverlays yearStart;

  /** The sections of the map of the state. */
  public List<MiniMapShade> shades(MapSource city, MapState state) {
    if (state != MapState.LANDVALUE_CHANGE_OVERLAY) {
      return MiniMapScene.shades(city, state);
    }
    return yearStart.isKnown() ? changes(city.overlays().landValue()) : List.of();
  }

  private List<MiniMapShade> changes(OverlayView map) {
    int size = map.getCellSize();
    List<MiniMapShade> shades = new ArrayList<>();
    for (int y = 0; y < map.getRows(); y++) {
      for (int x = 0; x < map.getColumns(); x++) {
        // a higher land value is better
        int improvement = yearStart.change(MapState.LANDVALUE_OVERLAY, x * size, y * size);
        int color = MiniMapLevels.change(improvement);
        if (color != MiniMapLevels.NONE) {
          shades.add(new MiniMapShade(x * size, y * size, size, color, improvement < 0));
        }
      }
    }
    return List.copyOf(shades);
  }
}
