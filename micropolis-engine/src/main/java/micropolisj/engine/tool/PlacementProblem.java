package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.CHANNEL;
import static micropolisj.engine.map.TileConstants.REDGE;
import static micropolisj.engine.map.TileConstants.RIVER;
import static micropolisj.engine.map.TileConstants.isRubble;
import static micropolisj.engine.map.TileConstants.isTree;
import static micropolisj.engine.map.TileConstants.isZoneCenter;

import micropolisj.engine.map.Tiles;

/**
 * What on a tile keeps a tool from building there, declared in the order in which the player should
 * hear of it: what the bulldozer cannot help with comes first.
 */
public enum PlacementProblem {
  WATER,
  BUILDING,
  /** Something else the bulldozer clears, such as a road or a power line. */
  OBSTACLE,
  RUBBLE,
  TREES;

  static PlacementProblem onTile(int tile) {
    return switch (tile) {
      case RIVER, REDGE, CHANNEL -> WATER;
      default -> onLand((char) tile);
    };
  }

  private static PlacementProblem onLand(char tile) {
    if (isZoneCenter(tile) || Tiles.require(tile).getOwner() != null) {
      return BUILDING;
    }
    if (isRubble(tile)) {
      return RUBBLE;
    }
    return isTree(tile) ? TREES : OBSTACLE;
  }
}
