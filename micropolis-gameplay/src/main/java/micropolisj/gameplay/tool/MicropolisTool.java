// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.setting.CityRule;

/**
 * Enumerates the various tools that can be applied to the map by the user. Call the tool's apply()
 * method to actually use the tool on the map.
 */
@RequiredArgsConstructor
public enum MicropolisTool {
  BULLDOZER(1, 1) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new Bulldozer(target, xpos, ypos);
    }
  },
  WIRE(1, 5) { // cost=25 for underwater
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new WireTool(target, this, xpos, ypos);
    }
  },
  ROADS(1, 10) { // cost=50 for over water
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new RoadTool(target, this, xpos, ypos);
    }
  },
  WIDE_ROADS(1, 30) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new WideRoadTool(target, this, xpos, ypos);
    }
  },
  RAIL(1, 20) { // cost=100 for underwater
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new RailTool(target, this, xpos, ypos);
    }
  },
  RESIDENTIAL(3, 100) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ZoneTool(target, this, xpos, ypos, TileConstants.RESCLR);
    }
  },
  COMMERCIAL(3, 100) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ZoneTool(target, this, xpos, ypos, TileConstants.COMCLR);
    }
  },
  INDUSTRIAL(3, 100) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ZoneTool(target, this, xpos, ypos, TileConstants.INDCLR);
    }
  },
  FIRE(3, 500) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.FIRESTATION);
    }
  },
  POLICE(3, 500) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.POLICESTATION);
    }
  },
  STADIUM(4, 5000) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.STADIUM);
    }
  },
  PARK(1, 10) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ParkTool(target, this, xpos, ypos);
    }
  },
  SEAPORT(4, 3000) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.PORT);
    }
  },
  POWERPLANT(4, 3000) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.POWERPLANT);
    }
  },
  NUCLEAR(4, 5000) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.NUCLEAR);
    }
  },
  WIND(1, 500) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.WIND_PLANT);
    }
  },
  SOLAR(3, 4000) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.SOLAR_PLANT);
    }
  },
  MUSEUM(3, 2000) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.MUSEUM);
    }
  },
  STAGE(3, 1500) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.OPEN_AIR_STAGE);
    }
  },
  LARGE_PARK(3, 800) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.LARGE_PARK);
    }
  },
  TRAIN_STATION(3, 1500) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.TRAIN_STATION);
    }
  },
  CITY_HALL(3, 5000) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.CITY_HALL);
    }
  },
  AIRPORT(6, 10_000) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.AIRPORT);
    }
  },
  QUERY(1, 0) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ToolStroke(target, this, xpos, ypos);
    }
  },
  /** Writes notes over the map; like the query it changes neither the city nor the funds. */
  CHALK(1, 0) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ToolStroke(target, this, xpos, ypos);
    }
  },
  /** Removes notes written with the chalk. */
  ERASER(1, 0) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ToolStroke(target, this, xpos, ypos);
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

  /** Whether using this tool can change the city; the query and the chalk tools never do. */
  public boolean changesCity() {
    return this != QUERY && this != CHALK && this != ERASER;
  }

  /** The tiles this tool covers when used at that place; the wider ones build around it. */
  public CityRect areaAt(int x, int y) {
    int offset = size >= CENTERED_TOOL_SIZE ? 1 : 0;
    return new CityRect(x - offset, y - offset, size, size);
  }

  /** The rule of the modern mode that offers this tool, empty for a tool of the original. */
  public Optional<CityRule> getRule() {
    return switch (this) {
      case WIND -> Optional.of(CityRule.WIND_POWER);
      case SOLAR -> Optional.of(CityRule.SOLAR_POWER);
      case MUSEUM, STAGE, LARGE_PARK -> Optional.of(CityRule.CULTURE);
      case TRAIN_STATION -> Optional.of(CityRule.TRAIN_STATIONS);
      case CITY_HALL -> Optional.of(CityRule.CITY_HALLS);
      case WIDE_ROADS -> Optional.of(CityRule.WIDE_ROADS);
      default -> Optional.empty();
    };
  }

  /** Starts using this tool at the given place; drag and apply the returned stroke. */
  public abstract ToolStroke beginStroke(ToolTarget target, int xpos, int ypos);
}
