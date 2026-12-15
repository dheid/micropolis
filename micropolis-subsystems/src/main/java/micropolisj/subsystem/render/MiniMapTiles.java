// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import static micropolisj.foundation.map.TileConstants.CLEAR;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.isConductive;
import static micropolisj.foundation.map.TileConstants.isConstructed;
import static micropolisj.foundation.map.TileConstants.isRailAny;
import static micropolisj.foundation.map.TileConstants.isRoadAny;
import static micropolisj.foundation.map.TileConstants.isZoneAny;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.awt.Color;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.IntPredicate;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.MapSource;

/** Draws the tiles of the small map as the map state shows them. */
@RequiredArgsConstructor
final class MiniMapTiles {
  static final int TILE_SIZE = 3;
  // written straight into ARGB images, so the alpha byte makes them visible
  private static final int UNPOWERED = 0xff6666e6; // lightblue
  private static final int POWERED = 0xffff0000; // red
  private static final int CONDUCTIVE = 0xffbfbfbf; // lightgray
  private static final int LAST_UNDEVELOPED_TILE = 63;
  private static final int ALREADY_DRAWN = -1;

  // the map states that show every tile as it is are missing
  private static final Map<MapState, TileRule> RULES =
      new EnumMap<>(
          Map.of(
              MapState.RESIDENTIAL,
              zonesOnly(TileConstants::isResidentialZoneAny),
              MapState.COMMERCIAL,
              zonesOnly(TileConstants::isCommercialZone),
              MapState.INDUSTRIAL,
              zonesOnly(TileConstants::isIndustrialZone),
              MapState.TRANSPORT,
              (img, city, x, y, tile) -> withoutBuildings(tile),
              MapState.TRAFFIC_OVERLAY,
              (img, city, x, y, tile) ->
                  shaded(
                      img,
                      x,
                      y,
                      city.overlays().trafficDensity().valueAt(x, y),
                      withoutBuildings(tile)),
              MapState.POWER_OVERLAY,
              MiniMapTiles::powerTile,
              MapState.LANDVALUE_OVERLAY,
              (img, city, x, y, tile) ->
                  shaded(img, x, y, city.overlays().landValue().valueAt(x, y), tile)));

  private final TileImages tileImages;

  /** An image of the whole city in which the tiles within the clip are drawn. */
  BufferedImage draw(MapSource city, MapState state, Rectangle clip) {
    int width = city.tiles().getWidth();
    int height = city.tiles().getHeight();
    BufferedImage img =
        new BufferedImage(width * TILE_SIZE, height * TILE_SIZE, BufferedImage.TYPE_INT_ARGB);

    int minX = Math.max(0, clip.x / TILE_SIZE);
    int minY = Math.max(0, clip.y / TILE_SIZE);
    int maxX = Math.min(width, 1 + (clip.x + clip.width - 1) / TILE_SIZE);
    int maxY = Math.min(height, 1 + (clip.y + clip.height - 1) / TILE_SIZE);

    for (int y = minY; y < maxY; y++) {
      for (int x = minX; x < maxX; x++) {
        int tile = shownTile(img, city, state, x, y);
        if (tile != ALREADY_DRAWN) {
          paintTile(img, x, y, tile);
        }
      }
    }
    return img;
  }

  /** The tile to paint at this place in the map state, or that it is already drawn. */
  private static int shownTile(BufferedImage img, MapSource city, MapState state, int x, int y) {
    int tile = city.tiles().getTile(x, y);
    TileRule rule = RULES.get(state);
    return rule == null ? tile : rule.shownTile(img, city, x, y, tile);
  }

  private static TileRule zonesOnly(IntPredicate shown) {
    return (img, city, x, y, tile) -> isZoneAny(tile) && !shown.test(tile) ? DIRT : tile;
  }

  private static int withoutBuildings(int tile) {
    return isConstructed(tile) && !isRoadAny(tile) && !isRailAny(tile) ? DIRT : tile;
  }

  private static int powerTile(BufferedImage img, MapSource city, int x, int y, int rawTile) {
    if ((rawTile & LOMASK) <= LAST_UNDEVELOPED_TILE) {
      return rawTile & LOMASK;
    }
    if (isZoneCenter(rawTile)) {
      fill(img, x, y, city.tiles().isTilePowered(x, y) ? POWERED : UNPOWERED);
    } else if (isConductive(rawTile)) {
      fill(img, x, y, CONDUCTIVE);
    } else {
      return DIRT;
    }
    return ALREADY_DRAWN;
  }

  // a value high enough to be shown replaces the tile by its color
  private static int shaded(BufferedImage img, int x, int y, int value, int tile) {
    Color color = OverlayShading.level(value);
    if (color == null) {
      return tile;
    }
    fill(img, x, y, color.getRGB());
    return CLEAR;
  }

  private static void fill(BufferedImage img, int x, int y, int pixel) {
    for (int yy = 0; yy < TILE_SIZE; yy++) {
      for (int xx = 0; xx < TILE_SIZE; xx++) {
        img.setRGB(x * TILE_SIZE + xx, y * TILE_SIZE + yy, pixel);
      }
    }
  }

  private void paintTile(BufferedImage img, int x, int y, int tile) {
    assert tile >= 0;
    BufferedImage tileImage = tileImages.getTileImage(tile);

    for (int yy = 0; yy < TILE_SIZE; yy++) {
      for (int xx = 0; xx < TILE_SIZE; xx++) {
        img.setRGB(x * TILE_SIZE + xx, y * TILE_SIZE + yy, tileImage.getRGB(xx, yy));
      }
    }
  }
}
