// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.tool;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.CityRect;
import micropolisj.engine.map.TileConstants;

/**
 * Enumerates the various tools that can be applied to the map by the user. Call the tool's apply()
 * method to actually use the tool on the map.
 */
@RequiredArgsConstructor
public enum MicropolisTool {
  BULLDOZER(1, 1) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new Bulldozer(engine, xpos, ypos);
    }
  },
  WIRE(1, 5) { // cost=25 for underwater
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new WireTool(engine, this, xpos, ypos);
    }
  },
  ROADS(1, 10) { // cost=50 for over water
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new RoadTool(engine, this, xpos, ypos);
    }
  },
  RAIL(1, 20) { // cost=100 for underwater
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new RailTool(engine, this, xpos, ypos);
    }
  },
  RESIDENTIAL(3, 100) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new ZoneTool(engine, this, xpos, ypos, TileConstants.RESCLR);
    }
  },
  COMMERCIAL(3, 100) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new ZoneTool(engine, this, xpos, ypos, TileConstants.COMCLR);
    }
  },
  INDUSTRIAL(3, 100) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new ZoneTool(engine, this, xpos, ypos, TileConstants.INDCLR);
    }
  },
  FIRE(3, 500) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new BuildingTool(engine, this, xpos, ypos, TileConstants.FIRESTATION);
    }
  },
  POLICE(3, 500) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new BuildingTool(engine, this, xpos, ypos, TileConstants.POLICESTATION);
    }
  },
  STADIUM(4, 5000) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new BuildingTool(engine, this, xpos, ypos, TileConstants.STADIUM);
    }
  },
  PARK(1, 10) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new ParkTool(engine, this, xpos, ypos);
    }
  },
  SEAPORT(4, 3000) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new BuildingTool(engine, this, xpos, ypos, TileConstants.PORT);
    }
  },
  POWERPLANT(4, 3000) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new BuildingTool(engine, this, xpos, ypos, TileConstants.POWERPLANT);
    }
  },
  NUCLEAR(4, 5000) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new BuildingTool(engine, this, xpos, ypos, TileConstants.NUCLEAR);
    }
  },
  AIRPORT(6, 10_000) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new BuildingTool(engine, this, xpos, ypos, TileConstants.AIRPORT);
    }
  },
  QUERY(1, 0) {
    @Override
    public ToolStroke beginStroke(Micropolis engine, int xpos, int ypos) {
      return new ToolStroke(engine, this, xpos, ypos);
    }
  };

  /** Tools at least this wide build around the pointed tile instead of starting at it. */
  static final int CENTERED_TOOL_SIZE = 3;

  @Getter private final int size;

  /**
   * This is the cost displayed in the GUI when the tool is selected. It does not necessarily
   * reflect the cost charged when a tool is applied, as extra may be charged for clearing land or
   * building over or through water.
   */
  @Getter private final int cost;

  /** The tiles this tool covers when used at that place; the wider ones build around it. */
  public CityRect areaAt(int x, int y) {
    int offset = size >= CENTERED_TOOL_SIZE ? 1 : 0;
    return new CityRect(x - offset, y - offset, size, size);
  }

  /** Starts using this tool at the given place; drag and apply the returned stroke. */
  public abstract ToolStroke beginStroke(Micropolis engine, int xpos, int ypos);
}
