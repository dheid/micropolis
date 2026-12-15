// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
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
import static micropolisj.foundation.map.TileConstants.isConductive;
import static micropolisj.foundation.map.TileConstants.neutralizeRoad;

/** Stroke of the power line tool. */
class WireTool extends RoadLikeTool {
  WireTool(ToolTarget target, MicropolisTool tool, int xpos, int ypos) {
    super(target, tool, xpos, ypos, LineNetwork.WIRE);
  }

  @Override
  boolean lay(ToolContext eff) {
    int wireCost = 5;
    int underwaterWireCost = 25;

    char tile = neutralizeRoad(eff.getTile(0, 0));
    return switch (tile) {
      case RIVER, REDGE, CHANNEL -> charge(eff, layUnderwaterWire(eff), underwaterWireCost);
      case ROADS -> build(eff, HROADPOWER, wireCost); // wire on E/W road
      case ROADS2 -> build(eff, VROADPOWER, wireCost); // wire on N/S road
      case LHRAIL -> build(eff, RAILHPOWERV, wireCost); // wire on E/W railroad tracks
      case LVRAIL -> build(eff, RAILVPOWERH, wireCost); // wire on N/S railroad tracks
      default -> buildOnGround(eff, tile, LHPOWER, wireCost);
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
    char bare = neutralizeRoad(tile);
    return isConductive(tile) && bare != HROADPOWER && bare != RAILHPOWERV && bare != HPOWER;
  }

  private static boolean feedsVertically(int tile) {
    char bare = neutralizeRoad(tile);
    return isConductive(tile) && bare != VROADPOWER && bare != RAILVPOWERH && bare != VPOWER;
  }
}
