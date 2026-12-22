package micropolisj.presentation.client.tool;

import java.util.Set;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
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
  void showCursor(CityRect area, @Nullable MicropolisTool tool, Set<CityLocation> blocked);

  /**
   * Marks the roads that the station the player is about to build would reach.
   *
   * @param roads the reached road tiles, empty where no station is about to be built
   */
  void showReach(Set<CityLocation> roads);

  /** Removes the cursor. */
  void hideCursor();

  /** Shows what the stroke being drawn would build. */
  void showPreview(ToolPreview plan);

  /** Removes the preview. */
  void hidePreview();
}
