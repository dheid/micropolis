// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import org.jspecify.annotations.Nullable;

/** Provides global methods for loading tile specifications. */
class Tiles {
  static final Map<String, TileSpec> TILES_BY_NAME = new HashMap<>();
  private static final TileSpec[] TILES = loadTiles();

  private static TileSpec[] loadTiles() {
    Properties tilesRc = new Properties();
    try (Reader reader =
        new InputStreamReader(
            Objects.requireNonNull(Tiles.class.getResourceAsStream("/graphics/tiles.rc")),
            StandardCharsets.UTF_8)) {
      tilesRc.load(reader);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read /graphics/tiles.rc", e);
    }

    String[] tileNames = TileSpec.generateTileNames(tilesRc);
    TileSpec[] specs = new TileSpec[tileNames.length];

    for (int i = 0; i < tileNames.length; i++) {
      String tileName = tileNames[i];
      String rawSpec =
          Objects.requireNonNull(tilesRc.getProperty(tileName), () -> "No tile: " + tileName);

      TileSpec ts = TileSpec.parse(i, tileName, rawSpec, tilesRc);
      TILES_BY_NAME.put(tileName, ts);
      specs[i] = ts;
    }

    for (TileSpec tile : specs) {
      tile.resolveReferences();

      BuildingInfo bi = tile.getBuildingInfo();
      if (bi != null) {
        for (int j = 0; j < bi.memberCount(); j++) {
          int tid = bi.member(j);
          int offx = (bi.width() >= 3 ? -1 : 0) + j % bi.width();
          int offy = (bi.height() >= 3 ? -1 : 0) + j / bi.width();

          if (specs[tid].getOwner() == null && (offx != 0 || offy != 0)) {
            specs[tid].setOwner(tile);
            specs[tid].setOwnerOffsetX(offx);
            specs[tid].setOwnerOffsetY(offy);
          }
        }
      }
    }
    return specs;
  }

  /**
   * Access the specification of a tile number that is known to exist.
   *
   * @throws NullPointerException if there is no tile with the given number
   */
  static TileSpec require(int tileNumber) {
    return Objects.requireNonNull(get(tileNumber), () -> "No tile: " + tileNumber);
  }

  /**
   * Access a tile specification by index number.
   *
   * @return a tile specification, or null if there is no tile with the given number
   */
  public static @Nullable TileSpec get(int tileNumber) {
    return tileNumber >= 0 && tileNumber < TILES.length ? TILES[tileNumber] : null;
  }
}
