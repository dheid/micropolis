// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.CLEAR;

import lombok.Getter;
import micropolisj.gameplay.event.Sound;

/**
 * A tool's view of the city that collects its changes in a {@link ToolPreview} and applies them at
 * once.
 */
public class ToolEffect implements ToolContext {
  @Getter private final ToolPreview preview;
  private final ToolTarget target;
  private final int originX;
  private final int originY;

  ToolEffect(ToolTarget target) {
    this(target, 0, 0);
  }

  ToolEffect(ToolTarget target, int xpos, int ypos) {
    this.target = target;
    preview = new ToolPreview();
    originX = xpos;
    originY = ypos;
  }

  /** The effects a stroke has planned already, relative to the origin of the city. */
  ToolEffect(ToolTarget target, ToolPreview planned) {
    this.target = target;
    preview = planned;
    originX = 0;
    originY = 0;
  }

  /** Whether the bulldozer would clear the tile at this place; a city file stores that. */
  public static boolean isDozeableAt(ToolTarget target, int xpos, int ypos) {
    return new ToolEffect(target, xpos, ypos).isTileDozeable();
  }

  @Override
  public int getTile(int dx, int dy) {
    int c = preview.getTile(dx, dy);
    if (c != CLEAR) {
      return c;
    }

    // tiles outside city's boundary assumed to be
    // tile #0 (dirt).
    return target.testBounds(originX + dx, originY + dy)
        ? target.getTile(originX + dx, originY + dy)
        : 0;
  }

  @Override
  public void block(int dx, int dy, PlacementProblem problem) {
    preview.block(dx, dy, problem);
  }

  @Override
  public void makeSound(int dx, int dy, Sound sound) {
    preview.makeSound(dx, dy, sound);
  }

  @Override
  public void setTile(int dx, int dy, int tileValue) {
    preview.setTile(dx, dy, tileValue);
  }

  @Override
  public void spend(int amount) {
    preview.spend(amount);
  }

  @Override
  public void setToolResult(ToolResult tr) {
    preview.setToolResult(tr);
  }

  ToolResult apply() {
    if (exceedsCity()) {
      return ToolResult.UH_OH;
    }

    if (!isAffordable()) {
      return ToolResult.INSUFFICIENT_FUNDS;
    }

    boolean anyFound = applyTiles();

    for (SoundInfo si : preview.getSounds()) {
      target.citySound(si.getSound(), si.getLocation());
    }

    if (!anyFound) {
      return preview.getToolResult();
    }
    if (preview.getCost() != 0) {
      target.spend(preview.getCost());
    }
    return ToolResult.SUCCESS;
  }

  /** Whether {@link #apply} would change the city: it reaches a tile, inside, that can be paid. */
  boolean isApplicable() {
    return preview.getWidth() > 0 && !exceedsCity() && isAffordable();
  }

  private boolean isAffordable() {
    return target.getTotalFunds() >= preview.getCost();
  }

  private boolean exceedsCity() {
    int left = originX - preview.getOffsetX();
    int top = originY - preview.getOffsetY();
    return left < 0
        || left + preview.getWidth() > target.getWidth()
        || top < 0
        || top + preview.getHeight() > target.getHeight();
  }

  private boolean applyTiles() {
    boolean anyFound = false;
    boolean gridTouched = false;
    for (int y = 0; y < preview.getTiles().length; y++) {
      for (int x = 0; x < preview.getTiles()[y].length; x++) {
        int c = preview.getTiles()[y][x];
        if (c != CLEAR) {
          int tileX = originX + x - preview.getOffsetX();
          int tileY = originY + y - preview.getOffsetY();
          gridTouched |= GridTiles.touchesGrid(target.getTile(tileX, tileY), c);
          target.setTile(tileX, tileY, (char) c);
          anyFound = true;
        }
      }
    }
    if (gridTouched) {
      target.gridChanged();
    }
    return anyFound;
  }
}
