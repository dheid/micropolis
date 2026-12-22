package micropolisj.presentation.client.tool;

import com.google.common.collect.ImmutableSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.SiteCheck;
import micropolisj.gameplay.tool.SiteNeed;
import micropolisj.gameplay.tool.ToolTarget;
import org.jspecify.annotations.Nullable;

/** Tells what the zone would lack that the tool in hand is about to build. */
@RequiredArgsConstructor
final class SiteNeedCursor {

  private final Supplier<ToolTarget> target;

  // kept for its arrays, as long as the city is the same
  private @Nullable ToolTarget searched;
  private @Nullable SiteCheck check;

  /**
   * @param tool the tool that is used, or {@code null} where none is selected
   * @param area the tiles the cursor covers
   * @param blocked the tiles of the area that keep the tool from building
   */
  Set<SiteNeed> missing(@Nullable MicropolisTool tool, CityRect area, Set<CityLocation> blocked) {
    ToolTarget current = target.get();
    if (!Objects.equals(searched, current)) {
      // dropped with whatever tool is in hand, so that a replaced city is not kept alive
      searched = current;
      check = null;
    }
    boolean zone =
        tool == MicropolisTool.RESIDENTIAL
            || tool == MicropolisTool.COMMERCIAL
            || tool == MicropolisTool.INDUSTRIAL;
    if (!zone || !blocked.isEmpty()) {
      return ImmutableSet.of();
    }
    // the center of the zone is one tile right of and below the corner of its area
    return checkOf(current).missingAt(area.getX() + 1, area.getY() + 1);
  }

  private SiteCheck checkOf(ToolTarget current) {
    SiteCheck kept = check;
    if (kept == null) {
      kept = new SiteCheck(current);
      check = kept;
    }
    return kept;
  }
}
