// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.minimap;

import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.setting.GameMode;

/** The two groups of maps: what is built, and the overlays of what the simulation measures. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MapGroup {
  ZONES("menu.zones"),
  OVERLAYS("menu.overlays");

  private static final List<MapState> ZONE_MAPS =
      List.of(
          MapState.ALL,
          MapState.RESIDENTIAL,
          MapState.COMMERCIAL,
          MapState.INDUSTRIAL,
          MapState.TRANSPORT);

  private static final List<MapState> OVERLAY_MAPS =
      List.of(
          MapState.POPDEN_OVERLAY,
          MapState.GROWTHRATE_OVERLAY,
          MapState.LANDVALUE_OVERLAY,
          MapState.LANDVALUE_CHANGE_OVERLAY,
          MapState.CRIME_OVERLAY,
          MapState.CRIME_CHANGE_OVERLAY,
          MapState.POLICE_OVERLAY,
          MapState.FIRE_OVERLAY,
          MapState.POLLUTE_OVERLAY,
          MapState.POLLUTION_CHANGE_OVERLAY,
          MapState.TRAFFIC_OVERLAY,
          MapState.POWER_OVERLAY,
          MapState.DISTRICT_OVERLAY,
          MapState.FILTER_OVERLAY);

  // the maps of the modern mode only, each with the map the classic mode shows instead
  private static final Map<MapState, MapState> CLASSIC_STAND_INS =
      Map.of(
          MapState.LANDVALUE_CHANGE_OVERLAY, MapState.LANDVALUE_OVERLAY,
          MapState.CRIME_CHANGE_OVERLAY, MapState.CRIME_OVERLAY,
          MapState.POLLUTION_CHANGE_OVERLAY, MapState.POLLUTE_OVERLAY,
          MapState.DISTRICT_OVERLAY, MapState.ALL);

  /** The bundle key of the group. */
  @Getter private final String key;

  /** The maps of this group, in the order the player sees them. */
  public List<MapState> getStates() {
    return this == ZONES ? ZONE_MAPS : OVERLAY_MAPS;
  }

  /** The maps of this group that the mode offers. */
  public List<MapState> getStates(GameMode mode) {
    return getStates().stream().filter(state -> offeredIn(state, mode) == state).toList();
  }

  /** The map itself, or the one the mode shows instead of a map that it does not have. */
  public static MapState offeredIn(MapState state, GameMode mode) {
    return mode == GameMode.MODERN ? state : CLASSIC_STAND_INS.getOrDefault(state, state);
  }

  /** The bundle key of one map of this group. */
  public String keyOf(MapState state) {
    return key + "." + state.name();
  }

  public static MapGroup groupOf(MapState state) {
    return ZONE_MAPS.contains(state) ? ZONES : OVERLAYS;
  }
}
