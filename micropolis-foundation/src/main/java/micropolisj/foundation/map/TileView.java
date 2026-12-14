package micropolisj.foundation.map;

/** The tiles of a map, to read only. */
public interface TileView {

  int getWidth();

  int getHeight();

  /** The tile at the given position, without its flag bits. */
  char getTile(int xpos, int ypos);

  boolean isTilePowered(int xpos, int ypos);

  boolean testBounds(int xpos, int ypos);
}
