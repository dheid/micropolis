// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static java.util.Map.entry;
import static micropolisj.foundation.map.TileConstants.getTileBehavior;

import java.util.HashMap;
import java.util.Map;
import micropolisj.foundation.map.Tiles;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import org.jspecify.annotations.Nullable;

/** Lets the tile behaviors act on the map, one band of columns at a time. */
public final class MapScan {

  private final CityMap map;

  /**
   * The behavior of each tile by its number, none for a tile that does nothing. A table, because
   * the scan asks for every tile of the map once a week, and the tile definitions name the behavior
   * as a text.
   */
  private final @Nullable TileBehavior[] behaviors = new TileBehavior[Tiles.count()];

  /**
   * @param modern the behaviors of the buildings of the modern mode, by their names; they are
   *     handed in, because their package builds on this one
   */
  public MapScan(CityParts parts, Map<String, TileBehavior> modern) {
    map = parts.getMap();
    // by the names that the tile definitions use; only looked up, never iterated
    Map<String, TileBehavior> named = new HashMap<>(modern);
    named.putAll(
        Map.ofEntries(
            entry("FIRE", new TerrainBehavior(parts, TerrainKind.FIRE)),
            entry("FLOOD", new TerrainBehavior(parts, TerrainKind.FLOOD)),
            entry("RADIOACTIVE", new TerrainBehavior(parts, TerrainKind.RADIOACTIVE)),
            entry("ROAD", new TerrainBehavior(parts, TerrainKind.ROAD)),
            entry("RAIL", new TerrainBehavior(parts, TerrainKind.RAIL)),
            entry("EXPLOSION", new TerrainBehavior(parts, TerrainKind.EXPLOSION)),
            entry("RESIDENTIAL", new ResidentialZone(parts)),
            entry("HOSPITAL_CHURCH", new HospitalChurch(parts)),
            entry("COMMERCIAL", new CommercialZone(parts)),
            entry("INDUSTRIAL", new IndustrialZone(parts)),
            entry("COAL", new PowerPlant(parts)),
            entry("NUCLEAR", new NuclearPowerPlant(parts)),
            entry("FIRESTATION", new FireStation(parts)),
            entry("POLICESTATION", new PoliceStation(parts)),
            entry("STADIUM_EMPTY", new EmptyStadium(parts)),
            entry("STADIUM_FULL", new FullStadium(parts)),
            entry("AIRPORT", new Airport(parts)),
            entry("SEAPORT", new Seaport(parts))));
    for (int tile = 0; tile < behaviors.length; tile++) {
      behaviors[tile] = behaviorOf(tile, named);
    }
  }

  /** Scans the columns from {@code firstColumn} up to, but not including, {@code endColumn}. */
  public void scan(int firstColumn, int endColumn) {
    for (int x = firstColumn; x < endColumn; x++) {
      for (int y = 0; y < map.getHeight(); y++) {
        scanTile(x, y);
      }
    }
  }

  private void scanTile(int xpos, int ypos) {
    int tile = map.getTile(xpos, ypos);
    TileBehavior behavior = tile < behaviors.length ? behaviors[tile] : null;
    if (behavior != null) {
      behavior.processTile(xpos, ypos);
    }
  }

  private static @Nullable TileBehavior behaviorOf(int tile, Map<String, TileBehavior> named) {
    String name = getTileBehavior(tile);
    if (name == null) {
      return null; // nothing to do
    }
    TileBehavior behavior = named.get(name);
    if (behavior == null) {
      throw new IllegalStateException("Unknown behavior: " + name);
    }
    return behavior;
  }
}
