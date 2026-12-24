package micropolisj.presentation.client.minimap;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.HBRIDGE;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.ROADS;

import java.util.Arrays;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;

/**
 * A ring of roads with one bridge to an island of three zones and a second road of the island, so
 * that the road on the bridge is the weak point whose middle is at {@link #MIDDLE}. With the rail,
 * a rail line of the island reaches the ring, and the bridge is no weak point while rails count as
 * roads.
 */
final class RoadTiles implements TileView {
  static final CityLocation MIDDLE = new CityLocation(8, 6);
  private static final int WIDTH = 24;
  private static final int HEIGHT = 16;
  private static final int ZONE_SIZE = 3;

  private final char[][] tiles = new char[HEIGHT][WIDTH];

  private RoadTiles() {
    for (char[] row : tiles) {
      Arrays.fill(row, DIRT);
    }
  }

  static RoadTiles island() {
    return new RoadTiles()
        .lay(ROADS, 1, 2, 5, 2)
        .lay(ROADS, 1, 10, 5, 10)
        .lay(ROADS, 1, 2, 1, 10)
        .lay(ROADS, 5, 2, 5, 10)
        .lay(ROADS, 1, 6, 5, 6)
        .lay(HBRIDGE, 6, 6, 8, 6)
        .lay(ROADS, 9, 6, 18, 6)
        .lay(ROADS, 9, 8, 18, 8)
        .lay(ROADS, 18, 7, 18, 7)
        .zone(11, 4)
        .zone(14, 4)
        .zone(17, 4);
  }

  /** The same island with a rail line that connects its road of row 8 to the ring. */
  static RoadTiles withRail() {
    return island().lay(LHRAIL, 6, 8, 8, 8);
  }

  @Override
  public int getWidth() {
    return WIDTH;
  }

  @Override
  public int getHeight() {
    return HEIGHT;
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return tiles[ypos][xpos];
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return false;
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && ypos >= 0 && xpos < WIDTH && ypos < HEIGHT;
  }

  private RoadTiles lay(char tile, int fromX, int fromY, int toX, int toY) {
    for (int ypos = fromY; ypos <= toY; ypos++) {
      Arrays.fill(tiles[ypos], fromX, toX + 1, tile);
    }
    return this;
  }

  private RoadTiles zone(int centerX, int centerY) {
    char corner = (char) (RESCLR - ZONE_SIZE - 1);
    for (int index = 0; index < ZONE_SIZE * ZONE_SIZE; index++) {
      tiles[centerY - 1 + index / ZONE_SIZE][centerX - 1 + index % ZONE_SIZE] =
          (char) (corner + index);
    }
    return this;
  }
}
