package micropolisj.gameplay.generation;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.REDGE;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.WOODS;

import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityMap;

/**
 * The terrain of a map drawn as text, one character per tile and the first line in the north:
 * {@code ~} is water, {@code T} woods and {@code .} land (docs/BERLIN.md).
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class TerrainSketch {
  private static final char WATER = '~';
  private static final char FOREST = 'T';
  private static final char LAND = '.';

  private final List<String> lines;

  /** Reads a sketch that has the size of a map and only the three kinds of terrain. */
  public static TerrainSketch parse(List<String> lines) throws InvalidTerrainSketchException {
    checkNotNull(lines);
    if (lines.size() != CityMap.DEFAULT_HEIGHT) {
      throw new InvalidTerrainSketchException(
          Math.min(lines.size(), CityMap.DEFAULT_HEIGHT) + 1,
          1,
          "expected " + CityMap.DEFAULT_HEIGHT + " lines, got " + lines.size());
    }
    for (int y = 0; y < lines.size(); y++) {
      checkLine(y + 1, lines.get(y));
    }
    return new TerrainSketch(List.copyOf(lines));
  }

  private static void checkLine(int number, String line) throws InvalidTerrainSketchException {
    for (int x = 0; x < Math.min(line.length(), CityMap.DEFAULT_WIDTH); x++) {
      char kind = line.charAt(x);
      if (kind != WATER && kind != FOREST && kind != LAND) {
        throw new InvalidTerrainSketchException(
            number, x + 1, "unknown character '" + kind + "', expected '~', 'T' or '.'");
      }
    }
    if (line.length() != CityMap.DEFAULT_WIDTH) {
      throw new InvalidTerrainSketchException(
          number,
          Math.min(line.length(), CityMap.DEFAULT_WIDTH) + 1,
          "expected " + CityMap.DEFAULT_WIDTH + " characters, got " + line.length());
    }
  }

  /**
   * The tile before smoothing: water at a shore is marked as such, and the edges are left for the
   * smoothing of the generator.
   */
  char rawTileAt(int x, int y) {
    return switch (lines.get(y).charAt(x)) {
      case WATER -> isShore(x, y) ? REDGE : RIVER;
      case FOREST -> WOODS;
      default -> DIRT;
    };
  }

  /** Water beyond the border of the map counts as water, so that open water has no bank. */
  private boolean isShore(int x, int y) {
    return isDry(x - 1, y) || isDry(x + 1, y) || isDry(x, y - 1) || isDry(x, y + 1);
  }

  private boolean isDry(int x, int y) {
    return y >= 0
        && y < lines.size()
        && x >= 0
        && x < lines.get(y).length()
        && lines.get(y).charAt(x) != WATER;
  }
}
