// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.FOUNTAIN;
import static micropolisj.foundation.map.TileConstants.WOODS2;

import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.setting.Tunable;

/** Stroke of the park tool, which plants trees or a fountain. */
class ParkTool extends ToolStroke {
  ParkTool(ToolTarget target, MicropolisTool tool, int xpos, int ypos) {
    super(target, tool, xpos, ypos);
  }

  @Override
  public CityRect getBounds() {
    return isStraight() ? CityRect.lineBetween(getLocation(), getDestination()) : super.getBounds();
  }

  @Override
  void apply1(ToolContext eff) {
    if (!eff.clearSpot(getTarget())) {
      return;
    }

    int z = isInPreview() ? 0 : getTarget().getRandom().nextInt(5);
    int tile = z < 4 ? WOODS2 + z : FOUNTAIN;

    eff.spend(getTarget().costOf(Tunable.PARK_COST));
    eff.setTile(0, 0, tile);
  }
}
