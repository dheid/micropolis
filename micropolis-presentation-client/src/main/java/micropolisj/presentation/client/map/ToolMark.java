package micropolisj.presentation.client.map;

import java.util.Set;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.tool.SiteNeed;

/**
 * The cursor of a tool on the map: the tiles it covers, its colors, the tiles it cannot build on,
 * which are crossed out, and what a zone built there would lack, which signs tell.
 */
public record ToolMark(
    CursorArea area, ToolCursorColors colors, Set<CityLocation> blocked, Set<SiteNeed> missing) {
  public ToolMark {
    blocked = Set.copyOf(blocked);
    missing = Set.copyOf(missing);
  }
}
