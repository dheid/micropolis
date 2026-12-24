package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static micropolisj.foundation.map.TileConstants.REDGE;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.isRubble;
import static micropolisj.foundation.map.TileConstants.isTree;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import micropolisj.foundation.map.Tiles;

/**
 * What on a tile keeps a tool from building there, declared in the order in which the player should
 * hear of it: what the bulldozer cannot help with comes first.
 */
public enum PlacementProblem {
  /** The rule of the modern mode that offers the tool is off; nothing else matters then. */
  RULE_OFF,
  /** Every landmark that the city has earned stands already, or it has earned none yet. */
  NO_LANDMARK_LEFT,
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
