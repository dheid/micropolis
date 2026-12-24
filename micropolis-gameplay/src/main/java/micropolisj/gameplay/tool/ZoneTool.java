// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.canAutoBulldozeZ;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.OptionalInt;
import micropolisj.foundation.map.BuildingInfo;
import micropolisj.foundation.map.Tiles;
import micropolisj.gameplay.setting.Tunable;

/** Stroke of a tool that places zones, one for every zone-sized square of the dragged area. */
class ZoneTool extends ToolStroke {
  private final int base;

  ZoneTool(ToolTarget target, MicropolisTool tool, int xpos, int ypos, int base) {
    super(target, tool, xpos, ypos);
    this.base = base;
  }

  @Override
  void apply1(ToolContext eff) {
    assert isZoneCenter(base);

    BuildingInfo bi =
        checkNotNull(Tiles.require(base).getBuildingInfo(), "Cannot applyZone to #%s", base);

    OptionalInt cost = constructionCost(eff, bi);
    if (cost.isEmpty()) {
      eff.setToolResult(ToolResult.UH_OH);
      return;
    }

    eff.spend(cost.getAsInt());
    place(eff, bi);
    Connections.fixBorder(eff, bi.width(), bi.height());
  }

  /** The price including clearing the site, empty if something there cannot be cleared. */
  private OptionalInt constructionCost(ToolContext eff, BuildingInfo bi) {
    int cost = getTool().costIn(getTarget().getTuning());
    int clearingCost = getTarget().costOf(Tunable.BULLDOZER_COST);
    boolean obstructed = false;
    for (int rowNum = 0; rowNum < bi.height(); rowNum++) {
      for (int columnNum = 0; columnNum < bi.width(); columnNum++) {
        int tileValue = eff.getTile(columnNum, rowNum) & NUMBER_MASK;
        if (tileValue != DIRT) {
          if (!getTarget().isAutoBulldoze() || !canAutoBulldozeZ((char) tileValue)) {
            eff.block(columnNum, rowNum, PlacementProblem.onTile(tileValue));
            obstructed = true;
          }
          cost += clearingCost;
        }
      }
    }
    return obstructed ? OptionalInt.empty() : OptionalInt.of(cost);
  }

  private static void place(ToolContext eff, BuildingInfo bi) {
    int i = 0;
    for (int rowNum = 0; rowNum < bi.height(); rowNum++) {
      for (int columnNum = 0; columnNum < bi.width(); columnNum++) {
        eff.setTile(columnNum, rowNum, (char) bi.member(i));
        i++;
      }
    }
  }
}
