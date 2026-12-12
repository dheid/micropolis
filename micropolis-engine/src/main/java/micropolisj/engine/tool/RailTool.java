// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.CHANNEL;
import static micropolisj.engine.map.TileConstants.HRAIL;
import static micropolisj.engine.map.TileConstants.HRAILROAD;
import static micropolisj.engine.map.TileConstants.LHPOWER;
import static micropolisj.engine.map.TileConstants.LHRAIL;
import static micropolisj.engine.map.TileConstants.LVPOWER;
import static micropolisj.engine.map.TileConstants.RAILHPOWERV;
import static micropolisj.engine.map.TileConstants.RAILVPOWERH;
import static micropolisj.engine.map.TileConstants.REDGE;
import static micropolisj.engine.map.TileConstants.RIVER;
import static micropolisj.engine.map.TileConstants.ROADS;
import static micropolisj.engine.map.TileConstants.ROADS2;
import static micropolisj.engine.map.TileConstants.VRAIL;
import static micropolisj.engine.map.TileConstants.VRAILROAD;
import static micropolisj.engine.map.TileConstants.neutralizeRoad;

import micropolisj.engine.Micropolis;

/** Stroke of the rail tool. */
class RailTool extends RoadLikeTool {
  RailTool(Micropolis city, MicropolisTool tool, int xpos, int ypos) {
    super(city, tool, xpos, ypos);
  }

  @Override
  boolean lay(ToolContext eff) {
    final int railCost = 20;
    final int tunnelCost = 100;

    char tile = neutralizeRoad(eff.getTile(0, 0));
    return switch (tile) {
      case RIVER, REDGE, CHANNEL -> charge(eff, layTunnel(eff), tunnelCost);
      case LHPOWER -> build(eff, RAILVPOWERH, railCost); // rail on power
      case LVPOWER -> build(eff, RAILHPOWERV, railCost); // rail on power
      case ROADS -> build(eff, VRAILROAD, railCost); // rail on road (case 1)
      case ROADS2 -> build(eff, HRAILROAD, railCost); // rail on road (case 2)
      default -> buildOnGround(eff, tile, LHRAIL, railCost);
    };
  }

  /** Lays a tunnel if there is track next to the water for it to continue. */
  private static boolean layTunnel(ToolContext eff) {
    char east = neutralizeRoad(eff.getTile(1, 0));
    char west = neutralizeRoad(eff.getTile(-1, 0));
    if (continuesFromEast(east) || continuesFromWest(west)) {
      eff.setTile(0, 0, HRAIL);
      return true;
    }

    char south = neutralizeRoad(eff.getTile(0, 1));
    char north = neutralizeRoad(eff.getTile(0, -1));
    if (continuesVertically(south) || continuesVertically(north)) {
      eff.setTile(0, 0, VRAIL);
      return true;
    }
    return false;
  }

  private static boolean continuesFromEast(char tile) {
    return tile == RAILHPOWERV || tile == HRAIL || (tile >= LHRAIL && tile <= HRAILROAD);
  }

  private static boolean continuesFromWest(char tile) {
    return tile == RAILHPOWERV || tile == HRAIL || (tile > VRAIL && tile < VRAILROAD);
  }

  private static boolean continuesVertically(char tile) {
    return tile == RAILVPOWERH || tile == VRAILROAD || (tile > HRAIL && tile < HRAILROAD);
  }
}
