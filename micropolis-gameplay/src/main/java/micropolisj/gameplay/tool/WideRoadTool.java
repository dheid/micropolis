package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.LVPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_HROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static micropolisj.foundation.map.TileConstants.WIDE_VROADPOWER;

/**
 * Stroke of the wide road tool of the modern mode. It builds on ground and under power lines: no
 * bridge and no crossing with a rail.
 */
class WideRoadTool extends RoadLikeTool {
  WideRoadTool(ToolTarget target, MicropolisTool tool, int xpos, int ypos) {
    super(target, tool, xpos, ypos, LineNetwork.ROAD);
  }

  @Override
  boolean lay(ToolContext eff) {
    int cost = getTool().getCost();
    char tile = (char) eff.getTile(0, 0);
    return switch (tile) {
      case LHPOWER -> build(eff, WIDE_VROADPOWER, cost);
      case LVPOWER -> build(eff, WIDE_HROADPOWER, cost);
      default -> buildOnGround(eff, tile, WIDE_ROADS, cost);
    };
  }
}
