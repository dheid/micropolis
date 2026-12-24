// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.HPOWER;
import static micropolisj.foundation.map.TileConstants.HROADPOWER;
import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.LVRAIL;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.RAILVPOWERH;
import static micropolisj.foundation.map.TileConstants.REDGE;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.ROADS2;
import static micropolisj.foundation.map.TileConstants.VPOWER;
import static micropolisj.foundation.map.TileConstants.VROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_HROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS2;
import static micropolisj.foundation.map.TileConstants.WIDE_VROADPOWER;
import static micropolisj.foundation.map.TileConstants.isConductive;
import static micropolisj.foundation.map.TileConstants.neutralizeRoad;
import static micropolisj.foundation.map.TileConstants.normalRoadOf;

import micropolisj.gameplay.setting.Tunable;

/** Stroke of the power line tool. */
class WireTool extends RoadLikeTool {
  WireTool(ToolTarget target, MicropolisTool tool, int xpos, int ypos) {
    super(target, tool, xpos, ypos, LineNetwork.WIRE);
  }

  @Override
  boolean lay(ToolContext eff) {
    char tile = neutralizeRoad(eff.getTile(0, 0));
    if (tile == RIVER || tile == REDGE || tile == CHANNEL) {
      return charge(eff, layUnderwaterWire(eff), getTarget().costOf(Tunable.UNDERWATER_WIRE_COST));
    }
    int wireCost = getTarget().costOf(Tunable.WIRE_COST);
    char crossing = crossingOver(tile);
    return crossing == DIRT
        ? buildOnGround(eff, tile, LHPOWER, wireCost)
        : build(eff, crossing, wireCost);
  }

  /** The tile of a power line across a straight road or rail, or dirt if the line cannot cross. */
  private static char crossingOver(char track) {
    return switch (track) {
      case ROADS -> HROADPOWER;
      case ROADS2 -> VROADPOWER;
      case WIDE_ROADS -> WIDE_HROADPOWER;
      case WIDE_ROADS2 -> WIDE_VROADPOWER;
      case LHRAIL -> RAILHPOWERV;
      case LVRAIL -> RAILVPOWERH;
      default -> DIRT;
    };
  }

  /** Lays a cable if there is a power line next to the water for it to continue. */
  private static boolean layUnderwaterWire(ToolContext eff) {
    if (feedsHorizontally(eff.getTile(1, 0)) || feedsHorizontally(eff.getTile(-1, 0))) {
      eff.setTile(0, 0, VPOWER);
      return true;
    }
    if (feedsVertically(eff.getTile(0, 1)) || feedsVertically(eff.getTile(0, -1))) {
      eff.setTile(0, 0, HPOWER);
      return true;
    }
    return false;
  }

  private static boolean feedsHorizontally(int tile) {
    char bare = normalRoadOf(neutralizeRoad(tile));
    return isConductive(tile) && bare != HROADPOWER && bare != RAILHPOWERV && bare != HPOWER;
  }

  private static boolean feedsVertically(int tile) {
    char bare = normalRoadOf(neutralizeRoad(tile));
    return isConductive(tile) && bare != VROADPOWER && bare != RAILVPOWERH && bare != VPOWER;
  }
}
