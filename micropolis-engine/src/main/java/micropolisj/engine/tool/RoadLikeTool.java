// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.canAutoBulldozeRRW;

import micropolisj.engine.Micropolis;
import micropolisj.engine.map.CityRect;

/** Stroke of a tool that draws a straight line of road, rail or wire. */
abstract class RoadLikeTool extends ToolStroke {
  RoadLikeTool(Micropolis city, MicropolisTool tool, int xpos, int ypos) {
    super(city, tool, xpos, ypos);
  }

  @Override
  void applyArea(ToolEffectIfc eff) {
    while (true) {
      if (!applyForward(eff)) {
        break;
      }
      if (!applyBackward(eff)) {
        break;
      }
    }
  }

  private boolean applyBackward(ToolEffectIfc eff) {
    boolean anyChange = false;

    CityRect b = getBounds();
    for (int i = b.getHeight() - 1; i >= 0; i--) {
      for (int j = b.getWidth() - 1; j >= 0; j--) {
        ToolEffectIfc tte = new TranslatedToolEffect(eff, b.getX() + j, b.getY() + i);
        anyChange = anyChange || applySingle(tte);
      }
    }
    return anyChange;
  }

  private boolean applyForward(ToolEffectIfc eff) {
    boolean anyChange = false;

    CityRect b = getBounds();
    for (int i = 0; i < b.getHeight(); i++) {
      for (int j = 0; j < b.getWidth(); j++) {
        ToolEffectIfc tte = new TranslatedToolEffect(eff, b.getX() + j, b.getY() + i);
        anyChange = anyChange || applySingle(tte);
      }
    }
    return anyChange;
  }

  @Override
  public CityRect getBounds() {
    // constrain bounds to be a rectangle with
    // either width or height equal to one.

    assert getTool().getSize() == 1;
    if (Math.abs(getXdest() - getXpos()) >= Math.abs(getYdest() - getYpos())) {
      // horizontal line
      CityRect r = new CityRect();
      r.setX(Math.min(getXpos(), getXdest()));
      r.setWidth(Math.abs(getXdest() - getXpos()) + 1);
      r.setY(getYpos());
      r.setHeight(1);
      return r;
    } else {
      // vertical line
      CityRect r = new CityRect();
      r.setX(getXpos());
      r.setWidth(1);
      r.setY(Math.min(getYpos(), getYdest()));
      r.setHeight(Math.abs(getYdest() - getYpos()) + 1);
      return r;
    }
  }

  private boolean applySingle(ToolEffectIfc eff) {
    if (!lay(eff)) {
      return false;
    }
    fixZone(eff);
    return true;
  }

  /**
   * Lays one piece of this tool's line at the origin of {@code eff} and charges for it.
   *
   * @return whether anything could be built there
   */
  abstract boolean lay(ToolEffectIfc eff);

  /** Puts {@code newTile} at the origin of {@code eff} and charges for it. */
  static boolean build(ToolEffectIfc eff, int newTile, int cost) {
    eff.setTile(0, 0, newTile);
    return charge(eff, true, cost);
  }

  /** Charges {@code cost} if something was built. */
  static boolean charge(ToolEffectIfc eff, boolean built, int cost) {
    if (built) {
      eff.spend(cost);
    }
    return built;
  }

  /** Builds on ground that carries nothing to cross, bulldozing it first if that is allowed. */
  boolean buildOnGround(ToolEffectIfc eff, char tile, int newTile, int cost) {
    if (tile == DIRT) {
      return build(eff, newTile, cost);
    }
    if (getCity().isAutoBulldoze() && canAutoBulldozeRRW(tile)) {
      return build(eff, newTile, cost + 1); // autodoze cost
    }
    return false;
  }
}
