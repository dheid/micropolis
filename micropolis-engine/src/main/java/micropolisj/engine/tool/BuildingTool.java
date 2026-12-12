// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.tool;

import micropolisj.engine.Micropolis;

/** Stroke of a tool that places a whole building at once. */
class BuildingTool extends ZoneTool {
  BuildingTool(Micropolis city, MicropolisTool tool, int xpos, int ypos, int base) {
    super(city, tool, xpos, ypos, base);
  }

  @Override
  public void dragTo(int xdest, int ydest) {
    setXpos(xdest);
    setYpos(ydest);
    this.setXdest(xdest);
    this.setYdest(ydest);
  }
}
