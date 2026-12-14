// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.foundation.map;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.Map;
import org.jspecify.annotations.Nullable;

/** Links a tile to the tiles that its attributes name. */
final class TileReferences {
  private static final int BUILDING_PART_FIELDS = 3;

  private final Map<String, TileSpec> tilesByName;

  TileReferences(Map<String, TileSpec> tilesByName) {
    this.tilesByName = Map.copyOf(tilesByName);
  }

  void resolve(TileSpec tile) {
    tile.setAnimNext(named(tile.getAttribute("becomes")));
    tile.setOnPower(named(tile.getAttribute("onpower")));
    tile.setOnShutdown(named(tile.getAttribute("onshutdown")));
    String buildingPart = tile.getAttribute("building-part");
    if (buildingPart != null) {
      resolveBuildingPart(tile, buildingPart);
    }
    String building = tile.getAttribute("building");
    if (building != null) {
      tile.setBuildingInfo(BuildingInfo.parse(building, tile.getTileNumber()));
    }
  }

  private @Nullable TileSpec named(@Nullable String name) {
    return name != null ? tilesByName.get(name) : null;
  }

  private void resolveBuildingPart(TileSpec tile, String text) {
    String[] parts = text.split(",", -1);
    checkArgument(parts.length == BUILDING_PART_FIELDS, "Invalid building-part specification");

    tile.setOwner(named(parts[0]));
    tile.setOwnerOffsetX(Integer.parseInt(parts[1]));
    tile.setOwnerOffsetY(Integer.parseInt(parts[2]));

    assert tile.getOwner() != null;
    assert tile.getOwnerOffsetX() != 0 || tile.getOwnerOffsetY() != 0;
  }
}
