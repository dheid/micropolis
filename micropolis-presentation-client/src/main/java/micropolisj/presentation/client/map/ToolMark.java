package micropolisj.presentation.client.map;

import java.util.Set;
import micropolisj.foundation.map.CityLocation;

/**
 * The cursor of a tool on the map: the tiles it covers, its colors and the tiles it cannot build
 * on, which are crossed out.
 */
public record ToolMark(CursorArea area, ToolCursorColors colors, Set<CityLocation> blocked) {
  public ToolMark {
    blocked = Set.copyOf(blocked);
  }
}
