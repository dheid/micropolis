// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.LandmarkTiles.isLandmark;

import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;

/** One use of a tool, from pressing the mouse button to releasing it. */
public class ToolStroke {

  @Getter private final ToolTarget target;
  @Getter private final MicropolisTool tool;
  @Getter @Setter private int xpos;
  @Getter @Setter private int ypos;
  @Getter @Setter private int xdest;
  @Getter @Setter private int ydest;
  @Getter private boolean inPreview;

  /** Whether the player wants a straight line; only tools that fill an area care. */
  @Getter @Setter private boolean straight;

  ToolStroke(ToolTarget target, MicropolisTool tool, int xpos, int ypos) {
    this.target = target;
    this.tool = tool;
    this.xpos = xpos;
    this.ypos = ypos;
    xdest = xpos;
    ydest = ypos;
  }

  public ToolPreview getPreview() {
    ToolEffect eff = new ToolEffect(target);
    inPreview = true;
    try {
      use(eff);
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

  /** Whether applying this stroke removes a landmark that the city has earned. */
  public boolean demolishesLandmark() {
    if (tool != MicropolisTool.BULLDOZER) {
      return false;
    }
    CityRect area = getBounds();
    for (int y = area.getY(); y < area.getY() + area.getHeight(); y++) {
      for (int x = area.getX(); x < area.getX() + area.getWidth(); x++) {
        if (target.testBounds(x, y) && isLandmark(target.getTile(x, y))) {
          return true;
        }
      }
    }
    return false;
  }

  /** Whether applying this stroke now would build: there is room for it and the city can pay. */
  public boolean isApplicable() {
    return new ToolEffect(target, getPreview()).isApplicable();
  }

  public ToolResult apply() {
    ToolEffect eff = new ToolEffect(target);
    use(eff);
    return eff.apply();
  }

  /**
   * Applies the stroke, unless the rule that offers its tool is off. Every way to use a tool ends
   * here, so this is the one place that keeps a tool of the modern mode from building without it.
   */
  private void use(ToolContext eff) {
    if (tool.getRule().filter(rule -> !target.hasRule(rule)).isPresent()) {
      eff.block(xpos, ypos, PlacementProblem.RULE_OFF);
      eff.setToolResult(ToolResult.UH_OH);
    } else {
      applyArea(eff);
    }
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
    if (tool.getSize() >= MicropolisTool.CENTERED_TOOL_SIZE) {
      r.setX(r.getX() - 1);
    }
    if (xdest >= xpos) {
      r.setWidth(((xdest - xpos) / tool.getSize() + 1) * tool.getSize());
    } else {
      r.setWidth(((xpos - xdest) / tool.getSize() + 1) * tool.getSize());
      r.setX(r.getX() + tool.getSize() - r.getWidth());
    }

    r.setY(ypos);
    if (tool.getSize() >= MicropolisTool.CENTERED_TOOL_SIZE) {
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

  public CityLocation getLocation() {
    return new CityLocation(xpos, ypos);
  }

  /** Where the stroke was dragged to. */
  CityLocation getDestination() {
    return new CityLocation(xdest, ydest);
  }
}
