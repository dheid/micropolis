// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import static micropolisj.foundation.map.TileConstants.CLEAR;

import java.awt.Color;
import java.awt.Graphics;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.PlannedTilesView;

/**
 * Draws what the tool plans over what is built: ghosts of the planned tiles in a frame. The frame
 * tells them from built ones without color, because ghosts of gray tiles such as roads differ
 * little in lightness. A black line next to a white one stands out on any ground.
 */
@RequiredArgsConstructor
final class PlannedTiles {
  private final PlannedTilesView preview;
  private final TileImages images;

  /** Draws over the tile at {@code x}, {@code y}, whose top left corner is at the given pixel. */
  void paint(Graphics g, int x, int y, int left, int top) {
    int planned = preview.getTile(x, y);
    if (planned == CLEAR) {
      return;
    }
    g.drawImage(images.getPreviewImage(planned), left, top, null);
    g.setColor(Color.BLACK);
    paintOpenSides(g, x, y, left, top, images.getTileWidth());
    g.setColor(Color.WHITE);
    paintOpenSides(g, x, y, left + 1, top + 1, images.getTileWidth() - 2);
  }

  /** Draws the sides of a square that do not touch another planned tile. */
  private void paintOpenSides(Graphics g, int x, int y, int left, int top, int size) {
    if (preview.getTile(x, y - 1) == CLEAR) {
      g.fillRect(left, top, size, 1);
    }
    if (preview.getTile(x, y + 1) == CLEAR) {
      g.fillRect(left, top + size - 1, size, 1);
    }
    if (preview.getTile(x - 1, y) == CLEAR) {
      g.fillRect(left, top, 1, size);
    }
    if (preview.getTile(x + 1, y) == CLEAR) {
      g.fillRect(left + size - 1, top, 1, size);
    }
  }
}
