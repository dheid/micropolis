package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.getDescriptionNumber;
import static micropolisj.foundation.map.TileConstants.isCommercialZone;
import static micropolisj.foundation.map.TileConstants.isIndustrialZone;
import static micropolisj.foundation.map.TileConstants.isRoadAny;

import java.util.List;
import java.util.Optional;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import micropolisj.foundation.map.ZoneType;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.overlay.PlaceStrengths;
import micropolisj.gameplay.overlay.PollutionSources;
import micropolisj.gameplay.overlay.RailNoise;
import micropolisj.gameplay.overlay.WideRoadFumes;
import micropolisj.gameplay.route.RoadlessZones;
import micropolisj.gameplay.route.TripCheck;
import micropolisj.gameplay.route.TripRoute;
import micropolisj.gameplay.route.TripSource;
import micropolisj.gameplay.route.ZoneVisits;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.ZoneQuery;
import micropolisj.gameplay.view.ZoneStrength;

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

  /** The visits below which a zone has few of them, and below which it has some. */
  private static final int FEW_VISITS = 64;

  private static final int SOME_VISITS = 160;

  /**
   * The traffic densities below which a road has none worth a word, and up to which it is light.
   */
  private static final int NO_TRAFFIC_BELOW = 64;

  private static final int LIGHT_TRAFFIC_UP_TO = 192;

  /** The density of a jam, the most the traffic map holds. */
  private static final int JAMMED_FROM = 240;

  private static final int NO_TRAFFIC = 1;
  private static final int LIGHT_TRAFFIC = 2;
  private static final int HEAVY_TRAFFIC = 3;
  private static final int JAMMED_TRAFFIC = 4;

  private static final int NO_VISITS = 1;
  private static final int FEW = 2;
  private static final int SOME = 3;
  private static final int MANY = 4;

  private final CityMap map;
  private final OverlayScans scans;
  private final ZoneCauses causes;
  private final CitySettings settings;
  private final TripRoute tripRoute;
  private final ZoneVisits visits;
  private final PlaceStrengths strengths;

  ZoneStatusQuery(CityMap map, OverlayScans scans, DemandView demand, CitySettings settings) {
    this.map = map;
    this.settings = settings;
    this.scans = scans;
    causes =
        new ZoneCauses(
            map,
            scans.getViews(),
            demand,
            new PollutionSources(
                map,
                new RailNoise(scans.getRailDensity(), settings),
                new WideRoadFumes(scans.getCarDensity())),
            settings,
            new TripCheck(map, settings));
    tripRoute = new TripRoute(map, scans, settings);
    visits = ZoneVisits.forCity(map, scans.getVisits(), settings);
    strengths =
        new PlaceStrengths(map, scans.getViews().center(), scans.getCenters().getTrust(), settings);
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

    zs.setVisits(visitsAt(xpos, ypos));
    zs.setTraffic(trafficAt(xpos, ypos));
    if (zs.getTraffic() != 0) {
      zs.setTrafficCourse(scans.getTrafficCourse(xpos, ypos));
    }
    zs.setRoute(routeAt(xpos, ypos));
    zs.setCauses(causes.causesAt(xpos, ypos));
    zs.setStrengths(strengthsAt(xpos, ypos));
    return zs;
  }

  @Override
  public List<CityLocation> zonesWithoutRoad() {
    return settings.has(CityRule.ZONES_NEED_ROADS)
        ? new RoadlessZones(map, settings).find()
        : List.of();
  }

  /**
   * The route of the trips of the zone of the tile as the modern mode finds it now; empty for any
   * other tile and where the trips do not take cheapest routes.
   */
  private List<CityLocation> routeAt(int xpos, int ypos) {
    int tile = map.getTile(xpos, ypos);
    Optional<ZoneType> source = TripSource.sourceOf(tile);
    if (source.isEmpty() || !settings.has(CityRule.CHEAPEST_ROUTES)) {
      return List.of();
    }
    // trips start at the center of the zone, whichever of its tiles was asked
    TileSpec spec = Tiles.require(tile);
    return tripRoute.from(
        source.get(), xpos - spec.getOwnerOffsetX(), ypos - spec.getOwnerOffsetY());
  }

  /**
   * What is good about the place of a home or shop, which grow by the land value; empty for any
   * other tile and in the classic mode.
   */
  private List<ZoneStrength> strengthsAt(int xpos, int ypos) {
    int tile = map.getTile(xpos, ypos);
    Optional<ZoneType> source = TripSource.sourceOf(tile);
    if (settings.getOptions().mode() != GameMode.MODERN
        || source.isEmpty()
        || source.get() == ZoneType.INDUSTRIAL) {
      return List.of();
    }
    TileSpec spec = Tiles.require(tile);
    return strengths.strengthsAt(xpos - spec.getOwnerOffsetX(), ypos - spec.getOwnerOffsetY());
  }

  /** The visits level of the zone of the tile, from the visits that drive its growth. */
  private int visitsAt(int xpos, int ypos) {
    int tile = map.getTile(xpos, ypos);
    if (!settings.has(CityRule.VISITS_DRIVE_GROWTH)
        || !settings.has(CityRule.CHEAPEST_ROUTES)
        || !(isCommercialZone(tile) || isIndustrialZone(tile))) {
      return 0;
    }
    // trips end beside a zone, so every tile of it shows what arrives around its center
    TileSpec spec = Tiles.require(tile);
    int arrived =
        visits.highestAround(xpos - spec.getOwnerOffsetX(), ypos - spec.getOwnerOffsetY());
    if (arrived == 0) {
      return NO_VISITS;
    }
    return arrived < FEW_VISITS ? FEW : arrived < SOME_VISITS ? SOME : MANY;
  }

  /** The traffic level of a road, which only the modern mode rates; 0 for any other tile. */
  private int trafficAt(int xpos, int ypos) {
    if (settings.getOptions().mode() != GameMode.MODERN || !isRoadAny(map.getTile(xpos, ypos))) {
      return 0;
    }
    int density = scans.getTrafficDensity(xpos, ypos);
    if (density < NO_TRAFFIC_BELOW) {
      return NO_TRAFFIC;
    }
    if (density <= LIGHT_TRAFFIC_UP_TO) {
      return LIGHT_TRAFFIC;
    }
    return density < JAMMED_FROM ? HEAVY_TRAFFIC : JAMMED_TRAFFIC;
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
