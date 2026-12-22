package micropolisj.gameplay.tool;

/** What a zone needs from its surroundings before it can grow. */
public enum SiteNeed {
  /** A road or rail that touches the zone. */
  ROAD,
  /** A connection to a power plant. */
  POWER
}
