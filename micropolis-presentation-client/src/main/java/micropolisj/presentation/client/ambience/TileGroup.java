package micropolisj.presentation.client.ambience;

import static micropolisj.foundation.map.TileConstants.FLOOD;
import static micropolisj.foundation.map.TileConstants.FOOTBALLGAME1;
import static micropolisj.foundation.map.TileConstants.FOOTBALLGAME2;
import static micropolisj.foundation.map.TileConstants.FULLSTADIUM;
import static micropolisj.foundation.map.TileConstants.HTRFBASE;
import static micropolisj.foundation.map.TileConstants.LARGE_PARK;
import static micropolisj.foundation.map.TileConstants.LAST_WOOD_END;
import static micropolisj.foundation.map.TileConstants.LTRFBASE;
import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.OPEN_AIR_STAGE;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static micropolisj.foundation.map.TileConstants.RADTILE;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
import static micropolisj.foundation.map.TileConstants.WIDE_HEAVY_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_LIGHT_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WOODS2;
import static micropolisj.foundation.map.TileConstants.WOODS5;
import static micropolisj.foundation.map.TileConstants.WOOD_ENDS;

import micropolisj.foundation.map.LandmarkTiles;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import org.jspecify.annotations.Nullable;

/** The kinds of tiles that sound different. */
enum TileGroup {
  EMPTY_LAND,
  WATER,
  SHORE,
  WOODS,
  /** The parks, fountains and the open-air stage. */
  PARK,
  QUIET_ROAD,
  LIGHT_TRAFFIC,
  DENSE_TRAFFIC,
  LIGHT_INDUSTRY,
  HEAVY_INDUSTRY,
  /** Single houses and small residential buildings, which have gardens. */
  HOMES,
  DENSE_HOMES,
  /** Commercial zones that are too small to be crowded. */
  SMALL_SHOPS,
  BUSY_SHOPS,
  /** The coal and the nuclear power plant. */
  POWER_PLANT,
  PORT,
  /** A stadium that shows a game. */
  STADIUM_GAME,
  FIRE,
  /** Everything else that was built and makes no sound of its own. */
  OTHER_BUILDING;

  /** How many images the loop of each half of the football game has. */
  private static final int GAME_IMAGES = 8;

  /** Of the levels 1 to 4 of an industrial zone, the lowest with heavy machines. */
  private static final int HEAVY_INDUSTRY_LEVEL = 3;

  /** Of the levels 1 to 5 of a commercial zone, the lowest with a crowd. */
  private static final int BUSY_SHOPS_LEVEL = 3;

  /** Of the populations 16 to 40 of a residential zone, the lowest without gardens. */
  private static final int DENSE_HOMES_POPULATION = 32;

  /** The group of a tile, given without its flag bits. */
  static TileGroup fromTile(int tile) {
    if (tile < ROADBASE) {
      return natureOf(tile);
    }
    if (TileConstants.isRoadAny(tile)) {
      return trafficOn(tile);
    }
    if (tile >= WOOD_ENDS && tile <= LAST_WOOD_END) {
      return WOODS;
    }
    TileSpec spec = Tiles.get(tile);
    return spec == null ? OTHER_BUILDING : buildingOf(tile, ownerOf(spec).getTileNumber());
  }

  private static TileGroup natureOf(int tile) {
    if (TileConstants.isRiverEdge(tile)) {
      return SHORE;
    }
    if (TileConstants.isWater(tile) || (tile >= FLOOD && tile < RADTILE)) {
      return WATER;
    }
    if (TileConstants.isTree((char) tile)) {
      return WOODS;
    }
    if (tile >= WOODS2 && tile <= WOODS5) {
      return PARK;
    }
    return tile >= TileConstants.FIRE ? FIRE : EMPTY_LAND;
  }

  private static TileGroup trafficOn(int tile) {
    if (TileConstants.isWideRoad(tile)) {
      return tile >= WIDE_HEAVY_TRAFFIC
          ? DENSE_TRAFFIC
          : tile >= WIDE_LIGHT_TRAFFIC ? LIGHT_TRAFFIC : QUIET_ROAD;
    }
    if (tile < LTRFBASE || TileConstants.isRail(tile) || !TileConstants.isRoad(tile)) {
      return QUIET_ROAD;
    }
    return tile >= HTRFBASE ? DENSE_TRAFFIC : LIGHT_TRAFFIC;
  }

  private static TileSpec ownerOf(TileSpec spec) {
    @Nullable TileSpec owner = spec.getOwner();
    return owner == null ? spec : owner;
  }

  /** The group of a building, given one of its tiles and its special tile. */
  private static TileGroup buildingOf(int tile, int center) {
    if (TileConstants.isFountain(tile) || LandmarkTiles.isLandmark(tile)) {
      return PARK;
    }
    if (tile >= FOOTBALLGAME1 && tile < FOOTBALLGAME2 + GAME_IMAGES) {
      return STADIUM_GAME;
    }
    if (TileConstants.isResidentialZoneAny(tile)) {
      return homesOf(tile, center);
    }
    if (TileConstants.isIndustrialZone(center)) {
      int level = TileConstants.industrialZonePop(center);
      return zoneOf(level, HEAVY_INDUSTRY_LEVEL, LIGHT_INDUSTRY, HEAVY_INDUSTRY);
    }
    if (TileConstants.isCommercialZone(center)) {
      int level = TileConstants.commercialZonePop(center);
      return zoneOf(level, BUSY_SHOPS_LEVEL, SMALL_SHOPS, BUSY_SHOPS);
    }
    return landmarkOf(center);
  }

  private static TileGroup landmarkOf(int center) {
    return switch (center) {
      case LARGE_PARK, OPEN_AIR_STAGE -> PARK;
      case POWERPLANT, NUCLEAR -> POWER_PLANT;
      case FULLSTADIUM -> STADIUM_GAME;
      case TileConstants.PORT -> PORT;
      default -> OTHER_BUILDING;
    };
  }

  private static TileGroup homesOf(int tile, int center) {
    if (tile >= TileConstants.HOUSE && tile <= TileConstants.HHTHR) {
      return HOMES;
    }
    int population = TileConstants.residentialZonePop(center);
    return zoneOf(population, DENSE_HOMES_POPULATION, HOMES, DENSE_HOMES);
  }

  /** The group of a zone by its level, of which 0 is a zone that nothing was built on yet. */
  private static TileGroup zoneOf(int level, int denseFrom, TileGroup small, TileGroup dense) {
    if (level == 0) {
      return OTHER_BUILDING;
    }
    return level >= denseFrom ? dense : small;
  }
}
