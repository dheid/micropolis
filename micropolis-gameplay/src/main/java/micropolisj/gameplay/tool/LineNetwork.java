// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.TileConstants;

/** Lines whose tiles change their shape to join the neighboring tiles of the same network. */
enum LineNetwork {
  ROAD,
  RAIL,
  WIRE;

  boolean covers(int tile) {
    return switch (this) {
      case ROAD -> TileConstants.isRoadDynamic(tile);
      case RAIL -> TileConstants.isRailDynamic(tile);
      case WIRE -> TileConstants.isWireDynamic(tile);
    };
  }

  /** Notes the tiles of the line on which this network neither runs already nor could be laid. */
  void noteGaps(ToolContext eff, CityRect line) {
    for (int y = line.getY(); y < line.getY() + line.getHeight(); y++) {
      for (int x = line.getX(); x < line.getX() + line.getWidth(); x++) {
        int tile = eff.getTile(x, y) & TileConstants.NUMBER_MASK;
        if (!runsOver(TileConstants.neutralizeRoad(tile))) {
          eff.block(x, y, PlacementProblem.onTile(tile));
        }
      }
    }
  }

  /** Whether a line of this network runs over the tile, which has no traffic on it. */
  private boolean runsOver(char tile) {
    return switch (this) {
      case ROAD ->
          (tile >= TileConstants.ROADBASE && tile <= TileConstants.VROADPOWER)
              || TileConstants.isWideRoad(tile)
              || tile == TileConstants.HRAILROAD
              || tile == TileConstants.VRAILROAD;
      case RAIL ->
          (tile >= TileConstants.HRAIL && tile <= TileConstants.VRAILROAD)
              || tile == TileConstants.RAILHPOWERV
              || tile == TileConstants.RAILVPOWERH;
      case WIRE ->
          (tile >= TileConstants.HPOWER && tile <= TileConstants.RAILVPOWERH)
              || tile == TileConstants.HROADPOWER
              || tile == TileConstants.VROADPOWER;
    };
  }

  /** The tile at the origin of {@code eff}, shaped to join its neighbors. */
  int connect(ToolContext eff) {
    int neighbors = 0;
    if (joinsSouthward(eff.getTile(0, -1))) {
      neighbors |= 1;
    }
    if (joinsWestward(eff.getTile(1, 0))) {
      neighbors |= 2;
    }
    if (joinsNorthward(eff.getTile(0, 1))) {
      neighbors |= 4;
    }
    if (joinsEastward(eff.getTile(-1, 0))) {
      neighbors |= 8;
    }
    int shaped = shape(neighbors);
    // a wide road keeps its width while it changes its shape
    return TileConstants.isWideRoad(eff.getTile(0, 0)) ? TileConstants.wideRoadOf(shaped) : shaped;
  }

  private boolean joinsSouthward(int tile) {
    return switch (this) {
      case ROAD -> TileConstants.roadConnectsSouth(tile);
      case RAIL -> TileConstants.railConnectsSouth(tile);
      case WIRE -> TileConstants.wireConnectsSouth(tile);
    };
  }

  private boolean joinsWestward(int tile) {
    return switch (this) {
      case ROAD -> TileConstants.roadConnectsWest(tile);
      case RAIL -> TileConstants.railConnectsWest(tile);
      case WIRE -> TileConstants.wireConnectsWest(tile);
    };
  }

  private boolean joinsNorthward(int tile) {
    return switch (this) {
      case ROAD -> TileConstants.roadConnectsNorth(tile);
      case RAIL -> TileConstants.railConnectsNorth(tile);
      case WIRE -> TileConstants.wireConnectsNorth(tile);
    };
  }

  private boolean joinsEastward(int tile) {
    return switch (this) {
      case ROAD -> TileConstants.roadConnectsEast(tile);
      case RAIL -> TileConstants.railConnectsEast(tile);
      case WIRE -> TileConstants.wireConnectsEast(tile);
    };
  }

  private int shape(int neighbors) {
    return switch (this) {
      case ROAD -> TileConstants.connectedRoad(neighbors);
      case RAIL -> TileConstants.connectedRail(neighbors);
      case WIRE -> TileConstants.connectedWire(neighbors);
    };
  }
}
