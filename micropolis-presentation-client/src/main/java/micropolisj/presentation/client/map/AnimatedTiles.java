package micropolisj.presentation.client.map;

import java.util.Arrays;
import micropolisj.foundation.map.TileLoops;
import micropolisj.foundation.map.TileView;

/**
 * The tiles of a city as a map shows them: of a tile that loops, such as smoke or cars, the image
 * for the current frame. A loop starts when its tile is placed, so buildings of different age are
 * not in step, as in the original game. It only reads the city, so the simulation is the same
 * however many frames a map shows (AGENTS.md 6.1).
 */
public final class AnimatedTiles implements TileView {
  private final TileView city;

  /** The frame in which the tile at each place was placed, row by row. */
  private final int[][] starts;

  private int frame;

  public AnimatedTiles(TileView city) {
    this.city = city;
    starts = new int[city.getHeight()][city.getWidth()];
  }

  /** Every loop shows its next image. */
  public void showNextFrame() {
    frame++;
  }

  /** The city has placed another tile there, whose loop starts now. */
  public void restart(int xpos, int ypos) {
    starts[ypos][xpos] = frame;
  }

  /** All tiles are new, so every loop starts now. */
  public void restartAll() {
    for (int[] row : starts) {
      Arrays.fill(row, frame);
    }
  }

  /** The frames that passed, counted within the {@link TileLoops#period} of all loops. */
  public int frameInPeriod() {
    return Math.floorMod(frame, TileLoops.period());
  }

  /**
   * How many images the loop at that place is ahead of {@link #frameInPeriod}: the image there is
   * {@link TileLoops#imageAfter} the tile of the city and their sum. 0 for a still tile.
   */
  public int phaseAt(int xpos, int ypos) {
    int length = TileLoops.lengthOf(city.getTile(xpos, ypos));
    return length == 0 ? 0 : Math.floorMod(-starts[ypos][xpos], length);
  }

  /** Checks whether the image at that place changes with the frames. */
  public boolean isLooping(int xpos, int ypos) {
    return TileLoops.isLooping(city.getTile(xpos, ypos));
  }

  @Override
  public int getWidth() {
    return city.getWidth();
  }

  @Override
  public int getHeight() {
    return city.getHeight();
  }

  /** The tile the city placed there, whose loop the place shows. */
  public char getPlacedTile(int xpos, int ypos) {
    return city.getTile(xpos, ypos);
  }

  /** The image shown at that place, which of a loop is another one than the tile of the city. */
  @Override
  public char getTile(int xpos, int ypos) {
    return (char) TileLoops.imageAfter(city.getTile(xpos, ypos), frame - starts[ypos][xpos]);
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return city.isTilePowered(xpos, ypos);
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return city.testBounds(xpos, ypos);
  }
}
