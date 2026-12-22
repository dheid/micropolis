package micropolisj.gameplay.power;

/** How many zones a map scan found with and without power. */
record ZoneCounts(int powered, int unpowered) {

  /** The counts before the first week, which no later week can have lost zones against. */
  static final ZoneCounts NONE = new ZoneCounts(0, 0);

  /**
   * The zones cut off since the earlier counts: the smaller of the drop of powered and the rise of
   * unpowered zones, so that neither a new zone without power nor a bulldozed one counts.
   */
  int lostSince(ZoneCounts earlier) {
    return Math.min(earlier.powered - powered, unpowered - earlier.unpowered);
  }
}
