// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.connectedRail;
import static micropolisj.engine.map.TileConstants.connectedRoad;
import static micropolisj.engine.map.TileConstants.connectedWire;
import static micropolisj.engine.map.TileConstants.isRailDynamic;
import static micropolisj.engine.map.TileConstants.isRoadDynamic;
import static micropolisj.engine.map.TileConstants.isWireDynamic;
import static micropolisj.engine.map.TileConstants.railConnectsEast;
import static micropolisj.engine.map.TileConstants.railConnectsNorth;
import static micropolisj.engine.map.TileConstants.railConnectsSouth;
import static micropolisj.engine.map.TileConstants.railConnectsWest;
import static micropolisj.engine.map.TileConstants.roadConnectsEast;
import static micropolisj.engine.map.TileConstants.roadConnectsNorth;
import static micropolisj.engine.map.TileConstants.roadConnectsSouth;
import static micropolisj.engine.map.TileConstants.roadConnectsWest;
import static micropolisj.engine.map.TileConstants.wireConnectsEast;
import static micropolisj.engine.map.TileConstants.wireConnectsNorth;
import static micropolisj.engine.map.TileConstants.wireConnectsSouth;
import static micropolisj.engine.map.TileConstants.wireConnectsWest;

import lombok.Getter;
import lombok.Setter;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.map.CityRect;

/** One use of a tool, from pressing the mouse button to releasing it. */
public class ToolStroke {
  @Getter private final Micropolis city;
  @Getter private final MicropolisTool tool;
  @Getter @Setter private int xpos;
  @Getter @Setter private int ypos;
  @Getter @Setter private int xdest;
  @Getter @Setter private int ydest;
  @Getter private boolean inPreview;

  ToolStroke(Micropolis city, MicropolisTool tool, int xpos, int ypos) {
    this.city = city;
    this.tool = tool;
    this.xpos = xpos;
    this.ypos = ypos;
    xdest = xpos;
    ydest = ypos;
  }

  static void fixZone(ToolContext eff) {
    fixSingle(eff);

    // "fix" the cells to the north, west, east, and south
    fixSingle(new TranslatedToolEffect(eff, 0, -1));
    fixSingle(new TranslatedToolEffect(eff, -1, 0));
    fixSingle(new TranslatedToolEffect(eff, 1, 0));
    fixSingle(new TranslatedToolEffect(eff, 0, 1));
  }

  private static void fixSingle(ToolContext eff) {
    int tile = eff.getTile(0, 0);

    if (isRoadDynamic(tile)) {
      // cleanup road
      int adjTile = 0;

      // check road to north
      if (roadConnectsSouth(eff.getTile(0, -1))) {
        adjTile |= 1;
      }

      // check road to east
      if (roadConnectsWest(eff.getTile(1, 0))) {
        adjTile |= 2;
      }

      // check road to south
      if (roadConnectsNorth(eff.getTile(0, 1))) {
        adjTile |= 4;
      }

      // check road to west
      if (roadConnectsEast(eff.getTile(-1, 0))) {
        adjTile |= 8;
      }

      eff.setTile(0, 0, connectedRoad(adjTile));
    } // endif on a road tile
    else if (isRailDynamic(tile)) {
      // cleanup Rail
      int adjTile = 0;

      // check rail to north
      if (railConnectsSouth(eff.getTile(0, -1))) {
        adjTile |= 1;
      }

      // check rail to east
      if (railConnectsWest(eff.getTile(1, 0))) {
        adjTile |= 2;
      }

      // check rail to south
      if (railConnectsNorth(eff.getTile(0, 1))) {
        adjTile |= 4;
      }

      // check rail to west
      if (railConnectsEast(eff.getTile(-1, 0))) {
        adjTile |= 8;
      }

      eff.setTile(0, 0, connectedRail(adjTile));
    } // end if on a rail tile
    else if (isWireDynamic(tile)) {
      // Cleanup Wire
      int adjTile = 0;

      // check wire to north
      if (wireConnectsSouth(eff.getTile(0, -1))) {
        adjTile |= 1;
      }

      // check wire to east
      if (wireConnectsWest(eff.getTile(1, 0))) {
        adjTile |= 2;
      }

      // check wire to south
      if (wireConnectsNorth(eff.getTile(0, 1))) {
        adjTile |= 4;
      }

      // check wire to west
      if (wireConnectsEast(eff.getTile(-1, 0))) {
        adjTile |= 8;
      }

      eff.setTile(0, 0, connectedWire(adjTile));
    } // end if on a rail tile
  }

  public ToolPreview getPreview() {
    ToolEffect eff = new ToolEffect(city);
    inPreview = true;
    try {
      applyArea(eff);
    } finally {
      inPreview = false;
    }
    return eff.getPreview();
  }

  /** Whether applying this stroke removes a building too large to lose by a single click. */
  @SuppressWarnings("PMD.NonPrivateMethodCanBeStatic") // hook that subclasses override
  public boolean demolishesLargeBuilding() {
    return false;
  }

  public ToolResult apply() {
    ToolEffect eff = new ToolEffect(city);
    applyArea(eff);
    return eff.apply();
  }

  void applyArea(ToolContext eff) {
    CityRect r = getBounds();

    for (int i = 0; i < r.getHeight(); i += tool.getSize()) {
      for (int j = 0; j < r.getWidth(); j += tool.getSize()) {
        apply1(new TranslatedToolEffect(eff, r.getX() + j, r.getY() + i));
      }
    }
  }

  /**
   * Applies the tool to the single spot at the origin of {@code eff}. Every tool that changes the
   * map overrides this or {@link #applyArea}; the query tool does neither.
   */
  void apply1(ToolContext eff) {
    throw new IllegalStateException("unexpected tool: " + tool);
  }

  public void dragTo(int xdest, int ydest) {
    this.xdest = xdest;
    this.ydest = ydest;
  }

  public CityRect getBounds() {
    CityRect r = new CityRect();

    r.setX(xpos);
    if (tool.getSize() >= 3) {
      r.setX(r.getX() - 1);
    }
    if (xdest >= xpos) {
      r.setWidth(((xdest - xpos) / tool.getSize() + 1) * tool.getSize());
    } else {
      r.setWidth(((xpos - xdest) / tool.getSize() + 1) * tool.getSize());
      r.setX(r.getX() + tool.getSize() - r.getWidth());
    }

    r.setY(ypos);
    if (tool.getSize() >= 3) {
      r.setY(r.getY() - 1);
    }
    if (ydest >= ypos) {
      r.setHeight(((ydest - ypos) / tool.getSize() + 1) * tool.getSize());
    } else {
      r.setHeight(((ypos - ydest) / tool.getSize() + 1) * tool.getSize());
      r.setY(r.getY() + tool.getSize() - r.getHeight());
    }

    return r;
  }

  public CityLocation getLocation() {
    return new CityLocation(xpos, ypos);
  }

  static void fixBorder(ToolContext eff, int width, int height) {
    for (int x = 0; x < width; x++) {
      fixZone(new TranslatedToolEffect(eff, x, 0));
      fixZone(new TranslatedToolEffect(eff, x, height - 1));
    }
    for (int y = 1; y < height - 1; y++) {
      fixZone(new TranslatedToolEffect(eff, 0, y));
      fixZone(new TranslatedToolEffect(eff, width - 1, y));
    }
  }
}
