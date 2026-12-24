package micropolisj.presentation.client.network;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static micropolisj.foundation.map.TileConstants.RESCLR;

import java.util.Arrays;
import micropolisj.foundation.map.TileView;

/**
 * A map of lines such as power lines and roads, residential zones and coal power plants, made by
 * hand.
 */
final class PowerMap implements TileView {
  private static final int ZONE_SIZE = 3;
  private static final int PLANT_SIZE = 4;

  private final char[][] tiles;

  PowerMap(int width, int height) {
    tiles = new char[height][width];
    for (char[] row : tiles) {
      Arrays.fill(row, DIRT);
    }
  }

  /** Lays a power line over all tiles between two places, both included. */
  PowerMap wire(int fromX, int fromY, int toX, int toY) {
    return lay(LHPOWER, fromX, fromY, toX, toY);
  }

  /** Lays the line tile over all tiles between two places, both included. */
  PowerMap lay(char line, int fromX, int fromY, int toX, int toY) {
    for (int ypos = fromY; ypos <= toY; ypos++) {
      Arrays.fill(tiles[ypos], fromX, toX + 1, line);
    }
    return this;
  }

  /** Builds a residential zone of 3 × 3 tiles around its center. */
  PowerMap zone(int centerX, int centerY) {
    return building(centerX, centerY, RESCLR, ZONE_SIZE);
  }

  /** Builds zones side by side in a row, which hand on the power to each other. */
  PowerMap zones(int count, int firstCenterX, int centerY) {
    for (int zone = 0; zone < count; zone++) {
      zone(firstCenterX + zone * ZONE_SIZE, centerY);
    }
    return this;
  }

  /** Builds a coal power plant: its tiles reach from 1 before to 2 after its center. */
  PowerMap plant(int centerX, int centerY) {
    return building(centerX, centerY, POWERPLANT, PLANT_SIZE);
  }

  private PowerMap building(int centerX, int centerY, char center, int size) {
    char corner = (char) (center - size - 1);
    for (int index = 0; index < size * size; index++) {
      tiles[centerY - 1 + index / size][centerX - 1 + index % size] = (char) (corner + index);
    }
    return this;
  }

  @Override
  public int getWidth() {
    return tiles[0].length;
  }

  @Override
  public int getHeight() {
    return tiles.length;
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
    return xpos >= 0 && ypos >= 0 && xpos < getWidth() && ypos < getHeight();
  }
}
