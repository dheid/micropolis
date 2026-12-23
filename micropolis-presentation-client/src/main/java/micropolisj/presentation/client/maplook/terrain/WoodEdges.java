package micropolisj.presentation.client.maplook.terrain;

import static micropolisj.foundation.map.TileConstants.LAST_WOOD_END;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.WOOD_ENDS;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.maplook.GraphicsSet;

/**
 * The tiles of a city with woods that end where something else lies beside them. The game shapes
 * the edges of the woods only when it makes a map: a road, a zone or the bulldozer cuts a wood
 * along the border of the tiles and leaves the tiles beside the cut as they are, which looks like a
 * hedge. This view shows each tile of a wood with the piece that fits its neighbors of the moment.
 * It only reads the city, so the simulation and the saved map keep the tiles they have.
 *
 * <p>The original has pieces for woods on at least two sides that meet in a corner. The others, a
 * strip one tile wide, its end and a single tile, are the tiles from {@code WOOD_ENDS}, which only
 * maps draw.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class WoodEdges implements TileView {
  private static final int NORTH = 1;
  private static final int EAST = 2;
  private static final int SOUTH = 4;
  private static final int WEST = 8;

  /** Each edge and end has a second variant, that of an edge this many numbers before it. */
  private static final int EDGE_VARIANT = -8;

  /** That of an end this many numbers after it. */
  private static final int END_VARIANT = 7;

  /** The piece for the sides with woods, as the sum of their bits. */
  private static final char[] PIECES = {
    WOOD_ENDS,
    WOOD_ENDS + 1,
    WOOD_ENDS + 2,
    34,
    WOOD_ENDS + 3,
    WOOD_ENDS + 5,
    36,
    35,
    WOOD_ENDS + 4,
    32,
    WOOD_ENDS + 6,
    33,
    30,
    31,
    29,
    TileConstants.WOODS
  };

  private final TileView city;

  /** The tiles of {@code city} as the maps show them with the pictures of {@code graphics}. */
  public static TileView shownWith(GraphicsSet graphics, TileView city) {
    return graphics.equals(GraphicsSet.modern()) ? new WoodEdges(city) : city;
  }

  /** Whether a map shows woods at the tile {@code cell} (flags are ignored), an end or not. */
  public static boolean isWoods(int cell) {
    int tile = cell & NUMBER_MASK;
    return TileConstants.isTree((char) tile) || (tile >= WOOD_ENDS && tile <= LAST_WOOD_END);
  }

  @Override
  public char getTile(int xpos, int ypos) {
    char tile = city.getTile(xpos, ypos);
    return TileConstants.isTree(tile) ? pieceAt(xpos, ypos) : tile;
  }

  private char pieceAt(int xpos, int ypos) {
    char piece =
        PIECES[
            bit(NORTH, xpos, ypos - 1)
                + bit(EAST, xpos + 1, ypos)
                + bit(SOUTH, xpos, ypos + 1)
                + bit(WEST, xpos - 1, ypos)];
    // on the same places as the second variant of an edge in a generated map
    boolean isSecond = ((xpos + ypos) & 1) != 0;
    if (!isSecond || piece == TileConstants.WOODS) {
      return piece;
    }
    return (char) (piece + (piece >= WOOD_ENDS ? END_VARIANT : EDGE_VARIANT));
  }

  private int bit(int side, int xpos, int ypos) {
    boolean isWooded =
        city.testBounds(xpos, ypos) && TileConstants.isTree(city.getTile(xpos, ypos));
    return isWooded ? side : 0;
  }

  @Override
  public int getWidth() {
    return city.getWidth();
  }

  @Override
  public int getHeight() {
    return city.getHeight();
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
