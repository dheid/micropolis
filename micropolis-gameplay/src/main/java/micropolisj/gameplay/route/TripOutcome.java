package micropolisj.gameplay.route;

/** How the trips of a zone fare, as {@link TripCheck} finds it. */
public enum TripOutcome {
  /** A trip finds a destination within reach. */
  ARRIVED,
  /** No road or rail touches the zone, so a trip cannot start. */
  NO_ROAD,
  /** A road touches the zone, but no destination lies within reach of it. */
  NO_DESTINATION
}
