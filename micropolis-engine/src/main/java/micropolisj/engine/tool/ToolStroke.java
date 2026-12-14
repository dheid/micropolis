// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.tool;

import lombok.Getter;
import lombok.Setter;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.map.CityRect;

/** One use of a tool, from pressing the mouse button to releasing it. */
public class ToolStroke {
  /** Tools at least this wide build around the pointed tile instead of starting at it. */
  private static final int CENTERED_TOOL_SIZE = 3;

  @Getter private final Micropolis city;
  @Getter private final MicropolisTool tool;
  @Getter @Setter private int xpos;
  @Getter @Setter private int ypos;
  @Getter @Setter private int xdest;
  @Getter @Setter private int ydest;
  @Getter private boolean inPreview;

  /** Whether the player wants a straight line; only tools that fill an area care. */
  @Getter @Setter private boolean straight;

  ToolStroke(Micropolis city, MicropolisTool tool, int xpos, int ypos) {
    this.city = city;
    this.tool = tool;
    this.xpos = xpos;
    this.ypos = ypos;
    xdest = xpos;
    ydest = ypos;
  }

  public ToolPreview getPreview() {
    ToolEffect eff = new ToolEffect(city);
    inPreview = true;
    try {
      applyArea(eff);
    } finally {
      inPreview = false;
    }
    return eff.getPreview();
  }

  /** Whether applying this stroke removes a building too large to lose by a single click. */
  @SuppressWarnings("PMD.NonPrivateMethodCanBeStatic") // hook that subclasses override
  public boolean demolishesLargeBuilding() {
    return false;
  }

  public ToolResult apply() {
    ToolEffect eff = new ToolEffect(city);
    applyArea(eff);
    return eff.apply();
  }

  void applyArea(ToolContext eff) {
    CityRect r = getBounds();

    for (int i = 0; i < r.getHeight(); i += tool.getSize()) {
      for (int j = 0; j < r.getWidth(); j += tool.getSize()) {
        applyAt(eff, r.getX() + j, r.getY() + i);
      }
    }
  }

  private void applyAt(ToolContext eff, int x, int y) {
    apply1(new TranslatedToolEffect(eff, x, y));
  }

  /**
   * Applies the tool to the single spot at the origin of {@code eff}. Every tool that changes the
   * map overrides this or {@link #applyArea}; the query tool does neither.
   */
  void apply1(ToolContext eff) {
    throw new IllegalStateException("unexpected tool: " + tool);
  }

  public void dragTo(int xdest, int ydest) {
    this.xdest = xdest;
    this.ydest = ydest;
  }

  public CityRect getBounds() {
    CityRect r = new CityRect();

    r.setX(xpos);
    if (tool.getSize() >= CENTERED_TOOL_SIZE) {
      r.setX(r.getX() - 1);
    }
    if (xdest >= xpos) {
      r.setWidth(((xdest - xpos) / tool.getSize() + 1) * tool.getSize());
    } else {
      r.setWidth(((xpos - xdest) / tool.getSize() + 1) * tool.getSize());
      r.setX(r.getX() + tool.getSize() - r.getWidth());
    }

    r.setY(ypos);
    if (tool.getSize() >= CENTERED_TOOL_SIZE) {
      r.setY(r.getY() - 1);
    }
    if (ydest >= ypos) {
      r.setHeight(((ydest - ypos) / tool.getSize() + 1) * tool.getSize());
    } else {
      r.setHeight(((ypos - ydest) / tool.getSize() + 1) * tool.getSize());
      r.setY(r.getY() + tool.getSize() - r.getHeight());
    }

    return r;
  }

  /** The straight line, horizontal or vertical, that comes closest to what was dragged. */
  CityRect lineBounds() {
    if (Math.abs(xdest - xpos) >= Math.abs(ydest - ypos)) {
      return new CityRect(Math.min(xpos, xdest), ypos, Math.abs(xdest - xpos) + 1, 1);
    }
    return new CityRect(xpos, Math.min(ypos, ydest), 1, Math.abs(ydest - ypos) + 1);
  }

  public CityLocation getLocation() {
    return new CityLocation(xpos, ypos);
  }
}
