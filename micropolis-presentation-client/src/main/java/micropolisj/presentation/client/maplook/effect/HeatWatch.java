package micropolisj.presentation.client.maplook.effect;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;

/**
 * Tells whether the haze of a hot tile reaches a view, so that the front end draws it only then,
 * and no frame for a city without heat (AGENTS.md 6.8). Heat rises, so a hot tile counts in the
 * columns of the view and up to {@link HeatHaze#RISE_TILES} rows below it, but not above. It
 * allocates nothing.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HeatWatch {
  /** Checks whether a hot tile of {@code map} is in {@code view} or just below it. */
  public static boolean isHazeInView(TileView map, MapView view) {
    int tileSize = view.getTileSize();
    int firstColumn = Math.max(0, Math.floorDiv(view.getOriginX(), tileSize));
    int lastColumn =
        Math.min(
            map.getWidth() - 1, Math.floorDiv(view.getOriginX() + view.getWidth() - 1, tileSize));
    int firstRow = Math.max(0, Math.floorDiv(view.getOriginY(), tileSize));
    int lastRow =
        Math.min(
            map.getHeight() - 1,
            Math.floorDiv(view.getOriginY() + view.getHeight() - 1, tileSize)
                + HeatHaze.RISE_TILES);
    for (int row = firstRow; row <= lastRow; row++) {
      for (int column = firstColumn; column <= lastColumn; column++) {
        if (HeatHaze.heatOf(map.getTile(column, row)) > 0) {
          return true;
        }
      }
    }
    return false;
  }
}
