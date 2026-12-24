package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.LVPOWER;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.VROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_HROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static micropolisj.foundation.map.TileConstants.WIDE_VROADPOWER;
import static micropolisj.foundation.map.TileConstants.neutralizeRoad;

import micropolisj.gameplay.setting.Tunable;

/**
 * Stroke of the wide road tool of the modern mode. It builds on ground and under power lines and
 * replaces normal roads: no bridge and no crossing with a rail.
 */
class WideRoadTool extends RoadLikeTool {
  WideRoadTool(ToolTarget target, MicropolisTool tool, int xpos, int ypos) {
    super(target, tool, xpos, ypos, LineNetwork.ROAD);
  }

  @Override
  boolean lay(ToolContext eff) {
    int cost = getTarget().costOf(Tunable.WIDE_ROAD_COST);
    char tile = neutralizeRoad(eff.getTile(0, 0));
    if (isNormalRoad(tile)) {
      return build(eff, tile - ROADS + WIDE_ROADS, cost);
    }
    return switch (tile) {
      case LHPOWER -> build(eff, WIDE_VROADPOWER, cost);
      case LVPOWER -> build(eff, WIDE_HROADPOWER, cost);
      default -> buildOnGround(eff, tile, WIDE_ROADS, cost);
    };
  }

  /** Whether the tile without its cars is a road on land, also one under a power line. */
  private static boolean isNormalRoad(char tile) {
    return tile >= ROADS && tile <= VROADPOWER;
  }
}
