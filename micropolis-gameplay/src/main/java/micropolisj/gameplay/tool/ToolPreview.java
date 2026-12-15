// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.PlannedTilesView;
import micropolisj.gameplay.event.Sound;

/** Effects of a tool collected before they are applied to the city. */
public class ToolPreview implements ToolContext, PlannedTilesView {
  @Getter private final List<SoundInfo> sounds;

  private final PreviewTiles grid;

  @Getter private int cost;

  @Getter private ToolResult toolResult;

  private final Map<CityLocation, PlacementProblem> blocked = new LinkedHashMap<>();

  ToolPreview() {
    grid = new PreviewTiles();
    sounds = new ArrayList<>();
    toolResult = ToolResult.NONE;
  }

  @Override
  public int getTile(int dx, int dy) {
    return grid.get(dx, dy);
  }

  public int getOffsetX() {
    return grid.getOffsetX();
  }

  public int getOffsetY() {
    return grid.getOffsetY();
  }

  public short[][] getTiles() {
    return grid.getTiles();
  }

  @Override
  public CityRect getBounds() {
    return new CityRect(-getOffsetX(), -getOffsetY(), getWidth(), getHeight());
  }

  int getWidth() {
    return grid.getWidth();
  }

  int getHeight() {
    return grid.getHeight();
  }

  /** The tiles, relative like {@link #getTiles}, on which nothing can be built, and why. */
  public Map<CityLocation, PlacementProblem> getBlocked() {
    return Collections.unmodifiableMap(blocked);
  }

  /** The reason to tell the player if the tool could not build. */
  public Optional<PlacementProblem> getProblem() {
    return getBlocked().values().stream().min(Comparator.naturalOrder());
  }

  @Override
  public void block(int dx, int dy, PlacementProblem problem) {
    blocked.put(new CityLocation(dx, dy), problem);
  }

  @Override
  public void makeSound(int dx, int dy, Sound sound) {
    sounds.add(new SoundInfo(new CityLocation(dx, dy), sound));
  }

  @Override
  public void setTile(int dx, int dy, int tileValue) {
    grid.set(dx, dy, tileValue);
  }

  @Override
  public void spend(int amount) {
    cost += amount;
  }

  @Override
  public void setToolResult(ToolResult tr) {
    toolResult = tr;
  }
}
