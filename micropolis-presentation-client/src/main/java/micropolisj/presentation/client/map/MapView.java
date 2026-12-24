package micropolisj.presentation.client.map;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.presentation.client.chalk.ChalkPoint;
import micropolisj.presentation.client.pie.PieArea;

/**
 * The part of the large map that is shown: the size of a tile in pixels and the pixel of the map at
 * the top left corner of the view. It never shows space beyond the edges of the map; a map smaller
 * than the view is shown from its top left corner.
 */
public final class MapView implements PieArea, ViewMover {
  // a listener may leave while it is told
  private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
  @Getter private int columns;
  @Getter private int rows;
  @Getter private int tileSize;
  @Getter private int originX;
  @Getter private int originY;
  @Getter private int width;
  @Getter private int height;

  /** Which of the moves of this view are the game's own. */
  @Getter private final GameMoves gameMoves = new GameMoves();

  /** A view of a map of {@code columns} by {@code rows} tiles, not yet laid out. */
  public MapView(int columns, int rows, int tileSize) {
    checkArgument(columns > 0 && rows > 0, "Empty map %sx%s", columns, rows);
    checkArgument(tileSize > 0, "Tile size %s", tileSize);
    this.columns = columns;
    this.rows = rows;
    this.tileSize = tileSize;
  }

  /** Shows a map of another size, for another city, as far as possible at the same place. */
  public void showMap(int newColumns, int newRows) {
    checkArgument(newColumns > 0 && newRows > 0, "Empty map %sx%s", newColumns, newRows);
    columns = newColumns;
    rows = newRows;
    scrollTo(originX, originY);
  }

  /** The view has a new size in pixels, for example after the window was resized. */
  public void resize(int newWidth, int newHeight) {
    width = Math.max(0, newWidth);
    height = Math.max(0, newHeight);
    scrollTo(originX, originY);
  }

  /** Puts that pixel of the map at the top left corner, as far as the edges of the map allow. */
  public void scrollTo(int x, int y) {
    originX = ViewAxis.clamp(x, columns * tileSize, width);
    originY = ViewAxis.clamp(y, rows * tileSize, height);
    listeners.forEach(Runnable::run);
  }

  /** Moves the view by that many pixels. */
  @Override
  public void scrollBy(int dx, int dy) {
    scrollTo(originX + dx, originY + dy);
  }

  /**
   * Gives the tiles another size, so that the place shown at the pixel {@code aroundX}, {@code
   * aroundY} of the view stays there.
   */
  @Override
  public void zoomTo(int size, int aroundX, int aroundY) {
    checkArgument(size > 0, "Tile size %s", size);
    if (size == tileSize) {
      return;
    }
    double factor = (double) size / tileSize;
    tileSize = size;
    scrollTo(
        (int) Math.round((originX + aroundX) * factor - aroundX),
        (int) Math.round((originY + aroundY) * factor - aroundY));
  }

  @Override
  public int getTargetTileSize() {
    return tileSize;
  }

  /** The tile at that pixel of the view; outside the map, the tile it would be. */
  public CityLocation tileAt(int x, int y) {
    return new CityLocation(
        Math.floorDiv(originX + x, tileSize), Math.floorDiv(originY + y, tileSize));
  }

  /** The place of chalk at that pixel of the view, on the map even if the pointer left it. */
  public ChalkPoint chalkPointAt(int x, int y) {
    return ChalkPoint.atPixel(originX + x, originY + y, tileSize).within(columns, rows);
  }

  /** The tiles of the map that are in view, partly shown ones included. */
  public CityRect getVisibleTiles() {
    return new CityRect(
        originX / tileSize,
        originY / tileSize,
        ViewAxis.tilesShown(originX, width, tileSize, columns),
        ViewAxis.tilesShown(originY, height, tileSize, rows));
  }

  /** Whether the whole tile is in view. */
  public boolean showsWhole(CityLocation tile) {
    int left = tile.getX() * tileSize;
    int top = tile.getY() * tileSize;
    return left >= originX
        && top >= originY
        && left + tileSize <= originX + Math.min(width, columns * tileSize - originX)
        && top + tileSize <= originY + Math.min(height, rows * tileSize - originY);
  }

  /**
   * Scrolls as little as needed to show the tile with a tile of room around it, or with as much as
   * a small view has.
   */
  public void reveal(CityLocation tile) {
    scrollTo(
        ViewAxis.reveal(originX, tile.getX(), tileSize, width),
        ViewAxis.reveal(originY, tile.getY(), tileSize, height));
  }

  /**
   * Calls the listener whenever the view scrolls, zooms or changes its size; the result stops it.
   */
  public Runnable subscribe(Runnable changed) {
    listeners.add(changed);
    return () -> listeners.remove(changed);
  }
}
