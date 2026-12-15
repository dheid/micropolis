// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import java.awt.Color;
import java.awt.Graphics;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntFunction;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.OverlayView;
import org.jspecify.annotations.Nullable;

/** The colors of the values on the small map and the shading of its overlays. */
final class OverlayShading {
  private static final Color VAL_LOW = new Color(0xbfbfbf);
  private static final Color VAL_MEDIUM = new Color(0xffff00);
  private static final Color VAL_HIGH = new Color(0xff7f00);
  private static final Color VAL_VERYHIGH = new Color(0xff0000);
  private static final Color VAL_PLUS = new Color(0x007f00);
  private static final Color VAL_VERYPLUS = new Color(0x00e600);
  private static final Color VAL_MINUS = new Color(0xff7f00);
  private static final Color VAL_VERYMINUS = new Color(0xffff00);
  // the values from which the next color is shown
  private static final int LOW_FROM = 50;
  private static final int MEDIUM_FROM = 100;
  private static final int HIGH_FROM = 150;
  private static final int VERY_HIGH_FROM = 200;
  // rates of growth beyond these, in either direction, are shown
  private static final int GROWTH_FROM = 20;
  private static final int STRONG_GROWTH_FROM = 100;
  // makes weak pollution visible
  private static final int POLLUTION_OFFSET = 10;

  // the maps without an overlay drawn over whole sections are missing
  private static final Map<MapState, Function<CityOverlays, OverlayView>> OVERLAYS =
      new EnumMap<>(
          Map.of(
              MapState.POLICE_OVERLAY, CityOverlays::policeCoverage,
              MapState.FIRE_OVERLAY, CityOverlays::fireCoverage,
              MapState.CRIME_OVERLAY, CityOverlays::crime,
              MapState.POLLUTE_OVERLAY, CityOverlays::pollution,
              MapState.GROWTHRATE_OVERLAY, CityOverlays::growthRate,
              MapState.POPDEN_OVERLAY, CityOverlays::populationDensity));

  private OverlayShading() {}

  /** The color of a value of the city, {@code null} if it is too low to be shown. */
  static @Nullable Color level(int value) {
    if (value < LOW_FROM) {
      return null;
    } else if (value < MEDIUM_FROM) {
      return VAL_LOW;
    } else if (value < HIGH_FROM) {
      return VAL_MEDIUM;
    } else if (value < VERY_HIGH_FROM) {
      return VAL_HIGH;
    } else {
      return VAL_VERYHIGH;
    }
  }

  private static @Nullable Color growth(int rate) {
    if (rate > STRONG_GROWTH_FROM) {
      return VAL_VERYPLUS;
    } else if (rate > GROWTH_FROM) {
      return VAL_PLUS;
    } else if (rate < -STRONG_GROWTH_FROM) {
      return VAL_VERYMINUS;
    } else if (rate < -GROWTH_FROM) {
      return VAL_MINUS;
    } else {
      return null;
    }
  }

  /** Shades the map of the state with its overlay, if it is one drawn over whole sections. */
  static void paint(Graphics g, MapSource city, MapState state, int tileSize) {
    Function<CityOverlays, OverlayView> overlay = OVERLAYS.get(state);
    if (overlay != null) {
      paintCells(g, overlay.apply(city.overlays()), tileSize, colors(state));
    }
  }

  private static IntFunction<@Nullable Color> colors(MapState state) {
    if (state == MapState.GROWTHRATE_OVERLAY) {
      return OverlayShading::growth;
    }
    int offset = state == MapState.POLLUTE_OVERLAY ? POLLUTION_OFFSET : 0;
    return value -> level(offset + value);
  }

  private static void paintCells(
      Graphics g, OverlayView map, int tileSize, IntFunction<@Nullable Color> colors) {
    int size = map.getCellSize() * tileSize;

    for (int y = 0; y < map.getRows(); y++) {
      for (int x = 0; x < map.getColumns(); x++) {
        Color color = colors.apply(map.cellAt(x, y));
        if (color != null) {
          g.setColor(color);
          g.fillRect(x * size, y * size, size, size);
        }
      }
    }
  }
}
