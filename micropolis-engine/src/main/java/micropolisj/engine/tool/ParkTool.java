// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.FOUNTAIN;
import static micropolisj.engine.map.TileConstants.WOODS2;
import static micropolisj.engine.map.TileConstants.isRubble;

import micropolisj.engine.Micropolis;
import micropolisj.engine.map.CityRect;

/** Stroke of the park tool, which plants trees or a fountain. */
class ParkTool extends ToolStroke {
  ParkTool(Micropolis city, MicropolisTool tool, int xpos, int ypos) {
    super(city, tool, xpos, ypos);
  }

  @Override
  public CityRect getBounds() {
    return isStraight() ? lineBounds() : super.getBounds();
  }

  @Override
  void apply1(ToolContext eff) {
    int cost = getTool().getCost();

    if (eff.getTile(0, 0) != DIRT) {
      // some sort of bulldozing is necessary
      if (!getCity().getSettings().getOptions().autoBulldoze()) {
        eff.setToolResult(ToolResult.UH_OH);
        return;
      }

      // FIXME- use a canAutoBulldoze-style function here
      if (isRubble(eff.getTile(0, 0))) {
        // this tile can be auto-bulldozed
        cost++;
      } else {
        // cannot be auto-bulldozed
        eff.setToolResult(ToolResult.UH_OH);
        return;
      }
    }

    int z = isInPreview() ? 0 : getCity().getRandom().nextInt(5);
    int tile = z < 4 ? WOODS2 + z : FOUNTAIN;

    eff.spend(cost);
    eff.setTile(0, 0, tile);
  }
}
