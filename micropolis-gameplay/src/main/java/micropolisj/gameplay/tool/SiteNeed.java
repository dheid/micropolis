package micropolisj.gameplay.tool;

/** What a zone needs from its surroundings before it can grow. */
public enum SiteNeed {
  /** A road that touches the zone or, with the rules for it, a train station in reach. */
  ROAD,
  /** A connection to a power plant. */
  POWER
}
