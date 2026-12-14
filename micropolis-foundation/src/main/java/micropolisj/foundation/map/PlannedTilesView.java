package micropolisj.foundation.map;

/** The tiles planned on top of a map, to read only. */
public interface PlannedTilesView {

  /** The area of the map that the planned tiles lie in. */
  CityRect getBounds();

  /** The planned tile at the given position of the map, {@link TileConstants#CLEAR} if none. */
  int getTile(int x, int y);
}
