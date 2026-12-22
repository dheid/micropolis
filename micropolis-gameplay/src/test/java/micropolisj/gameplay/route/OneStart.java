package micropolisj.gameplay.route;

/** The start of a search that has only one. */
final class OneStart {

  private OneStart() {}

  static RouteStarts startAt(int x, int y) {
    RouteStarts starts = new RouteStarts(1);
    starts.add(x, y);
    return starts;
  }
}
