// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

/** Properties of one tile as defined in the tile resources. */
public final class TileSpec {
  private static final Pattern NUMBER = Pattern.compile("\\d+");

  private static final String[] IMAGES = new String[0];

  @Getter private final int tileNumber;

  private final String name;

  private final Map<String, String> attributes;

  private final List<String> images;

  @Getter @Setter private @Nullable TileSpec owner;

  @Getter @Setter private int ownerOffsetX;

  @Getter @Setter private int ownerOffsetY;

  @Getter
  @Setter(AccessLevel.PACKAGE)
  private @Nullable TileSpec animNext;

  @Getter
  @Setter(AccessLevel.PACKAGE)
  private @Nullable TileSpec onPower;

  @Getter
  @Setter(AccessLevel.PACKAGE)
  private @Nullable TileSpec onShutdown;

  @Getter private final boolean canBulldoze;

  @Getter private final boolean canBurn;

  @Getter private final boolean canConduct;

  @Getter private final boolean overWater;

  @Getter private final boolean zone;

  /**
   * The classic tile that the classic layout of a city file holds for a tile of the modern mode.
   */
  @Getter private final int standIn;

  /**
   * Whether the tile has a pollution value of its own, read once because the land scan asks every
   * tile of the map for it.
   */
  private final boolean pollutionGiven;

  private final int pollution;

  @Getter
  @Setter(AccessLevel.PACKAGE)
  private @Nullable BuildingInfo buildingInfo;

  private TileSpec(int tileNumber, String tileName, TileSpecNotation notation) {
    this.tileNumber = tileNumber;
    name = tileName;
    attributes = notation.attributes();
    images = notation.images();
    canBulldoze = getBooleanAttribute("bulldozable");
    canBurn = !getBooleanAttribute("noburn");
    canConduct = getBooleanAttribute("conducts");
    overWater = getBooleanAttribute("overwater");
    zone = getBooleanAttribute("zone");
    String standInNumber = getAttribute("standin");
    standIn = standInNumber == null ? TileConstants.DIRT : Integer.parseInt(standInNumber);
    String ownPollution = getAttribute("pollution");
    pollutionGiven = ownPollution != null;
    pollution = ownPollution == null ? 0 : Integer.parseInt(ownPollution);
  }

  public static TileSpec parse(int tileNumber, String tileName, String inStr, Properties tilesRc) {
    return new TileSpec(tileNumber, tileName, TileSpecNotation.read(inStr, tilesRc));
  }

  /**
   * The names of the tiles by their number. A number without an entry in the recipe is null; named
   * tiles follow after the highest number.
   */
  public static @Nullable String[] generateTileNames(Map<?, ?> recipe) {
    int numbers = 0;
    List<String> named = new ArrayList<>();
    for (Object key : recipe.keySet()) {
      String name = (String) key;
      if (NUMBER.matcher(name).matches()) {
        numbers = Math.max(numbers, Integer.parseInt(name) + 1);
      } else {
        named.add(name);
      }
    }

    @Nullable String[] tileNames = new String[numbers + named.size()];
    for (int i = 0; i < numbers; i++) {
      String name = Integer.toString(i);
      if (recipe.containsKey(name)) {
        tileNames[i] = name;
      }
    }
    for (int i = 0; i < named.size(); i++) {
      tileNames[numbers + i] = named.get(i);
    }
    return tileNames;
  }

  public @Nullable String getAttribute(String key) {
    return attributes.get(key);
  }

  public boolean getBooleanAttribute(String key) {
    String v = getAttribute(key);
    return "true".equals(v);
  }

  public @Nullable CityDimension getBuildingSize() {
    return buildingInfo != null
        ? new CityDimension(buildingInfo.width(), buildingInfo.height())
        : null;
  }

  public int getDescriptionNumber() {
    String v = getAttribute("description");
    if (v != null && !v.isEmpty() && v.charAt(0) == '#') {
      return Integer.parseInt(v.substring(1));
    }
    if (owner != null) {
      return owner.getDescriptionNumber();
    }
    return -1;
  }

  public String[] getImages() {
    return images.toArray(IMAGES);
  }

  public int getPollutionValue() {
    if (pollutionGiven) {
      return pollution;
    } else if (owner != null) {
      // pollution inherits from building tile
      return owner.getPollutionValue();
    } else {
      return 0;
    }
  }

  public int getPopulation() {
    String v = getAttribute("population");
    return v != null ? Integer.parseInt(v) : 0;
  }

  @Override
  public String toString() {
    return "{tile:" + name + "}";
  }
}
