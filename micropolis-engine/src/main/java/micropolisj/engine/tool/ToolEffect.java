// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.CLEAR;

import lombok.Getter;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.Sound;

/**
 * A tool's view of the city that collects its changes in a {@link ToolPreview} and applies them at
 * once.
 */
public class ToolEffect implements ToolContext {
  @Getter private final ToolPreview preview;
  private final Micropolis city;
  private final int originX;
  private final int originY;

  public ToolEffect(Micropolis city) {
    this(city, 0, 0);
  }

  public ToolEffect(Micropolis city, int xpos, int ypos) {
    this.city = city;
    preview = new ToolPreview();
    originX = xpos;
    originY = ypos;
  }

  @Override
  public int getTile(int dx, int dy) {
    int c = preview.getTile(dx, dy);
    if (c != CLEAR) {
      return c;
    }

    // tiles outside city's boundary assumed to be
    // tile #0 (dirt).
    return city.getCityMap().testBounds(originX + dx, originY + dy)
        ? city.getCityMap().getTile(originX + dx, originY + dy)
        : 0;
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

    if (city.getBudget().getTotalFunds() < preview.getCost()) {
      return ToolResult.INSUFFICIENT_FUNDS;
    }

    boolean anyFound = applyTiles();

    for (SoundInfo si : preview.getSounds()) {
      city.getCityEvents().citySound(si.getSound(), si.getLocation());
    }

    if (anyFound && preview.getCost() != 0) {
      city.spend(preview.getCost());
      return ToolResult.SUCCESS;
    } else {
      return preview.getToolResult();
    }
  }

  private boolean exceedsCity() {
    int left = originX - preview.getOffsetX();
    int top = originY - preview.getOffsetY();
    return left < 0
        || left + preview.getWidth() > city.getCityMap().getWidth()
        || top < 0
        || top + preview.getHeight() > city.getCityMap().getHeight();
  }

  private boolean applyTiles() {
    boolean anyFound = false;
    for (int y = 0; y < preview.getTiles().length; y++) {
      for (int x = 0; x < preview.getTiles()[y].length; x++) {
        int c = preview.getTiles()[y][x];
        if (c != CLEAR) {
          city.getCityMap()
              .setTile(
                  originX + x - preview.getOffsetX(), originY + y - preview.getOffsetY(), (char) c);
          anyFound = true;
        }
      }
    }
    return anyFound;
  }
}
