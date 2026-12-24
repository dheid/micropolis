// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.map;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import org.jspecify.annotations.Nullable;

/**
 * Contains symbolic names of certain tile values, and helper functions to test tile attributes.
 * Attributes of tiles that are interesting:
 *
 * <ul>
 *   <li>ZONE - the special tile for a zone
 *   <li>ANIM - the tile animates
 *   <li>BULL - is bulldozable
 *   <li>BURN - is combustible
 *   <li>COND - can conduct power
 *   <li>Road - traffic
 *   <li>Rail - railroad
 *   <li>Floodable - subject to floods
 *   <li>Wet
 *   <li>Rubble
 *   <li>Tree
 *   <li>OverWater
 *   <li>Arsonable
 *   <li>Vulnerable - vulnerable to earthquakes
 *   <li>Bridge
 *   <li>AutoDozeRRW - automatically bulldoze when placing Road/Rail/Wire
 *   <li>AutoDozeZ - automatically bulldoze when placing Zone
 * </ul>
 */
// The one place for the tile numbers of the classic game and the predicates on them.
@SuppressWarnings({"PMD.ExcessivePublicCount", "PMD.TooManyMethods"})
public final class TileConstants {
  //
  // terrain mapping
  //
  public static final short CLEAR = -1;
  public static final char DIRT = 0;
  public static final char LIGHTNINGBOLT = 827;
  //
  // status bits
  //
  public static final char PWRBIT = 32_768; // bit 15 ... currently powered

  /** What the classic layout of a city file can hold of a tile number: its low 10 bits. */
  public static final char LOMASK = 1023;

  /**
   * The bits of a map cell in memory that hold the tile number: 0 to 14. Numbers of the modern mode
   * start at 1024, above {@link #LOMASK}.
   */
  public static final char NUMBER_MASK = 32_767;

  public static final char RIVER = 2;
  public static final char REDGE = 3;
  public static final char CHANNEL = 4;
  public static final char RIVEDGE = 5;
  public static final char TREEBASE = 21;
  public static final char WOODS_LOW = TREEBASE;
  public static final char WOODS = 37;
  public static final char WOODS_HIGH = 39;
  public static final char WOODS2 = 40;
  public static final char WOODS5 = 43;
  public static final char RUBBLE = 44;
  public static final char FLOOD = 48;
  public static final char RADTILE = 52;
  private static final int RADIOACTIVE_TILE_COUNT = 4;
  public static final char FIRE = 56;
  public static final char ROADBASE = 64;
  public static final char HBRIDGE = 64;
  public static final char VBRIDGE = 65;
  public static final char ROADS = 66;
  public static final char ROADS2 = 67;
  public static final char INTERSECTION = 76;
  public static final char HROADPOWER = 77;
  public static final char VROADPOWER = 78;
  public static final char BRWH = 79; // horz bridge, open
  public static final char LTRFBASE = 80;
  public static final char BRWV = 95; // vert bridge, open
  public static final char HTRFBASE = 144;
  public static final char POWERBASE = 208;
  public static final char HPOWER = 208; // underwater power-line
  public static final char VPOWER = 209;
  public static final char LHPOWER = 210;
  public static final char LVPOWER = 211;
  public static final char RAILHPOWERV = 221;
  public static final char RAILVPOWERH = 222;
  public static final char LASTPOWER = 222;
  public static final char RAILBASE = 224;
  public static final char HRAIL = 224; // underwater rail (horz)
  public static final char VRAIL = 225; // underwater rail (vert)
  public static final char LHRAIL = 226;
  public static final char LVRAIL = 227;
  public static final char HRAILROAD = 237;
  public static final char VRAILROAD = 238;
  public static final char LASTRAIL = 238;
  public static final char RESCLR = 244;
  public static final char HOUSE = 249;
  public static final char LHTHR = 249; // 12 house tiles
  public static final char HHTHR = 260;
  public static final char RZB = 265; // residential zone base
  public static final char FIRST_HOSPITAL_TILE = 405; // the 3x3 tiles around HOSPITAL
  public static final char HOSPITAL = 409;
  public static final char LAST_CHURCH_TILE = 422; // the church fills the 9 tiles up to here
  public static final char CHURCH = 418;
  public static final char COMBASE = 423;
  public static final char COMCLR = 427;
  public static final char CZB = 436; // commercial zone base
  public static final char INDBASE = 612;
  public static final char INDCLR = 616;
  public static final char IZB = 625;
  public static final char PORTBASE = 693;
  public static final char PORT = 698;
  public static final char AIRPORT = 716;
  public static final char POWERPLANT = 750;
  public static final char FIRESTATION = 765;
  public static final char POLICESTATION = 774;
  public static final char FIRST_STADIUM_TILE = 779; // the 4x4 tiles around STADIUM
  public static final char STADIUM = 784;
  public static final char FULLSTADIUM = 800;
  public static final char LAST_FULL_STADIUM_TILE = 810;
  public static final char NUCLEAR = 816;
  public static final char LASTZONE = 826;
  public static final char HBRDG0 = 828; // draw bridge tiles (horz)
  public static final char HBRDG1 = 829;
  public static final char HBRDG2 = 830;
  public static final char HBRDG3 = 831;
  public static final char FOUNTAIN = 840;
  public static final char LAST_FOUNTAIN_TILE = 843; // the fountain animation: 840 to 843
  public static final char TINYEXP = 860;
  public static final char FOOTBALLGAME1 = 932;
  public static final char FOOTBALLGAME2 = 940;
  public static final char VBRDG0 = 948; // draw bridge tiles (vert)
  public static final char VBRDG1 = 949;
  public static final char VBRDG2 = 950;
  public static final char VBRDG3 = 951;

  // the buildings of the modern mode, from 1024 up (docs/SAVE_FORMAT.md, "Tile numbers")
  private static final char FIRST_MODERN_TILE = 1024;
  public static final char WIND_PLANT = 1024;
  // the tile of the plant while its rotor is drawn turning (maplook.RotorSpin); no city holds it
  public static final char WIND_TOWER = 1025;
  public static final char SOLAR_PLANT = 1032; // the 3x3 tiles around it: 1028 to 1036
  public static final char MUSEUM = 1074; // the 3x3 tiles around it: 1070 to 1078
  public static final char OPEN_AIR_STAGE = 1084; // the 3x3 tiles around it: 1080 to 1088
  public static final char LARGE_PARK = 1094; // the 3x3 tiles around it: 1090 to 1098
  public static final char CITY_HALL = 1104; // the 3x3 tiles around it: 1100 to 1108
  public static final char TRAIN_STATION = 1114; // the 3x3 tiles around it: 1110 to 1118
  // the wide road: the shapes of the roads from ROADS to VROADPOWER in the same order, the last two
  // under a power line; the numbers up to 1151 are free for its bridges and crossings with rails
  public static final char WIDE_ROADS = 1120;
  public static final char WIDE_ROADS2 = 1121;
  public static final char WIDE_HROADPOWER = 1131;
  public static final char WIDE_VROADPOWER = 1132;
  public static final char LAST_WIDE_ROAD = 1132;
  // the wide road with cars: 16 numbers for each image of the two loops, the shapes in the order
  // from WIDE_ROADS on
  public static final char WIDE_LIGHT_TRAFFIC = 1184;
  public static final char WIDE_HEAVY_TRAFFIC = 1248;
  public static final char LAST_WIDE_TRAFFIC = 1308;
  // the ends of woods for which the original has no piece (graphics/drawn_tiles.rc): only the maps
  // of the modern mode draw them (maplook.terrain.WoodEdges); the simulation has no such tile
  public static final char WOOD_ENDS = 1160;
  public static final char LAST_WOOD_END = 1173;
  private static final char FIRSTRIVEDGE = 5;
  private static final char LASTRIVEDGE = 20;
  private static final char LASTRUBBLE = 47;
  private static final char ROADS3 = 68;
  private static final char ROADS4 = 69;
  private static final char ROADS5 = 70;
  private static final char ROADS6 = 71;
  private static final char ROADS7 = 72;
  private static final char ROADS8 = 73;
  private static final char ROADS9 = 74;
  private static final char ROADS10 = 75;
  private static final char[] ROAD_TABLE = {
    ROADS, ROADS2, ROADS, ROADS3,
    ROADS2, ROADS2, ROADS4, ROADS8,
    ROADS, ROADS6, ROADS, ROADS7,
    ROADS5, ROADS10, ROADS9, INTERSECTION
  };
  private static final char LASTROAD = 206;

  /** The bits of a road number that tell its shape, whatever its traffic and image. */
  static final int TRAFFIC_SHAPE_MASK = 0xf;

  private static final char LVPOWER2 = 212;
  private static final char LVPOWER3 = 213;
  private static final char LVPOWER4 = 214;
  private static final char LVPOWER5 = 215;
  private static final char LVPOWER6 = 216;
  private static final char LVPOWER7 = 217;
  private static final char LVPOWER8 = 218;
  private static final char LVPOWER9 = 219;
  private static final char LVPOWER10 = 220;
  private static final char[] WIRE_TABLE = {
    LHPOWER, LVPOWER, LHPOWER, LVPOWER2,
    LVPOWER, LVPOWER, LVPOWER3, LVPOWER7,
    LHPOWER, LVPOWER5, LHPOWER, LVPOWER6,
    LVPOWER4, LVPOWER9, LVPOWER8, LVPOWER10
  };

  private static final char LVRAIL2 = 228;
  private static final char LVRAIL3 = 229;
  private static final char LVRAIL4 = 230;
  private static final char LVRAIL5 = 231;
  private static final char LVRAIL6 = 232;
  private static final char LVRAIL7 = 233;
  private static final char LVRAIL8 = 234;
  private static final char LVRAIL9 = 235;
  private static final char LVRAIL10 = 236;
  private static final char[] RAIL_TABLE = {
    LHRAIL, LVRAIL, LHRAIL, LVRAIL2,
    LVRAIL, LVRAIL, LVRAIL3, LVRAIL7,
    LHRAIL, LVRAIL5, LHRAIL, LVRAIL6,
    LVRAIL4, LVRAIL9, LVRAIL8, LVRAIL10
  };
  // bit 14 ... unused
  // bit 13 ... unused
  // bit 12 ... unused
  // bit 11 ... unused
  // bit 10 ... unused
  private static final char RESBASE = 240;
  private static final char LASTTINYEXP = 867;

  private TileConstants() {}

  /** Checks whether the tile can be auto-bulldozed for placement of road, rail, or wire. */
  public static boolean canAutoBulldozeRrw(int tileValue) {
    // can we autobulldoze this tile?
    return (tileValue >= FIRSTRIVEDGE && tileValue <= LASTRUBBLE)
        || (tileValue >= TINYEXP && tileValue <= LASTTINYEXP);
  }

  /** Checks whether the tile can be auto-bulldozed for placement of a zone. */
  public static boolean canAutoBulldozeZ(char tileValue) {
    // FIXME- what is significance of POWERBASE+2 and POWERBASE+12 ?

    // can we autobulldoze this tile?
    return (tileValue >= FIRSTRIVEDGE && tileValue <= LASTRUBBLE)
        || (tileValue >= POWERBASE + 2 && tileValue <= POWERBASE + 12)
        || (tileValue >= TINYEXP && tileValue <= LASTTINYEXP);
  }

  /** The classic tile that the classic layout of a city file holds for the tile. */
  public static int standInOf(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec spec = Tiles.get(tile);
    return spec != null ? spec.getStandIn() : DIRT;
  }

  // used by scanTile
  public static @Nullable String getTileBehavior(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec ts = Tiles.get(tile);
    return ts != null ? ts.getAttribute("behavior") : null;
  }

  // used by queryZoneStatus
  public static int getDescriptionNumber(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec ts = Tiles.get(tile);
    return ts != null ? ts.getDescriptionNumber() : -1;
  }

  public static int getPollutionValue(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec spec = Tiles.get(tile);
    return spec != null ? spec.getPollutionValue() : 0;
  }

  public static boolean isAnimated(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec spec = Tiles.get(tile);
    return spec != null && spec.getAnimNext() != null;
  }

  // used by setFire()
  public static boolean isArsonable(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return !isZoneCenter(tile)
        && ((tile >= LHTHR && tile <= LASTZONE) || isModernBuildingPart(tile));
  }

  // used by Sprite::destroyTile
  public static boolean isBridge(int tile) {
    return isRoad(tile) && !isCombustible(tile);
  }

  public static boolean isCombustible(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec spec = Tiles.get(tile);
    return spec != null && spec.isCanBurn();
  }

  public static boolean isConductive(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec spec = Tiles.get(tile);
    return spec != null && spec.isCanConduct();
  }

  /** Used in repairZone(). */
  public static boolean isIndestructible(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= RUBBLE && tile < ROADBASE;
  }

  /** Used in zonePlop(). */
  public static boolean isIndestructible2(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= FLOOD && tile < ROADBASE;
  }

  /** Whether the tile is radioactive land: {@link #RADTILE} and the three after it. */
  public static boolean isRadioactive(int tile) {
    return tile >= RADTILE && tile < RADTILE + RADIOACTIVE_TILE_COUNT;
  }

  public static boolean isOverWater(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec spec = Tiles.get(tile);
    return spec != null && spec.isOverWater();
  }

  public static boolean isRubble(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= RUBBLE && tile <= LASTRUBBLE;
  }

  public static boolean isTree(char tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= WOODS_LOW && tile <= WOODS_HIGH;
  }

  // used by makeEarthquake
  public static boolean isVulnerable(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return ((tile >= RESBASE && tile <= LASTZONE) || isModernBuildingPart(tile))
        && !isZoneCenter(tile);
  }

  /**
   * Tile is part of a building of the modern mode around its center. They lie above the ranges of
   * the classic tiles, so that the tile definitions have to tell them apart.
   */
  public static boolean isModernBuildingPart(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec spec = tile >= FIRST_MODERN_TILE ? Tiles.get(tile) : null;
    return spec != null && spec.getOwner() != null;
  }

  public static boolean checkWet(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile == POWERBASE
        || tile == POWERBASE + 1
        || tile == RAILBASE
        || tile == RAILBASE + 1
        || tile == BRWH
        || tile == BRWV;
  }

  public static CityDimension getZoneSizeFor(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);
    checkArgument(isZoneCenter(tile));

    TileSpec spec = Tiles.get(tile);
    return checkNotNull(spec != null ? spec.getBuildingSize() : null, "Not a zone: %s", tile);
  }

  public static boolean isConstructed(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= ROADBASE;
  }

  /** Tile is part of a hospital, a church or a stadium, empty or full. */
  public static boolean isPublicBuilding(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return (tile >= FIRST_HOSPITAL_TILE && tile <= LAST_CHURCH_TILE)
        || (tile >= FIRST_STADIUM_TILE && tile <= LAST_FULL_STADIUM_TILE);
  }

  /** Tile is one of the four pictures of a fountain of the park tool. */
  public static boolean isFountain(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= FOUNTAIN && tile <= LAST_FOUNTAIN_TILE;
  }

  /** Whether the tile is open water: river, channel or river edge. */
  public static boolean isWater(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= RIVER && tile <= LASTRIVEDGE;
  }

  public static boolean isRiverEdge(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= FIRSTRIVEDGE && tile <= LASTRIVEDGE;
  }

  private static boolean isDozeable(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec spec = Tiles.get(tile);
    return spec != null && spec.isCanBulldoze();
  }

  public static boolean isFloodable(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile == DIRT || (isDozeable(tile) && isCombustible(tile));
  }

  /** Whether the tile is a wide road of the modern mode, of any shape. */
  public static boolean isWideRoad(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return WideRoadTiles.contain(tile);
  }

  /**
   * The normal road of the same shape as a wide road, any other tile as it is. For the checks of
   * how roads join, which know the shapes of the normal ones only.
   */
  public static char normalRoadOf(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return (char) (isWideRoad(tile) ? neutralizeRoad(tile) - WIDE_ROADS + ROADS : tile);
  }

  /** The wide road of the same shape as a normal road from {@link #ROADS} to the crossing. */
  public static char wideRoadOf(int road) {
    checkArgument(road >= ROADS && road <= INTERSECTION);

    return (char) (road - ROADS + WIDE_ROADS);
  }

  /**
   * Note: does not include rail/road tiles.
   *
   * @see #isRoadAny
   */
  public static boolean isRoad(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return (tile >= ROADBASE && tile < POWERBASE) || isWideRoad(tile);
  }

  public static boolean isRoadAny(int tile) {
    return isRoad(tile) || tile == HRAILROAD || tile == VRAILROAD;
  }

  /**
   * Checks whether the tile is a road that will automatically change to connect to neighboring
   * roads.
   */
  public static boolean isRoadDynamic(int tile) {
    int tmp = normalRoadOf(neutralizeRoad(tile));
    return tmp >= ROADS && tmp <= INTERSECTION;
  }

  public static boolean roadConnectsEast(int tile) {
    int road = normalRoadOf(neutralizeRoad(tile));
    return (road == VRAILROAD || (road >= ROADBASE && road <= VROADPOWER))
        && road != VROADPOWER
        && road != VBRIDGE;
  }

  public static boolean roadConnectsNorth(int tile) {
    int road = normalRoadOf(neutralizeRoad(tile));
    return (road == HRAILROAD || (road >= ROADBASE && road <= VROADPOWER))
        && road != HROADPOWER
        && road != ROADBASE;
  }

  public static boolean roadConnectsSouth(int tile) {
    int road = normalRoadOf(neutralizeRoad(tile));
    return (road == HRAILROAD || (road >= ROADBASE && road <= VROADPOWER))
        && road != HROADPOWER
        && road != ROADBASE;
  }

  public static boolean roadConnectsWest(int tile) {
    int road = normalRoadOf(neutralizeRoad(tile));
    return (road == VRAILROAD || (road >= ROADBASE && road <= VROADPOWER))
        && road != VROADPOWER
        && road != VBRIDGE;
  }

  public static boolean isRail(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= RAILBASE && tile < RESBASE;
  }

  /** Any tile of a rail line, a rail under a power line too. */
  public static boolean isRailLine(int tile) {
    return tile >= RAILHPOWERV && tile <= LASTRAIL;
  }

  public static boolean isRailAny(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return (tile >= RAILBASE && tile < RESBASE) || tile == RAILHPOWERV || tile == RAILVPOWERH;
  }

  public static boolean isRailDynamic(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= LHRAIL && tile <= LVRAIL10;
  }

  public static boolean railConnectsEast(int tile) {
    int road = neutralizeRoad(tile);
    return road >= RAILHPOWERV
        && road <= VRAILROAD
        && road != RAILVPOWERH
        && road != VRAILROAD
        && road != VRAIL;
  }

  public static boolean railConnectsNorth(int tile) {
    int road = neutralizeRoad(tile);
    return road >= RAILHPOWERV
        && road <= VRAILROAD
        && road != RAILHPOWERV
        && road != HRAILROAD
        && road != HRAIL;
  }

  public static boolean railConnectsSouth(int tile) {
    int road = neutralizeRoad(tile);
    return road >= RAILHPOWERV
        && road <= VRAILROAD
        && road != RAILHPOWERV
        && road != HRAILROAD
        && road != HRAIL;
  }

  public static boolean railConnectsWest(int tile) {
    int road = neutralizeRoad(tile);
    return road >= RAILHPOWERV
        && road <= VRAILROAD
        && road != RAILVPOWERH
        && road != VRAILROAD
        && road != VRAIL;
  }

  public static boolean isWireDynamic(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= LHPOWER && tile <= LVPOWER10;
  }

  public static boolean wireConnectsEast(int tile) {
    int ntile = normalRoadOf(neutralizeRoad(tile));
    return isConductive(tile) && ntile != HPOWER && ntile != HROADPOWER && ntile != RAILHPOWERV;
  }

  public static boolean wireConnectsNorth(int tile) {
    int ntile = normalRoadOf(neutralizeRoad(tile));
    return isConductive(tile) && ntile != VPOWER && ntile != VROADPOWER && ntile != RAILVPOWERH;
  }

  public static boolean wireConnectsSouth(int tile) {
    int ntile = normalRoadOf(neutralizeRoad(tile));
    return isConductive(tile) && ntile != VPOWER && ntile != VROADPOWER && ntile != RAILVPOWERH;
  }

  public static boolean wireConnectsWest(int tile) {
    int ntile = normalRoadOf(neutralizeRoad(tile));
    return isConductive(tile) && ntile != HPOWER && ntile != HROADPOWER && ntile != RAILHPOWERV;
  }

  public static boolean isCommercialZone(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec ts = Tiles.get(tile);
    if (ts != null) {
      TileSpec owner = ts.getOwner();
      if (owner != null) {
        ts = owner;
      }
      return ts.getBooleanAttribute("commercial-zone");
    }
    return false;
  }

  /**
   * Checks whether the tile is defined with the "industrial-zone" attribute. Note: the old version
   * of this function erroneously included the coal power plant smoke as an industrial zone.
   */
  public static boolean isIndustrialZone(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec ts = Tiles.get(tile);
    if (ts != null) {
      TileSpec owner = ts.getOwner();
      if (owner != null) {
        ts = owner;
      }
      return ts.getBooleanAttribute("industrial-zone");
    }
    return false;
  }

  public static boolean isResidentialClear(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= RESBASE && tile <= RESBASE + 8;
  }

  // includes hospital/church.
  public static boolean isResidentialZoneAny(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec ts = Tiles.get(tile);
    if (ts != null) {
      TileSpec owner = ts.getOwner();
      if (owner != null) {
        ts = owner;
      }
      return ts.getBooleanAttribute("residential-zone");
    }
    return false;
  }

  /** Tile represents a part of any sort of building; the wide roads lie between their numbers. */
  public static boolean isZoneAny(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    return tile >= RESBASE && !isWideRoad(tile);
  }

  public static boolean isZoneCenter(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec spec = Tiles.get(tile);
    return spec != null && spec.isZone();
  }

  /** Converts a road tile value with traffic to the equivalent road tile without traffic. */
  public static char neutralizeRoad(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    boolean hasTraffic = tile >= ROADBASE && tile <= LASTROAD;
    return hasTraffic
        ? (char) ((tile - ROADBASE & TRAFFIC_SHAPE_MASK) + ROADBASE)
        : WideRoadTiles.withoutCars(tile);
  }

  /**
   * Determine the population level of a Residential zone tile. Note: the input tile MUST be a
   * full-size res zone, it cannot be an empty zone.
   *
   * @return int multiple of 8 between 16 and 40.
   */
  public static int residentialZonePop(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec ts = Tiles.require(tile);
    return ts.getPopulation();
  }

  /**
   * Determine the population level of a Commercial zone tile. The input tile MAY be an empty zone.
   *
   * @return int between 0 and 5.
   */
  public static int commercialZonePop(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec ts = Tiles.require(tile);
    return ts.getPopulation() / 8;
  }

  /**
   * Determine the population level of an Industrial zone tile. The input tile MAY be an empty zone.
   *
   * @return int between 0 and 4.
   */
  public static int industrialZonePop(int tile) {
    checkArgument((tile & NUMBER_MASK) == tile);

    TileSpec ts = Tiles.require(tile);
    return ts.getPopulation() / 8;
  }

  /**
   * The road tile that connects to the neighbors given as a bit mask (north 1, east 2, south 4,
   * west 8).
   */
  public static char connectedRoad(int neighbors) {
    return ROAD_TABLE[neighbors];
  }

  /**
   * The rail tile that connects to the neighbors given as a bit mask (north 1, east 2, south 4,
   * west 8).
   */
  public static char connectedRail(int neighbors) {
    return RAIL_TABLE[neighbors];
  }

  /**
   * The power line tile that connects to the neighbors given as a bit mask (north 1, east 2, south
   * 4, west 8).
   */
  public static char connectedWire(int neighbors) {
    return WIRE_TABLE[neighbors];
  }
}
