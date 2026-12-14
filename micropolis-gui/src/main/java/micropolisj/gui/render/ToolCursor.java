// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.render;

import static micropolisj.gui.render.ColorParser.parseColor;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ResourceBundle;
import java.util.Set;
import micropolisj.client.text.GuiStrings;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.map.CityRect;
import micropolisj.engine.tool.MicropolisTool;

/**
 * The frame around the tiles the current tool would change, with a cross on those on which it
 * cannot build: a shape, so that it shows without color.
 */
record ToolCursor(CityRect rect, Color borderColor, Color fillColor, Set<CityLocation> blocked) {
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private static final String KEY_PREFIX = "tool.";

  /** The name of the colors that every tool shares. */
  private static final String ANY_TOOL = "*";

  /** The cursor in the colors of the tool, with a cross on every blocked tile. */
  static ToolCursor forTool(CityRect rect, MicropolisTool tool, Set<CityLocation> blocked) {
    return new ToolCursor(
        rect, color(tool.name(), ".border"), color(tool.name(), ".bgcolor"), Set.copyOf(blocked));
  }

  /** The cursor in the colors that every tool shares. */
  static ToolCursor plain(CityRect rect) {
    return new ToolCursor(rect, color(ANY_TOOL, ".border"), color(ANY_TOOL, ".bgcolor"), Set.of());
  }

  private static Color color(String tool, String suffix) {
    String key = KEY_PREFIX + tool + suffix;
    return parseColor(
        STRINGS.getString(STRINGS.containsKey(key) ? key : KEY_PREFIX + ANY_TOOL + suffix));
  }

  /** The pixels the cursor covers on a map with tiles of this size. */
  Rectangle bounds(int tileWidth, int tileHeight) {
    return new Rectangle(
        rect.getX() * tileWidth - 4,
        rect.getY() * tileHeight - 4,
        rect.getWidth() * tileWidth + 8,
        rect.getHeight() * tileHeight + 8);
  }

  void paint(Graphics g, int tileWidth, int tileHeight) {
    int x0 = rect.getX() * tileWidth;
    int x1 = (rect.getX() + rect.getWidth()) * tileWidth;
    int y0 = rect.getY() * tileHeight;
    int y1 = (rect.getY() + rect.getHeight()) * tileHeight;

    g.setColor(Color.BLACK);
    g.fillRect(x0 - 1, y0 - 1, x1 - (x0 - 1), 1);
    g.fillRect(x0 - 1, y0, 1, y1 - y0);
    g.fillRect(x0 - 3, y1 + 3, x1 + 4 - (x0 - 3), 1);
    g.fillRect(x1 + 3, y0 - 3, 1, y1 + 3 - (y0 - 3));

    g.setColor(Color.WHITE);
    g.fillRect(x0 - 4, y0 - 4, x1 + 4 - (x0 - 4), 1);
    g.fillRect(x0 - 4, y0 - 3, 1, y1 + 4 - (y0 - 3));
    g.fillRect(x0 - 1, y1, x1 + 1 - (x0 - 1), 1);
    g.fillRect(x1, y0 - 1, 1, y1 - (y0 - 1));

    g.setColor(borderColor);
    g.fillRect(x0 - 3, y0 - 3, x1 + 1 - (x0 - 3), 2);
    g.fillRect(x1 + 1, y0 - 3, 2, y1 + 1 - (y0 - 3));
    g.fillRect(x0 - 1, y1 + 1, x1 + 3 - (x0 - 1), 2);
    g.fillRect(x0 - 3, y0 - 1, 2, y1 + 3 - (y0 - 1));

    g.setColor(fillColor);
    g.fillRect(x0, y0, x1 - x0, y1 - y0);

    for (CityLocation tile : blocked) {
      cross(g, tile.getX() * tileWidth, tile.getY() * tileHeight, tileWidth, tileHeight);
    }
  }

  /** A white cross with a black edge, which stands out on any ground. */
  private static void cross(Graphics g, int left, int top, int width, int height) {
    Graphics2D lines = (Graphics2D) g.create();
    int right = left + width - 3;
    int bottom = top + height - 3;
    lines.setColor(Color.BLACK);
    lines.setStroke(new BasicStroke(4));
    lines.drawLine(left + 2, top + 2, right, bottom);
    lines.drawLine(left + 2, bottom, right, top + 2);
    lines.setColor(Color.WHITE);
    lines.setStroke(new BasicStroke(2));
    lines.drawLine(left + 2, top + 2, right, bottom);
    lines.drawLine(left + 2, bottom, right, top + 2);
    lines.dispose();
  }
}
