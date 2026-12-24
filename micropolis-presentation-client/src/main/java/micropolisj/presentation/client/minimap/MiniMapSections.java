package micropolisj.presentation.client.minimap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.OverlayView;

/** The sections shaded over the small map, those of the maps of change included. */
@RequiredArgsConstructor
public final class MiniMapSections {
  // each map of change with the overlay whose change it shows
  private static final Map<MapState, MapState> OVERLAY_OF_CHANGE =
      Map.of(
          MapState.LANDVALUE_CHANGE_OVERLAY, MapState.LANDVALUE_OVERLAY,
          MapState.CRIME_CHANGE_OVERLAY, MapState.CRIME_OVERLAY,
          MapState.POLLUTION_CHANGE_OVERLAY, MapState.POLLUTE_OVERLAY);

  // the maps of change in which a rise is bad; for the others a fall is bad
  private static final Set<MapState> RISE_IS_BAD =
      Set.of(MapState.CRIME_CHANGE_OVERLAY, MapState.POLLUTION_CHANGE_OVERLAY);

  private final YearStartOverlays yearStart;

  /** The sections of the map of the state. */
  public List<MiniMapShade> shades(MapSource city, MapState state) {
    MapState overlay = OVERLAY_OF_CHANGE.get(state);
    if (overlay == null) {
      return MiniMapScene.shades(city, state);
    }
    return yearStart.isKnown() ? changes(city, overlay, RISE_IS_BAD.contains(state)) : List.of();
  }

  private List<MiniMapShade> changes(MapSource city, MapState overlay, boolean riseIsBad) {
    OverlayView map = overlay(city, overlay);
    int size = map.getCellSize();
    List<MiniMapShade> shades = new ArrayList<>();
    for (int y = 0; y < map.getRows(); y++) {
      for (int x = 0; x < map.getColumns(); x++) {
        int change = yearStart.change(overlay, x * size, y * size);
        // a higher land value is better, a higher crime or pollution is worse
        int improvement = riseIsBad ? -change : change;
        int color = MiniMapLevels.change(improvement);
        if (color != MiniMapLevels.NONE) {
          shades.add(new MiniMapShade(x * size, y * size, size, color, improvement < 0));
        }
      }
    }
    return List.copyOf(shades);
  }

  private static OverlayView overlay(MapSource city, MapState overlay) {
    return switch (overlay) {
      case LANDVALUE_OVERLAY -> city.overlays().landValue();
      case CRIME_OVERLAY -> city.overlays().crime();
      case POLLUTE_OVERLAY -> city.overlays().pollution();
      default -> throw new IllegalArgumentException("no change is remembered of " + overlay);
    };
  }
}
