package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.isCommercialZone;
import static micropolisj.foundation.map.TileConstants.isIndustrialZone;
import static micropolisj.foundation.map.TileConstants.isResidentialZoneAny;
import static micropolisj.foundation.map.TileConstants.isZoneAny;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.overlay.PollutionSources;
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

  /** The causes at {@code x}, {@code y}, the most important first. */
  List<ZoneCause> causesAt(int x, int y) {
    List<ZoneCause> causes = new ArrayList<>();
    int tile = map.getTile(x, y);
    boolean building = isZoneAny(tile);
    if (building) {
      addSupplyProblems(causes, x, y, tile);
    }
    addTrafficAndAirProblems(causes, x, y);
    addCrimeProblem(causes, x, y);
    if (building && isCheapForNoOtherReason(x, y)) {
      causes.add(ZoneCause.REMOTE_LOCATION);
    }
    return causes;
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
