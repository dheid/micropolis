// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.map;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.tool.CursorTools;

/**
 * The tile the keyboard builds on. The arrow keys move it, the view follows it and the apply key
 * begins and finishes the stroke, so that building and querying need no mouse at all.
 */
@RequiredArgsConstructor
public final class MapCursor {
  private final MapView view;
  private final CursorTools tools;
  private int x;
  private int y;
  private boolean placed;

  /** Whether the keys, not the mouse, put the cursor where it stands. */
  @Getter private boolean movedByKeys;

  /** Moves the cursor by that many tiles, or shows it first while it is off screen. */
  public void move(int dx, int dy) {
    if (isOnScreen()) {
      moveTo(new CityLocation(x + dx, y + dy));
    } else {
      moveTo(middleOfView());
    }
  }

  /** Moves the cursor by that many screenfuls of the view. */
  public void moveByScreen(int dx, int dy) {
    int tile = view.getTileSize();
    move(dx * (shownWidth() / tile), dy * (shownHeight() / tile));
  }

  /** Shows the cursor where it stands, or in the middle of the view while it is off screen. */
  public void show() {
    if (isOnScreen()) {
      tools.showAt(x, y);
    } else {
      moveTo(middleOfView());
    }
  }

  /** Remembers where the mouse points, so that the keys carry on from there. */
  public void placeAt(CityLocation at) {
    x = at.getX();
    y = at.getY();
    placed = true;
    movedByKeys = false;
  }

  /**
   * Begins the stroke at the cursor, or applies the one being drawn; while the cursor is off screen
   * it only shows it, so that no key builds where the player cannot see it.
   */
  public void apply() {
    if (!isOnScreen()) {
      show();
      return;
    }
    if (tools.isDrawing()) {
      tools.finishDrawing();
    } else {
      tools.beginAt(x, y);
    }
  }

  // the view moves at once, so there is no animation that "reduce motion" would stop
  private void moveTo(CityLocation to) {
    x = Math.clamp(to.getX(), 0, view.getColumns() - 1);
    y = Math.clamp(to.getY(), 0, view.getRows() - 1);
    placed = true;
    movedByKeys = true;
    if (tools.isDrawing()) {
      tools.drawTo(x, y);
    } else {
      tools.showAt(x, y);
    }
    view.reveal(new CityLocation(x, y));
  }

  private boolean isOnScreen() {
    return placed && view.showsWhole(new CityLocation(x, y));
  }

  private CityLocation middleOfView() {
    return view.tileAt(shownWidth() / 2, shownHeight() / 2);
  }

  // the part of the view that the map fills, which is smaller than the view at a small zoom
  private int shownWidth() {
    return Math.min(view.getWidth(), view.getColumns() * view.getTileSize() - view.getOriginX());
  }

  private int shownHeight() {
    return Math.min(view.getHeight(), view.getRows() * view.getTileSize() - view.getOriginY());
  }
}
