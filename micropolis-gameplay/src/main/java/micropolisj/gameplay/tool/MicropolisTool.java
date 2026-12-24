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
import micropolisj.gameplay.setting.Tunable;
import micropolisj.gameplay.setting.Tuning;
import org.jspecify.annotations.Nullable;

/**
 * Enumerates the various tools that can be applied to the map by the user. Call the tool's apply()
 * method to actually use the tool on the map.
 */
@RequiredArgsConstructor
public enum MicropolisTool {
  BULLDOZER(1, Tunable.BULLDOZER_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new Bulldozer(target, xpos, ypos);
    }
  },
  WIRE(1, Tunable.WIRE_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new WireTool(target, this, xpos, ypos);
    }
  },
  ROADS(1, Tunable.ROAD_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new RoadTool(target, this, xpos, ypos);
    }
  },
  WIDE_ROADS(1, Tunable.WIDE_ROAD_COST, CityRule.WIDE_ROADS) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new WideRoadTool(target, this, xpos, ypos);
    }
  },
  RAIL(1, Tunable.RAIL_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new RailTool(target, this, xpos, ypos);
    }
  },
  RESIDENTIAL(3, Tunable.RESIDENTIAL_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ZoneTool(target, this, xpos, ypos, TileConstants.RESCLR);
    }
  },
  COMMERCIAL(3, Tunable.COMMERCIAL_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ZoneTool(target, this, xpos, ypos, TileConstants.COMCLR);
    }
  },
  INDUSTRIAL(3, Tunable.INDUSTRIAL_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ZoneTool(target, this, xpos, ypos, TileConstants.INDCLR);
    }
  },
  FIRE(3, Tunable.FIRE_STATION_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.FIRESTATION);
    }
  },
  POLICE(3, Tunable.POLICE_STATION_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.POLICESTATION);
    }
  },
  STADIUM(4, Tunable.STADIUM_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.STADIUM);
    }
  },
  PARK(1, Tunable.PARK_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ParkTool(target, this, xpos, ypos);
    }
  },
  SEAPORT(4, Tunable.SEAPORT_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.PORT);
    }
  },
  POWERPLANT(4, Tunable.COAL_POWER_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.POWERPLANT);
    }
  },
  NUCLEAR(4, Tunable.NUCLEAR_POWER_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.NUCLEAR);
    }
  },
  WIND(1, Tunable.WIND_POWER_COST, CityRule.WIND_POWER) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.WIND_PLANT);
    }
  },
  SOLAR(3, Tunable.SOLAR_POWER_COST, CityRule.SOLAR_POWER) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.SOLAR_PLANT);
    }
  },
  MUSEUM(3, Tunable.MUSEUM_COST, CityRule.CULTURE) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.MUSEUM);
    }
  },
  STAGE(3, Tunable.STAGE_COST, CityRule.CULTURE) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.OPEN_AIR_STAGE);
    }
  },
  LARGE_PARK(3, Tunable.LARGE_PARK_COST, CityRule.CULTURE) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.LARGE_PARK);
    }
  },
  TRAIN_STATION(3, Tunable.TRAIN_STATION_COST, CityRule.TRAIN_STATIONS) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.TRAIN_STATION);
    }
  },
  CITY_HALL(3, Tunable.CITY_HALL_COST, CityRule.CITY_HALLS) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.CITY_HALL);
    }
  },
  /** Places the next landmark that the city has earned; it costs nothing. */
  LANDMARK(1, /* cost= */ null, CityRule.LANDMARK_REWARDS) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new LandmarkTool(target, xpos, ypos);
    }
  },
  AIRPORT(6, Tunable.AIRPORT_COST) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new BuildingTool(target, this, xpos, ypos, TileConstants.AIRPORT);
    }
  },
  QUERY(1, /* cost= */ null) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ToolStroke(target, this, xpos, ypos);
    }
  },
  /** Writes notes over the map; like the query it changes neither the city nor the funds. */
  CHALK(1, /* cost= */ null) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ToolStroke(target, this, xpos, ypos);
    }
  },
  /** Removes notes written with the chalk. */
  ERASER(1, /* cost= */ null) {
    @Override
    public ToolStroke beginStroke(ToolTarget target, int xpos, int ypos) {
      return new ToolStroke(target, this, xpos, ypos);
    }
  };

  /** Tools at least this wide build around the pointed tile instead of starting at it. */
  static final int CENTERED_TOOL_SIZE = 3;

  @Getter private final int size;

  /** The value that holds the cost of this tool, null for a tool that costs nothing. */
  private final @Nullable Tunable cost;

  private final @Nullable CityRule rule;

  MicropolisTool(int size, @Nullable Tunable cost) {
    this(size, cost, /* rule= */ null);
  }

  /**
   * The cost of this tool in a city with these values, as the GUI shows it when the tool is
   * selected. It does not necessarily reflect the cost charged when a tool is applied, as extra may
   * be charged for clearing land or building over or through water.
   */
  public int costIn(Tuning tuning) {
    return cost == null ? 0 : tuning.get(cost);
  }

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
    return Optional.ofNullable(rule);
  }

  /** Starts using this tool at the given place; drag and apply the returned stroke. */
  public abstract ToolStroke beginStroke(ToolTarget target, int xpos, int ypos);
}
