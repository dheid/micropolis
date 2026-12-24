package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.LandmarkTiles.isLandmark;
import static micropolisj.foundation.map.TileConstants.AIRPORT;
import static micropolisj.foundation.map.TileConstants.CHURCH;
import static micropolisj.foundation.map.TileConstants.CITY_HALL;
import static micropolisj.foundation.map.TileConstants.FIRESTATION;
import static micropolisj.foundation.map.TileConstants.FOOTBALLGAME1;
import static micropolisj.foundation.map.TileConstants.FULLSTADIUM;
import static micropolisj.foundation.map.TileConstants.HHTHR;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.LARGE_PARK;
import static micropolisj.foundation.map.TileConstants.LHTHR;
import static micropolisj.foundation.map.TileConstants.MUSEUM;
import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.OPEN_AIR_STAGE;
import static micropolisj.foundation.map.TileConstants.POLICESTATION;
import static micropolisj.foundation.map.TileConstants.PORT;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static micropolisj.foundation.map.TileConstants.SOLAR_PLANT;
import static micropolisj.foundation.map.TileConstants.STADIUM;
import static micropolisj.foundation.map.TileConstants.TRAIN_STATION;
import static micropolisj.foundation.map.TileConstants.WIND_PLANT;
import static micropolisj.foundation.map.TileConstants.WOODS5;
import static micropolisj.foundation.map.TileConstants.WOODS_LOW;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import org.jspecify.annotations.Nullable;

/**
 * How high a tile stands over the ground, from 0 to {@link #MAX_HEIGHT}: 0 for land, water, roads,
 * rails, wires and rubble, low for trees and houses, rising with the density of a zone, high for
 * the power plants, the stadium and the control tower of the airport. A shader casts shadows from
 * it, so the shadows of the modern mode and the contact shadows read the same heights.
 *
 * <p>A tile that belongs to a building has the height of that building, which holds as well for its
 * smoking chimney, its radar and the game in the stadium; only the control tower of the airport
 * rises over the rest of it.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TileHeights {
  /** The greatest height. */
  public static final int MAX_HEIGHT = 255;

  /** The height of a tree, the lowest thing that stands up. */
  public static final int TREE_HEIGHT = 24;

  private static final int HOUSE_HEIGHT = 36;
  private static final int LANDMARK_HEIGHT = 48;
  private static final int PUBLIC_BUILDING_HEIGHT = 96;
  private static final int SEAPORT_HEIGHT = 40;
  private static final int AIRPORT_HEIGHT = 16;
  private static final int AIRPORT_TOWER_HEIGHT = 220;
  private static final int STATION_HEIGHT = 70;
  private static final int COAL_POWER_PLANT_HEIGHT = 150;
  private static final int STADIUM_HEIGHT = 128;
  private static final int NUCLEAR_POWER_PLANT_HEIGHT = 180;

  private static final int WIND_PLANT_HEIGHT = 110;

  private static final int SOLAR_PLANT_HEIGHT = 40;

  // the tower is the tile right of the center of the airport and one row up
  private static final int AIRPORT_TOWER_OFFSET_X = 1;
  private static final int AIRPORT_TOWER_OFFSET_Y = -1;
  // the game of the stadium and the radiation of the nuclear plant are loops that belong to
  // no building in tiles.rc
  private static final int FOOTBALL_GAME_TILES = 16;
  private static final int NUCLEAR_LOOP_FIRST = 952;
  private static final int NUCLEAR_LOOP_LAST = 955;

  /** For each tile number its height, a table because a map is scanned tile by tile. */
  private static final byte[] HEIGHTS = buildTable();

  /**
   * The height of the tile with the number {@code tile} (without the status bits), 0 for a number
   * that is no tile.
   */
  public static int heightOf(int tile) {
    return tile >= 0 && tile < HEIGHTS.length ? HEIGHTS[tile] & 0xff : 0;
  }

  private static byte[] buildTable() {
    byte[] table = new byte[Tiles.count()];
    for (int tile = 0; tile < table.length; tile++) {
      table[tile] = (byte) computeHeight(tile);
    }
    return table;
  }

  private static int computeHeight(int tile) {
    if (isLandmark(tile)) {
      return LANDMARK_HEIGHT;
    }
    int standalone = standaloneHeight(tile);
    return standalone >= 0 ? standalone : buildingPartHeight(tile);
  }

  /** The height of a tile that belongs to no building, or -1 for a tile that is none of them. */
  private static int standaloneHeight(int tile) {
    if (tile >= WOODS_LOW && tile <= WOODS5) {
      return TREE_HEIGHT;
    }
    if (tile >= LHTHR && tile <= HHTHR) {
      return HOUSE_HEIGHT;
    }
    if (tile >= FOOTBALLGAME1 && tile < FOOTBALLGAME1 + FOOTBALL_GAME_TILES) {
      return STADIUM_HEIGHT;
    }
    if (tile >= NUCLEAR_LOOP_FIRST && tile <= NUCLEAR_LOOP_LAST) {
      return NUCLEAR_POWER_PLANT_HEIGHT;
    }
    return -1;
  }

  private static int buildingPartHeight(int tile) {
    @Nullable TileSpec spec = Tiles.get(tile);
    if (spec == null) {
      return 0;
    }
    @Nullable TileSpec owner = spec.getOwner();
    if (owner == null) {
      return buildingHeight(tile);
    }
    if (isControlTower(owner, spec)) {
      return AIRPORT_TOWER_HEIGHT;
    }
    return buildingHeight(owner.getTileNumber());
  }

  private static boolean isControlTower(TileSpec owner, TileSpec part) {
    return owner.getTileNumber() == AIRPORT
        && part.getOwnerOffsetX() == AIRPORT_TOWER_OFFSET_X
        && part.getOwnerOffsetY() == AIRPORT_TOWER_OFFSET_Y;
  }

  /** The height of the building whose center is the tile {@code center}; 0 for no building. */
  private static int buildingHeight(int center) {
    return ZoneHeights.heightOfCenter(center).orElseGet(() -> landmarkHeight(center));
  }

  private static int landmarkHeight(int center) {
    return switch (center) {
      case HOSPITAL, CHURCH -> PUBLIC_BUILDING_HEIGHT;
      case PORT -> SEAPORT_HEIGHT;
      case AIRPORT -> AIRPORT_HEIGHT;
      case FIRESTATION, POLICESTATION -> STATION_HEIGHT;
      default -> plantOrStadiumHeight(center);
    };
  }

  private static int plantOrStadiumHeight(int center) {
    return switch (center) {
      case POWERPLANT -> COAL_POWER_PLANT_HEIGHT;
      case STADIUM, FULLSTADIUM -> STADIUM_HEIGHT;
      case NUCLEAR -> NUCLEAR_POWER_PLANT_HEIGHT;
      default -> modernBuildingHeight(center);
    };
  }

  private static int modernBuildingHeight(int center) {
    return switch (center) {
      case WIND_PLANT -> WIND_PLANT_HEIGHT;
      case SOLAR_PLANT -> SOLAR_PLANT_HEIGHT;
      case MUSEUM, TRAIN_STATION, OPEN_AIR_STAGE, CITY_HALL -> PUBLIC_BUILDING_HEIGHT;
      case LARGE_PARK -> TREE_HEIGHT;
      default -> 0;
    };
  }
}
