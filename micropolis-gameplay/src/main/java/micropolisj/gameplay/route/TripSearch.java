package micropolisj.gameplay.route;

import java.util.function.Function;
import java.util.function.IntBinaryOperator;

/**
 * The searches of the trips of one zone type, in the order they are tried: first a route to a
 * destination that is not full, then one around jams, then the cheapest one whatever it costs. Each
 * is the next resort when the one before found nothing, so a rule changes where a trip ends, never
 * whether it arrives.
 */
public final class TripSearch {

  private final TripRouter plain;
  private final TripRouter congested;
  private final TripRouter plainWithoutFull;
  private final TripRouter congestedWithoutFull;

  /**
   * @param plain the roads and rails with a cost of one step each
   * @param congested the same, with the cost of a busy road raised
   * @param visits the visits at a cell, given its column and row, that tell which goals are full
   * @param routers makes the searches over a grid
   */
  TripSearch(
      RouteGrid plain,
      RouteGrid congested,
      IntBinaryOperator visits,
      Function<RouteGrid, TripRouter> routers) {
    this.plain = routers.apply(plain);
    this.congested = routers.apply(congested);
    plainWithoutFull = routers.apply(new FreeDestinations(plain, visits));
    congestedWithoutFull = routers.apply(new FreeDestinations(congested, visits));
  }

  /**
   * Searches the route of a trip.
   *
   * @param weighted whether tiles cost differently: a busy road more with {@link
   *     micropolisj.gameplay.setting.CityRule#CONGESTION_COSTS}, a rail less with {@link
   *     micropolisj.gameplay.setting.CityRule#TRAIN_STATIONS}
   * @param skipFullDestinations whether a route to a destination that is not full is searched
   *     first, which is {@link micropolisj.gameplay.setting.CityRule#FULL_DESTINATIONS}
   * @return the number of cells of the route, start and goal included, or 0 when there is none
   */
  public int search(
      RouteSearch routes,
      RouteStarts starts,
      int maxSteps,
      boolean weighted,
      boolean skipFullDestinations) {
    if (skipFullDestinations) {
      int length =
          searchGrids(routes, starts, maxSteps, weighted, congestedWithoutFull, plainWithoutFull);
      if (length > 0) {
        return length;
      }
    }
    return searchGrids(routes, starts, maxSteps, weighted, congested, plain);
  }

  private static int searchGrids(
      RouteSearch routes,
      RouteStarts starts,
      int maxSteps,
      boolean weighted,
      TripRouter congested,
      TripRouter plain) {
    if (weighted) {
      int length = congested.search(routes, starts, maxSteps);
      // a jam changes the way of a trip, never whether it arrives
      if (length > 0) {
        return length;
      }
    }
    return plain.search(routes, starts, maxSteps);
  }
}
