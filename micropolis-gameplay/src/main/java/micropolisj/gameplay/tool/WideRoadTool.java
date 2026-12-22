package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;

/**
 * Stroke of the wide road tool of the modern mode. It builds on ground only: no bridge and no
 * crossing with a power line or a rail.
 */
class WideRoadTool extends RoadLikeTool {
  WideRoadTool(ToolTarget target, MicropolisTool tool, int xpos, int ypos) {
    super(target, tool, xpos, ypos, LineNetwork.ROAD);
  }

  @Override
  boolean lay(ToolContext eff) {
    char tile = (char) eff.getTile(0, 0);
    return buildOnGround(eff, tile, WIDE_ROADS, getTool().getCost());
  }
}
