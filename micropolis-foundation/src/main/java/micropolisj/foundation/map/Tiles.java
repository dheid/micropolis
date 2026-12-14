// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.map;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.jspecify.annotations.Nullable;

/** Provides global methods for loading tile specifications. */
public final class Tiles {
  private static final TileSpec[] SPECS = loadTiles();

  private Tiles() {}

  private static TileSpec[] loadTiles() {
    Properties tilesRc = TileRecipe.load();

    String[] tileNames = TileSpec.generateTileNames(tilesRc);
    TileSpec[] specs = new TileSpec[tileNames.length];
    Map<String, TileSpec> tilesByName = new HashMap<>();

    for (int i = 0; i < tileNames.length; i++) {
      String tileName = tileNames[i];
      String rawSpec = checkNotNull(tilesRc.getProperty(tileName), "No tile: %s", tileName);

      TileSpec ts = TileSpec.parse(i, tileName, rawSpec, tilesRc);
      tilesByName.put(tileName, ts);
      specs[i] = ts;
    }

    TileReferences references = new TileReferences(tilesByName);
    for (TileSpec tile : specs) {
      references.resolve(tile);
      claimMembers(tile, specs);
    }
    return specs;
  }

  /** Makes the tile the owner of the other tiles of its building. */
  private static void claimMembers(TileSpec tile, TileSpec... specs) {
    BuildingInfo bi = tile.getBuildingInfo();
    if (bi == null) {
      return;
    }
    for (int j = 0; j < bi.memberCount(); j++) {
      TileSpec member = specs[bi.member(j)];
      int offx = bi.offsetX(j);
      int offy = bi.offsetY(j);

      if (member.getOwner() == null && (offx != 0 || offy != 0)) {
        member.setOwner(tile);
        member.setOwnerOffsetX(offx);
        member.setOwnerOffsetY(offy);
      }
    }
  }

  /**
   * Access the specification of a tile number that is known to exist.
   *
   * @throws NullPointerException if there is no tile with the given number
   */
  public static TileSpec require(int tileNumber) {
    return checkNotNull(get(tileNumber), "No tile: %s", tileNumber);
  }

  /**
   * Access a tile specification by index number.
   *
   * @return a tile specification, or null if there is no tile with the given number
   */
  public static @Nullable TileSpec get(int tileNumber) {
    return tileNumber >= 0 && tileNumber < SPECS.length ? SPECS[tileNumber] : null;
  }
}
