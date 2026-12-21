package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.isCommercialZone;
import static micropolisj.foundation.map.TileConstants.isIndustrialZone;
import static micropolisj.foundation.map.TileConstants.isResidentialZoneAny;
import static micropolisj.foundation.map.TileConstants.isZoneAny;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import micropolisj.foundation.map.ZoneType;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.overlay.PollutionSources;
import micropolisj.gameplay.route.TripCheck;
import micropolisj.gameplay.route.TripOutcome;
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

  /** The tiles from the center of a building of nine tiles to its first and last one. */
  private static final int BUILDING_REACH = 4;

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
    addTrafficAndAirProblems(causes, x, y);
    addCrimeProblem(causes, x, y);
    if (building && isCheapForNoOtherReason(x, y)) {
      causes.add(ZoneCause.REMOTE_LOCATION);
    }
    return causes;
  }

  /** Adds why the trips of a zone fail; only cheapest routes have an answer to give. */
  private void addTripProblem(List<ZoneCause> causes, int x, int y, int tile) {
    Optional<ZoneType> source = tripSourceOf(tile);
    if (source.isEmpty() || !settings.has(CityRule.CHEAPEST_ROUTES)) {
      return;
    }
    // trips start at the center of the zone, whichever of its tiles was asked
    TileSpec spec = Tiles.require(tile);
    TripOutcome outcome =
        trips.outcomeFor(source.get(), x - spec.getOwnerOffsetX(), y - spec.getOwnerOffsetY());
    switch (outcome) {
      case NO_ROAD -> causes.add(ZoneCause.NO_ROAD);
      case NO_DESTINATION -> causes.add(ZoneCause.NO_DESTINATION_IN_REACH);
      case ARRIVED -> {
        // nothing to explain
      }
    }
  }

  /** The type of the zone whose trips start from the tile, if it is a part of one. */
  private static Optional<ZoneType> tripSourceOf(int tile) {
    if (isResidentialZoneAny(tile)) {
      return isHospitalOrChurch(tile) ? Optional.empty() : Optional.of(ZoneType.RESIDENTIAL);
    }
    if (isCommercialZone(tile)) {
      return Optional.of(ZoneType.COMMERCIAL);
    }
    return isIndustrialZone(tile) ? Optional.of(ZoneType.INDUSTRIAL) : Optional.empty();
  }

  /** Hospitals and churches belong to the residential zones but send no trips. */
  private static boolean isHospitalOrChurch(int tile) {
    return Math.abs(tile - TileConstants.HOSPITAL) <= BUILDING_REACH
        || Math.abs(tile - TileConstants.CHURCH) <= BUILDING_REACH;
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
    if (!map.isTilePowered(x, y)) {
      causes.add(ZoneCause.NO_POWER);
    }
    if (overlays.growthRate().valueAt(x, y) <= 0 && isWithoutDemand(tile)) {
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
