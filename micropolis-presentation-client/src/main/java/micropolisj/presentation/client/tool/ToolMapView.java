package micropolisj.presentation.client.tool;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.SiteNeed;
import micropolisj.gameplay.tool.ToolPreview;
import org.jspecify.annotations.Nullable;

/**
 * What the tools ask of the view of the map: showing the tiles a tool covers and what it would
 * build, whatever draws the map. A front end implements it with its own colors and drawing.
 */
public interface ToolMapView {

  /**
   * Marks the tiles the tool covers.
   *
   * @param area the tiles the cursor covers
   * @param tool the tool that is used, or {@code null} where none is selected
   * @param blocked the tiles of the area that keep the tool from building
   */
  default void showCursor(CityRect area, @Nullable MicropolisTool tool, Set<CityLocation> blocked) {
    showCursor(area, tool, blocked, ImmutableSet.of());
  }

  /**
   * Marks the tiles the tool covers, like {@link #showCursor(CityRect, MicropolisTool, Set)}, and
   * what a zone built there would lack.
   *
   * @param missing what the zone would lack, empty where no zone is about to be built
   */
  void showCursor(
      CityRect area,
      @Nullable MicropolisTool tool,
      Set<CityLocation> blocked,
      Set<SiteNeed> missing);

  /**
   * Removes what {@link #showCursor} told about the lacks of a zone, as another tool is taken up.
   */
  default void hideNeeds() {
    // a view that keeps no cursor has nothing to remove
  }

  /**
   * Marks what the station the player is about to build would reach.
   *
   * @param kind what the places are
   * @param places the reached places, empty where no station is about to be built
   */
  void showReach(ReachKind kind, Set<CityLocation> places);

  /** Removes the marks of {@link #showReach}. */
  default void hideReach() {
    showReach(ReachKind.ROADS, ImmutableSet.of());
  }

  /** Removes the cursor. */
  void hideCursor();

  /** Shows what the stroke being drawn would build. */
  void showPreview(ToolPreview plan);

  /** Removes the preview. */
  void hidePreview();
}
