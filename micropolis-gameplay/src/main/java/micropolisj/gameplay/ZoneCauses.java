package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.commercialZonePop;
import static micropolisj.foundation.map.TileConstants.isCommercialZone;
import static micropolisj.foundation.map.TileConstants.isIndustrialZone;
import static micropolisj.foundation.map.TileConstants.isResidentialZoneAny;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.BuildingCenters;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.ZoneType;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.overlay.GrowthLimits;
import micropolisj.gameplay.overlay.LandlockedSeaport;
import micropolisj.gameplay.overlay.PollutionSources;
import micropolisj.gameplay.route.StationWalks;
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
    Optional<CityLocation> center = new BuildingCenters(map).centerOf(x, y);
    center.ifPresent(building -> addBuildingProblems(causes, building, x, y));
    if (LandlockedSeaport.isAt(map, settings::has, x, y)) {
      causes.add(ZoneCause.PORT_WITHOUT_WATER);
    }
    addTrafficAndAirProblems(causes, x, y);
    addCrimeProblem(causes, x, y);
    if (center.isPresent() && isCheapForNoOtherReason(x, y)) {
      causes.add(ZoneCause.REMOTE_LOCATION);
    }
    return causes;
  }

  private void addBuildingProblems(List<ZoneCause> causes, CityLocation center, int x, int y) {
    int tile = map.getTile(center.getX(), center.getY());
    addTripProblem(causes, center, tile);
    addSupplyProblems(causes, center, x, y);
    // a limit of growth is worth naming only where nothing else keeps the zone from growing
    if (causes.isEmpty() && !isWithoutDemand(tile)) {
      addGrowthLimit(causes, center, tile);
    }
  }

  /**
   * Adds why the trips of a zone fail. A missing road is named with cheapest routes or with zones
   * that need roads; only cheapest routes can tell a missing destination.
   */
  private void addTripProblem(List<ZoneCause> causes, CityLocation center, int tile) {
    Optional<ZoneType> source = TripSource.sourceOf(tile);
    boolean routed = settings.has(CityRule.CHEAPEST_ROUTES);
    if (source.isEmpty() || !(routed || settings.has(CityRule.ZONES_NEED_ROADS))) {
      return;
    }
    TripOutcome outcome = trips.outcomeFor(source.get(), center.getX(), center.getY());
    switch (outcome) {
      case NO_ROAD ->
          causes.add(
              StationWalks.areAllowed(settings::has)
                  ? ZoneCause.NO_ROAD_OR_STATION
                  : ZoneCause.NO_ROAD);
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
  private void addGrowthLimit(List<ZoneCause> causes, CityLocation center, int tile) {
    if (isCommercialZone(tile)) {
      addLandValueLimit(causes, center.getX(), center.getY());
    } else if (tile == RESCLR) {
      addSparseNeighborhood(causes, center.getX(), center.getY());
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

  private void addSparseNeighborhood(List<ZoneCause> causes, int x, int y) {
    if (GrowthLimits.countHouses(map, x, y) == GrowthLimits.MAX_HOUSES
        && GrowthLimits.waitsForNeighbors(
            settings.has(CityRule.HOUSES_GROW_INTO_BLOCKS),
            overlays.populationDensity().valueAt(x, y))) {
      causes.add(ZoneCause.SPARSE_NEIGHBORHOOD);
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
  private void addSupplyProblems(List<ZoneCause> causes, CityLocation center, int x, int y) {
    // only the center tile of a zone carries the power bit, whichever of its tiles was asked
    if (!map.isTilePowered(center.getX(), center.getY())) {
      causes.add(ZoneCause.NO_POWER);
    }
    if (overlays.growthRate().valueAt(x, y) <= 0
        && isWithoutDemand(map.getTile(center.getX(), center.getY()))) {
      causes.add(ZoneCause.NO_DEMAND);
    }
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
