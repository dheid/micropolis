package micropolisj.presentation.client.maplook.motion;

import java.util.function.IntPredicate;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;

/**
 * Which columns and rows of a map a view shows, so that an effect scans only those tiles. A margin
 * adds tiles around the view, for light that reaches in from outside. One object serves every
 * measurement, so that nothing is allocated while the game runs.
 */
final class TilesInView {
  @Getter(AccessLevel.PACKAGE)
  private int firstColumn;

  @Getter(AccessLevel.PACKAGE)
  private int lastColumn;

  @Getter(AccessLevel.PACKAGE)
  private int firstRow;

  @Getter(AccessLevel.PACKAGE)
  private int lastRow;

  /** The column of the middle of the view. */
  @Getter(AccessLevel.PACKAGE)
  private int centerColumn;

  /** The row of the middle of the view. */
  @Getter(AccessLevel.PACKAGE)
  private int centerRow;

  /**
   * Measures the tiles of {@code map} that {@code view} shows, and {@code margin} tiles around
   * them.
   */
  void measure(TileView map, MapView view, int margin) {
    int tileSize = view.getTileSize();
    int right = view.getOriginX() + view.getWidth() - 1;
    int bottom = view.getOriginY() + view.getHeight() - 1;
    firstColumn = Math.max(0, Math.floorDiv(view.getOriginX(), tileSize) - margin);
    lastColumn = Math.min(map.getWidth() - 1, Math.floorDiv(right, tileSize) + margin);
    firstRow = Math.max(0, Math.floorDiv(view.getOriginY(), tileSize) - margin);
    lastRow = Math.min(map.getHeight() - 1, Math.floorDiv(bottom, tileSize) + margin);
    centerColumn = Math.floorDiv(view.getOriginX() + view.getWidth() / 2, tileSize);
    centerRow = Math.floorDiv(view.getOriginY() + view.getHeight() / 2, tileSize);
  }

  /** Whether a tile of the last measurement, on {@code map}, satisfies {@code test}. */
  boolean anyTile(TileView map, IntPredicate test) {
    for (int row = firstRow; row <= lastRow; row++) {
      for (int column = firstColumn; column <= lastColumn; column++) {
        if (test.test(map.getTile(column, row))) {
          return true;
        }
      }
    }
    return false;
  }
}
