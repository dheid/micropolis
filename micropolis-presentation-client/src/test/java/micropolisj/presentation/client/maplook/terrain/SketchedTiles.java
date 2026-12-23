package micropolisj.presentation.client.maplook.terrain;

import java.util.List;
import java.util.Map;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;

/** A small map drawn as text: W woods, R road, P a park of one tile, anything else dirt. */
final class SketchedTiles implements TileView {
  private static final Map<Character, Character> TILES =
      Map.of('W', TileConstants.WOODS, 'R', TileConstants.ROADS, 'P', TileConstants.WOODS2);

  private final List<String> rows;

  SketchedTiles(String... rows) {
    this.rows = List.of(rows);
  }

  @Override
  public int getWidth() {
    return rows.getFirst().length();
  }

  @Override
  public int getHeight() {
    return rows.size();
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return TILES.getOrDefault(rows.get(ypos).charAt(xpos), TileConstants.DIRT);
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return true;
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && ypos >= 0 && xpos < getWidth() && ypos < getHeight();
  }
}
