package micropolisj.presentation.client.demand;

/** The length of the bars of the demand gauge, as the original measures them. */
public final class DemandBars {
  private static final int MAX_LENGTH = 16;
  private static final int VALVE_PER_PIXEL = 100;

  private DemandBars() {}

  /**
   * How many pixels of demand a zone shows: positive for demand, negative for surplus, 0 for
   * balance. Only the residential bar is limited, as in the original.
   */
  public static int level(DemandZone zone, int valve) {
    int level = valve / VALVE_PER_PIXEL;
    return zone == DemandZone.RESIDENTIAL
        ? Math.max(-MAX_LENGTH, Math.min(level, MAX_LENGTH))
        : level;
  }
}
