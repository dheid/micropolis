package micropolisj.gameplay.route;

import java.util.function.IntBinaryOperator;

/**
 * The searches of the trips of one zone type, in the order they are tried: first a route to a
 * destination that is not full, then one around jams, then the cheapest one whatever it costs. Each
 * is the next resort when the one before found nothing, so a rule changes where a trip ends, never
 * whether it arrives.
 */
public final class TripSearch {

  private final RouteGrid plain;
  private final RouteGrid congested;
  private final RouteGrid plainWithoutFull;
  private final RouteGrid congestedWithoutFull;

  /**
   * @param plain the roads and rails with a cost of one step each
   * @param congested the same, with the cost of a busy road raised
   * @param visits the visits at a cell, given its column and row, that tell which goals are full
   */
  public TripSearch(RouteGrid plain, RouteGrid congested, IntBinaryOperator visits) {
    this.plain = plain;
    this.congested = congested;
    plainWithoutFull = new FreeDestinations(plain, visits);
    congestedWithoutFull = new FreeDestinations(congested, visits);
  }

  /**
   * Searches the route of a trip.
   *
   * @param aroundJams whether a busy road costs more, which is {@link
   *     micropolisj.gameplay.setting.CityRule#CONGESTION_COSTS}
   * @param skipFullDestinations whether a route to a destination that is not full is searched
   *     first, which is {@link micropolisj.gameplay.setting.CityRule#FULL_DESTINATIONS}
   * @return the number of cells of the route, start and goal included, or 0 when there is none
   */
  public int search(
      RouteSearch routes,
      int startX,
      int startY,
      int maxSteps,
      boolean aroundJams,
      boolean skipFullDestinations) {
    if (skipFullDestinations) {
      int length =
          searchGrids(
              routes, startX, startY, maxSteps, aroundJams, congestedWithoutFull, plainWithoutFull);
      if (length > 0) {
        return length;
      }
    }
    return searchGrids(routes, startX, startY, maxSteps, aroundJams, congested, plain);
  }

  private static int searchGrids(
      RouteSearch routes,
      int startX,
      int startY,
      int maxSteps,
      boolean aroundJams,
      RouteGrid congested,
      RouteGrid plain) {
    if (aroundJams) {
      int length = routes.searchWithinSteps(startX, startY, congested, maxSteps);
      // a jam changes the way of a trip, never whether it arrives
      if (length > 0) {
        return length;
      }
    }
    return routes.search(startX, startY, plain, maxSteps * TripRoads.STEP_COST);
  }
}
