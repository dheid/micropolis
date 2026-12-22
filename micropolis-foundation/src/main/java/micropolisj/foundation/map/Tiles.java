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
  private static final @Nullable TileSpec[] SPECS = loadTiles();

  private Tiles() {}

  private static @Nullable TileSpec[] loadTiles() {
    Properties tilesRc = TileRecipe.load();

    @Nullable String[] tileNames = TileSpec.generateTileNames(tilesRc);
    @Nullable TileSpec[] specs = new TileSpec[tileNames.length];
    Map<String, TileSpec> tilesByName = new HashMap<>();

    for (int i = 0; i < tileNames.length; i++) {
      String tileName = tileNames[i];
      // a number without a tile stays empty
      specs[i] = tileName == null ? null : read(i, tileName, tilesRc);
      if (tileName != null) {
        tilesByName.put(tileName, specs[i]);
      }
    }

    TileReferences references = new TileReferences(tilesByName);
    for (TileSpec tile : specs) {
      if (tile != null) {
        references.resolve(tile);
        claimMembers(tile, specs);
      }
    }
    return specs;
  }

  private static TileSpec read(int number, String name, Properties tilesRc) {
    String rawSpec = checkNotNull(tilesRc.getProperty(name), "No tile: %s", name);
    return TileSpec.parse(number, name, rawSpec, tilesRc);
  }

  /** Makes the tile the owner of the other tiles of its building. */
  private static void claimMembers(TileSpec tile, @Nullable TileSpec... specs) {
    BuildingInfo bi = tile.getBuildingInfo();
    if (bi == null) {
      return;
    }
    for (int j = 0; j < bi.memberCount(); j++) {
      TileSpec member = checkNotNull(specs[bi.member(j)], "No tile: %s", (int) bi.member(j));
      int offx = bi.offsetX(j);
      int offy = bi.offsetY(j);

      if (member.getOwner() == null && (offx != 0 || offy != 0)) {
        member.setOwner(tile);
        member.setOwnerOffsetX(offx);
        member.setOwnerOffsetY(offy);
      }
    }
  }

  /** The highest tile number plus one; numbers below it may have no tile. */
  public static int count() {
    return SPECS.length;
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
