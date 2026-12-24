// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.isRubble;

import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.setting.Tunable;

/** What a tool sees of and does to the city, relative to the tile it is applied to. */
public interface ToolContext {
  /**
   * Gets the tile at a relative location.
   *
   * @return a non-negative tile identifier
   */
  int getTile(int dx, int dy);

  /** Notes that nothing can be built at a relative location, because of what stands there. */
  void block(int dx, int dy, PlacementProblem problem);

  void makeSound(int dx, int dy, Sound sound);

  /** Sets the tile value at a relative location. */
  void setTile(int dx, int dy, int tileValue);

  /** Deduct an amount from the controller's cash funds. */
  void spend(int amount);

  void setToolResult(ToolResult tr);

  /**
   * Makes the tile at the origin ready for something of a single tile. Auto-bulldozing clears
   * rubble for the price of the bulldozer; anything else is in the way.
   *
   * @return whether the tile is free
   */
  default boolean clearSpot(ToolTarget target) {
    int tile = getTile(0, 0);
    if (tile == DIRT) {
      return true;
    }
    if (target.isAutoBulldoze() && isRubble(tile)) {
      spend(target.costOf(Tunable.BULLDOZER_COST));
      return true;
    }
    block(0, 0, PlacementProblem.onTile(tile & NUMBER_MASK));
    setToolResult(ToolResult.UH_OH);
    return false;
  }

  /**
   * Whether the bulldozer may clear the tile at the origin: a tile that can be bulldozed itself, or
   * a part of a zone whose center tile is no longer intact.
   */
  default boolean isTileDozeable() {
    int myTile = getTile(0, 0);
    TileSpec ts = Tiles.require(myTile);
    if (ts.isCanBulldoze()) {
      return true;
    }

    TileSpec owner = ts.getOwner();
    if (owner != null) {
      // part of a zone; only bulldozeable if the owner tile is
      // no longer intact.

      int baseTile = getTile(-ts.getOwnerOffsetX(), -ts.getOwnerOffsetY());
      return owner.getTileNumber() != baseTile;
    }

    return false;
  }
}
