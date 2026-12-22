package micropolisj.gameplay.route;

/** Searches the routes over one grid of the trips. */
@FunctionalInterface
interface TripRouter {

  /** As {@link RouteSearch#search(RouteStarts, RouteGrid, int)} over the grid of this router. */
  int search(RouteSearch routes, RouteStarts starts, int maxSteps);
}
