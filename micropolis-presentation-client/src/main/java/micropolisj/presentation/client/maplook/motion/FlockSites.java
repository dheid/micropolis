package micropolisj.presentation.client.maplook.motion;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.maplook.terrain.TreeSway;

/**
 * The places where a flock of birds may start: the tiles of woods and open water in view. It counts
 * them, then takes one by its number, and allocates nothing after its construction.
 */
final class FlockSites {
  private final TilesInView inView = new TilesInView();

  /** The column of the place that {@link #pick} took. */
  @Getter(AccessLevel.PACKAGE)
  private int tileX;

  /** The row of the place that {@link #pick} took. */
  @Getter(AccessLevel.PACKAGE)
  private int tileY;

  /** Checks whether birds like the tile: woods and open water. */
  static boolean isHabitat(int tile) {
    return TreeSway.isTree(tile) || (tile >= TileConstants.RIVER && tile <= TileConstants.CHANNEL);
  }

  /** Measures the view and tells how many places of woods and water it shows. */
  int measure(TileView map, MapView view) {
    inView.measure(map, view, 0);
    int places = 0;
    for (int row = inView.getFirstRow(); row <= inView.getLastRow(); row++) {
      for (int column = inView.getFirstColumn(); column <= inView.getLastColumn(); column++) {
        if (isHabitat(map.getTile(column, row))) {
          places++;
        }
      }
    }
    return places;
  }

  /** Takes the place with this number among those of the last measurement. */
  void pick(TileView map, int number) {
    int seen = 0;
    for (int row = inView.getFirstRow(); row <= inView.getLastRow(); row++) {
      for (int column = inView.getFirstColumn(); column <= inView.getLastColumn(); column++) {
        if (!isHabitat(map.getTile(column, row))) {
          continue;
        }
        if (seen == number) {
          tileX = column;
          tileY = row;
          return;
        }
        seen++;
      }
    }
  }
}
