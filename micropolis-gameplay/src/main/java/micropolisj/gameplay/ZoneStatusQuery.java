package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.getDescriptionNumber;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.overlay.PollutionSources;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.view.ZoneQuery;

/** Answers the query tool: what stands on a tile, how its surroundings rate and why. */
final class ZoneStatusQuery implements ZoneQuery {
  private static final int HOSPITAL_NAME = 28;
  private static final int CHURCH_NAME = 29;
  private static final int PARK_NAME = 30;
  private static final int COAL_SMOKE_NAME = 31;

  /** The tiles from the center of a building of nine tiles to its first and last one. */
  private static final int NINE_TILE_REACH = 4;

  private static final int PARK_TILES = 4;

  /** The first and last tile of the animated smoke of the coal power plant in tiles.rc. */
  private static final int FIRST_COAL_SMOKE = 916;

  private static final int LAST_COAL_SMOKE = 931;

  private final CityMap map;
  private final OverlayScans scans;
  private final ZoneCauses causes;
  private final CitySettings settings;

  ZoneStatusQuery(CityMap map, OverlayScans scans, DemandView demand, CitySettings settings) {
    this.map = map;
    this.settings = settings;
    this.scans = scans;
    causes = new ZoneCauses(map, scans.getViews(), demand, new PollutionSources(map));
  }

  @Override
  public ZoneStatus statusAt(int xpos, int ypos) {
    ZoneStatus zs = new ZoneStatus();
    zs.setBuilding(descriptionOf(map.getTile(xpos, ypos)));

    int z;
    z = scans.getPopulationDensity(xpos, ypos) / 64 % 4;
    zs.setPopDensity(z + 1);

    z = scans.getLandValue(xpos, ypos);
    z = z < 30 ? 4 : z < 80 ? 5 : z < 150 ? 6 : 7;
    zs.setLandValue(z + 1);

    CityOverlays overlays = scans.getViews();
    z = overlays.crime().valueAt(xpos, ypos) / 64 % 4 + 8;
    zs.setCrimeLevel(z + 1);

    z = Math.max(13, overlays.pollution().valueAt(xpos, ypos) / 64 % 4 + 12);
    zs.setPollution(z + 1);

    z = overlays.growthRate().valueAt(xpos, ypos);
    z = z < 0 ? 16 : z == 0 ? 17 : z <= 100 ? 18 : 19;
    zs.setGrowthRate(z + 1);

    zs.setCauses(causes.causesAt(xpos, ypos));
    return zs;
  }

  /** The number of the name of a tile, which the modern mode tells apart more finely. */
  private int descriptionOf(int tile) {
    if (!settings.has(CityRule.EXACT_QUERY_NAMES)) {
      return getDescriptionNumber(tile);
    }
    if (Math.abs(tile - TileConstants.HOSPITAL) <= NINE_TILE_REACH) {
      return HOSPITAL_NAME;
    }
    if (Math.abs(tile - TileConstants.CHURCH) <= NINE_TILE_REACH) {
      return CHURCH_NAME;
    }
    if (tile >= TileConstants.WOODS2 && tile < TileConstants.WOODS2 + PARK_TILES) {
      return PARK_NAME;
    }
    if (tile >= FIRST_COAL_SMOKE && tile <= LAST_COAL_SMOKE) {
      return COAL_SMOKE_NAME;
    }
    return getDescriptionNumber(tile);
  }
}
