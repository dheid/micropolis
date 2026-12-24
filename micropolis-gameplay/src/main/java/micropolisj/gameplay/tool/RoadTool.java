// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static micropolisj.foundation.map.TileConstants.HBRIDGE;
import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.HROADPOWER;
import static micropolisj.foundation.map.TileConstants.INTERSECTION;
import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.LVPOWER;
import static micropolisj.foundation.map.TileConstants.LVRAIL;
import static micropolisj.foundation.map.TileConstants.REDGE;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.VBRIDGE;
import static micropolisj.foundation.map.TileConstants.VRAILROAD;
import static micropolisj.foundation.map.TileConstants.VROADPOWER;
import static micropolisj.foundation.map.TileConstants.neutralizeRoad;
import static micropolisj.foundation.map.TileConstants.normalRoadOf;

import micropolisj.gameplay.setting.Tunable;

/** Stroke of the road tool. */
class RoadTool extends RoadLikeTool {
  RoadTool(ToolTarget target, MicropolisTool tool, int xpos, int ypos) {
    super(target, tool, xpos, ypos, LineNetwork.ROAD);
  }

  @Override
  boolean lay(ToolContext eff) {
    int roadCost = getTarget().costOf(Tunable.ROAD_COST);
    char tile = (char) eff.getTile(0, 0);
    return switch (tile) {
      case RIVER, REDGE, CHANNEL ->
          charge(eff, layBridge(eff), getTarget().costOf(Tunable.BRIDGE_COST));
      case LHPOWER -> build(eff, VROADPOWER, roadCost); // road on power
      case LVPOWER -> build(eff, HROADPOWER, roadCost); // road on power #2
      case LHRAIL -> build(eff, HRAILROAD, roadCost); // road on rail
      case LVRAIL -> build(eff, VRAILROAD, roadCost); // road on rail #2
      default -> buildOnGround(eff, tile, ROADS, roadCost);
    };
  }

  /** Builds a bridge if there is a road next to the water for it to continue. */
  private static boolean layBridge(ToolContext eff) {
    char east = normalRoadOf(neutralizeRoad(eff.getTile(1, 0)));
    char west = normalRoadOf(neutralizeRoad(eff.getTile(-1, 0)));
    if (continuesFromEast(east) || continuesFromWest(west)) {
      eff.setTile(0, 0, HBRIDGE);
      return true;
    }

    char south = normalRoadOf(neutralizeRoad(eff.getTile(0, 1)));
    char north = normalRoadOf(neutralizeRoad(eff.getTile(0, -1)));
    if (continuesVertically(south) || continuesVertically(north)) {
      eff.setTile(0, 0, VBRIDGE);
      return true;
    }
    return false;
  }

  private static boolean continuesFromEast(char tile) {
    return tile == VRAILROAD || tile == HBRIDGE || (tile >= ROADS && tile <= HROADPOWER);
  }

  private static boolean continuesFromWest(char tile) {
    return tile == VRAILROAD || tile == HBRIDGE || (tile >= ROADS && tile <= INTERSECTION);
  }

  private static boolean continuesVertically(char tile) {
    return tile == HRAILROAD || tile == VROADPOWER || (tile >= VBRIDGE && tile <= INTERSECTION);
  }
}
