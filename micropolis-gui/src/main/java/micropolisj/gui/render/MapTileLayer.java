// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.render;

import static micropolisj.engine.map.TileConstants.CLEAR;
import static micropolisj.engine.map.TileConstants.LIGHTNINGBOLT;
import static micropolisj.engine.map.TileConstants.isZoneCenter;

import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.Setter;
import micropolisj.engine.Micropolis;
import micropolisj.engine.tool.ToolPreview;
import micropolisj.gui.platform.Scheduler;
import org.jspecify.annotations.Nullable;

/** The tiles of the large map: blinking where power is missing and shaking in an earthquake. */
final class MapTileLayer {
  private final ZoneBlinker blinker;
  private int shakeStep;

  @Setter(AccessLevel.PACKAGE)
  private boolean reducedMotion;

  MapTileLayer(Scheduler scheduler, Consumer<Point> repaintZone) {
    blinker = new ZoneBlinker(scheduler, repaintZone);
  }

  void startBlinking() {
    blinker.start();
  }

  void stopBlinking() {
    blinker.stop();
  }

  void setBlinking(boolean blinking) {
    if (blinking) {
      blinker.resume();
    } else {
      blinker.pause();
    }
  }

  void shake(int step) {
    shakeStep = reducedMotion ? 0 : step;
  }

  /** Draws the tiles within the clip, with the preview of the tool over them. */
  void paint(Graphics g, Micropolis city, TileImages images, @Nullable ToolPreview preview) {
    Rectangle clip = g.getClipBounds();
    int tileWidth = images.getTileWidth();
    int tileHeight = images.getTileHeight();
    int minX = Math.max(0, clip.x / tileWidth);
    int minY = Math.max(0, clip.y / tileHeight);
    int maxX = Math.min(city.getWidth(), 1 + (clip.x + clip.width - 1) / tileWidth);
    int maxY = Math.min(city.getHeight(), 1 + (clip.y + clip.height - 1) / tileHeight);

    for (int y = minY; y < maxY; y++) {
      for (int x = maxX - 1; x >= minX; x--) {
        g.drawImage(
            images.getTileImage(shownTile(city, preview, x, y)),
            x * tileWidth + (shakeStep == 0 ? 0 : shakeOffset(y)),
            y * tileHeight,
            null);
      }
    }
  }

  private int shownTile(Micropolis city, @Nullable ToolPreview preview, int x, int y) {
    int cell = city.getTile(x, y);
    if (isZoneCenter(cell) && !city.isTilePowered(x, y)) {
      blinker.unpowered(x, y);
      if (blinker.isOn() || reducedMotion) {
        cell = LIGHTNINGBOLT;
      }
    }

    if (preview != null) {
      int previewed = preview.getTile(x, y);
      if (previewed != CLEAR) {
        cell = previewed;
      }
    }
    return cell;
  }

  private int shakeOffset(int row) {
    return (int) Math.round(4.0 * StrictMath.sin((shakeStep + row / 2) / 2.0));
  }
}
