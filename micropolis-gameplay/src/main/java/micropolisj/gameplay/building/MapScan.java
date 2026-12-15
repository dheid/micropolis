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

import java.util.Map;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;

/** Lets the tile behaviors act on the map, one band of columns at a time. */
public final class MapScan {

  private final CityMap map;

  /** The behaviors by the names that the tile definitions use; only looked up, never iterated. */
  private final Map<String, TileBehavior> behaviors;

  public MapScan(CityParts parts) {
    map = parts.getMap();
    behaviors =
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
            entry("SEAPORT", new Seaport(parts)));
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
    String name = getTileBehavior(map.getTile(xpos, ypos));
    if (name == null) {
      return; // nothing to do
    }
    TileBehavior behavior = behaviors.get(name);
    if (behavior == null) {
      throw new IllegalStateException("Unknown behavior: " + name);
    }
    behavior.processTile(xpos, ypos);
  }
}
