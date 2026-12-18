// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.presentation.client.layout;

import micropolisj.presentation.client.minimap.MiniMapLayout;
import micropolisj.presentation.client.setting.ScreenArea;

/**
 * The room the parts of the main window need, in device independent pixels at an interface size of
 * 100 %: the menu bar (0 where the system shows the menus), the status row, the tools left of the
 * map, the graphs below it, the side panel right of it and the dividers between them.
 */
public record WindowLayout(
    int menuBarHeight,
    int statusHeight,
    int statusWidth,
    int toolsWidth,
    int sideWidth,
    int graphsHeight,
    int dividerWidth) {

  /** The smallest map that is still worth playing on. */
  private static final int MAP_WIDTH = 320;

  private static final int MAP_HEIGHT = 200;

  // the side panel shows the mini map of the only map size and the bars of its three parts
  private static final int CITY_WIDTH = 120;
  private static final int CITY_HEIGHT = 100;
  private static final int SIDE_BARS_HEIGHT = 3 * 24;

  /**
   * The smallest size of the window at the interface size {@code zoom}: all parts open, but never
   * larger than the usable area of the {@code screen}.
   */
  public WindowSize minimum(float zoom, ScreenArea screen) {
    int width = Math.max(partsWidth(), statusWidth);
    return new WindowSize(
        Math.min(scaled(width, zoom), screen.width()),
        Math.min(scaled(partsHeight(), zoom), screen.height()));
  }

  /** Whether a window this wide has no room for the side panel beside the other parts. */
  public boolean crowdsSidePanel(int width, float zoom) {
    return width < scaled(partsWidth(), zoom);
  }

  /** Whether a window this high has no room for the graphs below the map. */
  public boolean crowdsGraphs(int height, float zoom) {
    return height < scaled(partsHeight(), zoom);
  }

  private int partsWidth() {
    return toolsWidth + dividerWidth + MAP_WIDTH + dividerWidth + sideWidth;
  }

  private int partsHeight() {
    int mapColumn = MAP_HEIGHT + dividerWidth + graphsHeight;
    int sideColumn = MiniMapLayout.heightFor(CITY_WIDTH, CITY_HEIGHT) + SIDE_BARS_HEIGHT;
    return menuBarHeight + statusHeight + Math.max(mapColumn, sideColumn);
  }

  private static int scaled(int length, float zoom) {
    return Math.round(length * zoom);
  }
}
