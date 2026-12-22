package micropolisj.presentation.client.tool;

import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.StationReach;
import micropolisj.gameplay.tool.ToolTarget;
import org.jspecify.annotations.Nullable;

/** Shows what a station would reach that the tool in hand is about to build. */
@RequiredArgsConstructor
final class StationReachCursor {

  private final ToolMapView map;
  private final Supplier<ToolTarget> target;

  // kept for its arrays, as long as the city is the same
  private @Nullable ToolTarget searched;
  private @Nullable StationReach reach;

  /**
   * @param tool the tool that is used, or {@code null} where none is selected
   * @param area the tiles the cursor covers
   * @param blocked the tiles of the area that keep the tool from building
   */
  void show(@Nullable MicropolisTool tool, CityRect area, Set<CityLocation> blocked) {
    ToolTarget current = target.get();
    if (!Objects.equals(searched, current)) {
      // dropped with whatever tool is in hand, so that a replaced city is not kept alive
      searched = current;
      reach = null;
    }
    if (tool == null || !blocked.isEmpty()) {
      map.hideReach();
      return;
    }
    // the center of the station is one tile right of and below the corner of its area
    int centerX = area.getX() + 1;
    int centerY = area.getY() + 1;
    switch (tool) {
      case POLICE, FIRE ->
          map.showReach(ReachKind.ROADS, reachIn(current).roadsFrom(centerX, centerY));
      case TRAIN_STATION ->
          map.showReach(ReachKind.ZONES, reachIn(current).zonesAround(centerX, centerY));
      default -> map.hideReach();
    }
  }

  private StationReach reachIn(ToolTarget current) {
    StationReach kept = reach;
    if (kept == null) {
      kept = new StationReach(current);
      reach = kept;
    }
    return kept;
  }
}
