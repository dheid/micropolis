// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import static micropolisj.foundation.map.TileConstants.LIGHTNINGBOLT;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.Setter;
import micropolisj.foundation.map.PlannedTilesView;
import micropolisj.foundation.map.TileView;
import micropolisj.subsystem.platform.Scheduler;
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
  void paint(Graphics g, TileView city, TileImages images, @Nullable PlannedTilesView preview) {
    Rectangle clip = g.getClipBounds();
    int tileWidth = images.getTileWidth();
    int tileHeight = images.getTileHeight();
    int minX = Math.max(0, clip.x / tileWidth);
    int minY = Math.max(0, clip.y / tileHeight);
    int maxX = Math.min(city.getWidth(), 1 + (clip.x + clip.width - 1) / tileWidth);
    int maxY = Math.min(city.getHeight(), 1 + (clip.y + clip.height - 1) / tileHeight);

    PlannedTiles planned = preview == null ? null : new PlannedTiles(preview, images);
    for (int y = minY; y < maxY; y++) {
      for (int x = maxX - 1; x >= minX; x--) {
        int left = x * tileWidth + (shakeStep == 0 ? 0 : shakeOffset(y));
        int top = y * tileHeight;
        g.drawImage(images.getTileImage(builtTile(city, x, y)), left, top, null);
        if (planned != null) {
          planned.paint(g, x, y, left, top);
        }
      }
    }
  }

  private int builtTile(TileView city, int x, int y) {
    int cell = city.getTile(x, y);
    if (isZoneCenter(cell) && !city.isTilePowered(x, y)) {
      blinker.unpowered(x, y);
      if (blinker.isOn() || reducedMotion) {
        cell = LIGHTNINGBOLT;
      }
    }
    return cell;
  }

  private int shakeOffset(int row) {
    return (int) Math.round(4.0 * StrictMath.sin((shakeStep + row / 2) / 2.0));
  }
}
