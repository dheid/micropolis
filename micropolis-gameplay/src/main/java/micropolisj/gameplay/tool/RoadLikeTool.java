// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.canAutoBulldozeRrw;

import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.setting.Tunable;

/** Stroke of a tool that draws a straight line of road, rail or wire. */
abstract class RoadLikeTool extends ToolStroke {
  private final LineNetwork network;

  RoadLikeTool(ToolTarget target, MicropolisTool tool, int xpos, int ypos, LineNetwork network) {
    super(target, tool, xpos, ypos);
    this.network = network;
  }

  @Override
  void applyArea(ToolContext eff) {
    while (true) {
      if (!applyForward(eff)) {
        break;
      }
      if (!applyBackward(eff)) {
        break;
      }
    }
    network.noteGaps(eff, getBounds());
  }

  private boolean applyBackward(ToolContext eff) {
    boolean anyChange = false;

    CityRect b = getBounds();
    for (int i = b.getHeight() - 1; i >= 0; i--) {
      for (int j = b.getWidth() - 1; j >= 0; j--) {
        anyChange = anyChange || applySingle(eff, b.getX() + j, b.getY() + i);
      }
    }
    return anyChange;
  }

  private boolean applyForward(ToolContext eff) {
    boolean anyChange = false;

    CityRect b = getBounds();
    for (int i = 0; i < b.getHeight(); i++) {
      for (int j = 0; j < b.getWidth(); j++) {
        anyChange = anyChange || applySingle(eff, b.getX() + j, b.getY() + i);
      }
    }
    return anyChange;
  }

  @Override
  public CityRect getBounds() {
    assert getTool().getSize() == 1;
    return CityRect.lineBetween(getLocation(), getDestination());
  }

  private boolean applySingle(ToolContext base, int x, int y) {
    ToolContext eff = new TranslatedToolEffect(base, x, y);
    if (!lay(eff)) {
      return false;
    }
    Connections.fixZone(eff);
    return true;
  }

  /**
   * Lays one piece of this tool's line at the origin of {@code eff} and charges for it.
   *
   * @return whether anything could be built there
   */
  abstract boolean lay(ToolContext eff);

  /** Puts {@code newTile} at the origin of {@code eff} and charges for it. */
  static boolean build(ToolContext eff, int newTile, int cost) {
    eff.setTile(0, 0, newTile);
    return charge(eff, /* built= */ true, cost);
  }

  /** Charges {@code cost} if something was built. */
  static boolean charge(ToolContext eff, boolean built, int cost) {
    if (built) {
      eff.spend(cost);
    }
    return built;
  }

  /** Builds on ground that carries nothing to cross, bulldozing it first if that is allowed. */
  boolean buildOnGround(ToolContext eff, char tile, int newTile, int cost) {
    if (tile == DIRT) {
      return build(eff, newTile, cost);
    }
    if (getTarget().isAutoBulldoze() && canAutoBulldozeRrw(tile)) {
      return build(eff, newTile, cost + getTarget().costOf(Tunable.BULLDOZER_COST));
    }
    return false;
  }
}
