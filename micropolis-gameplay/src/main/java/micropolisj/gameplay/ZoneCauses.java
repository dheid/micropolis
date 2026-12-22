package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.commercialZonePop;
import static micropolisj.foundation.map.TileConstants.isCommercialZone;
import static micropolisj.foundation.map.TileConstants.isIndustrialZone;
import static micropolisj.foundation.map.TileConstants.isResidentialZoneAny;
import static micropolisj.foundation.map.TileConstants.isZoneAny;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import micropolisj.foundation.map.ZoneType;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.overlay.GrowthLimits;
import micropolisj.gameplay.overlay.LandlockedSeaport;
import micropolisj.gameplay.overlay.PollutionSources;
import micropolisj.gameplay.route.TripCheck;
import micropolisj.gameplay.route.TripOutcome;
import micropolisj.gameplay.route.TripSource;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.view.ZoneCause;

/**
 * Derives why a place is as the query tool finds it, from what the simulation already knows. It
 * only reads, so the simulation is not changed by asking.
 */
@RequiredArgsConstructor
final class ZoneCauses {
  // the values of the overlays from which on a measure is worth explaining; the scan spreads
  // traces of pollution far, which are not worth a word, so the pollution needs a tenth of its
  // range
  private static final int POLLUTED = 10;
  private static final int CRIMINAL = 128;
  private static final int LOWER_CLASS_LAND_VALUE = 80;

  /** The traffic density above which the traffic is heavy (see {@code TrafficMap}). */
  private static final int HEAVY_TRAFFIC_DENSITY = 192;

  /** The coverage from which on police takes a good part off the base crime of 128. */
  private static final int POLICE_COVERAGE_ENOUGH = 100;

  private final CityMap map;
  private final CityOverlays overlays;
  private final DemandView demand;
  private final PollutionSources pollutionSources;
  private final CitySettings settings;
  private final TripCheck trips;

  /** The causes at {@code x}, {@code y}, the most important first. */
  List<ZoneCause> causesAt(int x, int y) {
    List<ZoneCause> causes = new ArrayList<>();
    int tile = map.getTile(x, y);
    boolean building = isZoneAny(tile);
    if (building) {
      addTripProblem(causes, x, y, tile);
      addSupplyProblems(causes, x, y, tile);
    }
    // a limit of growth is worth naming only where nothing else keeps the zone from growing
    if (building && causes.isEmpty() && !isWithoutDemand(tile)) {
      addGrowthLimit(causes, x, y, tile);
    }
    if (LandlockedSeaport.isAt(map, settings::has, x, y)) {
      causes.add(ZoneCause.PORT_WITHOUT_WATER);
    }
    addTrafficAndAirProblems(causes, x, y);
    addCrimeProblem(causes, x, y);
    if (building && isCheapForNoOtherReason(x, y)) {
      causes.add(ZoneCause.REMOTE_LOCATION);
    }
    return causes;
  }

  /**
   * Adds why the trips of a zone fail. A missing road is named with cheapest routes or with zones
   * that need roads; only cheapest routes can tell a missing destination.
   */
  private void addTripProblem(List<ZoneCause> causes, int x, int y, int tile) {
    Optional<ZoneType> source = TripSource.sourceOf(tile);
    boolean routed = settings.has(CityRule.CHEAPEST_ROUTES);
    if (source.isEmpty() || !(routed || settings.has(CityRule.ZONES_NEED_ROADS))) {
      return;
    }
    // trips start at the center of the zone, whichever of its tiles was asked
    TileSpec spec = Tiles.require(tile);
    TripOutcome outcome =
        trips.outcomeFor(source.get(), x - spec.getOwnerOffsetX(), y - spec.getOwnerOffsetY());
    switch (outcome) {
      case NO_ROAD -> causes.add(ZoneCause.NO_ROAD);
      case NO_DESTINATION -> {
        if (routed) {
          causes.add(ZoneCause.NO_DESTINATION_IN_REACH);
        }
      }
      case ARRIVED -> {
        // nothing to explain
      }
    }
  }

  /** Adds the limit at which a zone with power and demand stops growing. */
  private void addGrowthLimit(List<ZoneCause> causes, int x, int y, int tile) {
    TileSpec spec = Tiles.require(tile);
    int centerX = x - spec.getOwnerOffsetX();
    int centerY = y - spec.getOwnerOffsetY();
    if (isCommercialZone(tile)) {
      addLandValueLimit(causes, centerX, centerY);
    } else if (isResidentialZoneAny(tile)) {
      addSparseNeighborhood(causes, centerX, centerY);
    }
  }

  private void addLandValueLimit(List<ZoneCause> causes, int centerX, int centerY) {
    int population = commercialZonePop(map.getTile(centerX, centerY));
    if (GrowthLimits.hasRoomToGrow(population)
        && GrowthLimits.isHeldByLandValue(
            population, overlays.landValue().valueAt(centerX, centerY))) {
      causes.add(ZoneCause.LAND_VALUE_LIMITS_SIZE);
    }
  }

  /**
   * A house has no center of its own, so the empty zone it stands in is the one whose center lies
   * beside it: the center of any other zone is farther away.
   */
  private void addSparseNeighborhood(List<ZoneCause> causes, int x, int y) {
    for (int column = x - 1; column <= x + 1; column++) {
      for (int row = y - 1; row <= y + 1; row++) {
        if (map.testBounds(column, row)
            && map.getTile(column, row) == RESCLR
            && GrowthLimits.countHouses(map, column, row) == GrowthLimits.MAX_HOUSES
            && GrowthLimits.waitsForNeighbors(
                settings.has(CityRule.HOUSES_GROW_INTO_BLOCKS),
                overlays.populationDensity().valueAt(column, row))) {
          causes.add(ZoneCause.SPARSE_NEIGHBORHOOD);
        }
      }
    }
  }

  private void addTrafficAndAirProblems(List<ZoneCause> causes, int x, int y) {
    if (overlays.trafficDensity().valueAt(x, y) > HEAVY_TRAFFIC_DENSITY) {
      causes.add(ZoneCause.HEAVY_TRAFFIC);
    }
    if (isPolluted(x, y)) {
      causes.add(pollutionSources.mainSourceNear(x, y).orElse(ZoneCause.POLLUTION_DRIFTS_IN));
    }
  }

  private void addCrimeProblem(List<ZoneCause> causes, int x, int y) {
    if (isCriminal(x, y) && overlays.policeCoverage().valueAt(x, y) < POLICE_COVERAGE_ENOUGH) {
      causes.add(ZoneCause.FEW_POLICE);
    }
  }

  private boolean isPolluted(int x, int y) {
    return overlays.pollution().valueAt(x, y) >= POLLUTED;
  }

  private boolean isCriminal(int x, int y) {
    return overlays.crime().valueAt(x, y) >= CRIMINAL;
  }

  /** Cheap land that pollution or crime do not already explain. */
  private boolean isCheapForNoOtherReason(int x, int y) {
    return overlays.landValue().valueAt(x, y) < LOWER_CLASS_LAND_VALUE
        && !isPolluted(x, y)
        && !isCriminal(x, y);
  }

  /** Adds what keeps a building from working or growing: its power and the demand for it. */
  private void addSupplyProblems(List<ZoneCause> causes, int x, int y, int tile) {
    // only the center tile of a zone carries the power bit, whichever of its tiles was asked
    if (!isPowered(x, y, tile)) {
      causes.add(ZoneCause.NO_POWER);
    }
    if (overlays.growthRate().valueAt(x, y) <= 0 && isWithoutDemand(tile)) {
      causes.add(ZoneCause.NO_DEMAND);
    }
  }

  private boolean isPowered(int x, int y, int tile) {
    TileSpec spec = Tiles.get(tile);
    if (spec == null) {
      return map.isTilePowered(x, y);
    }
    return map.isTilePowered(x - spec.getOwnerOffsetX(), y - spec.getOwnerOffsetY());
  }

  private boolean isWithoutDemand(int tile) {
    if (isResidentialZoneAny(tile)) {
      return demand.getResValve() <= 0;
    }
    if (isCommercialZone(tile)) {
      return demand.getComValve() <= 0;
    }
    return isIndustrialZone(tile) && demand.getIndValve() <= 0;
  }
}
