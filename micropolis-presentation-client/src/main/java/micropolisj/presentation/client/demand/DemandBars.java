package micropolisj.presentation.client.demand;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.DemandView;

/** The bars of the demand gauge, as the original draws them. */
public final class DemandBars {
  /** Width and height of the picture of the gauge. */
  public static final int PICTURE_WIDTH = 39;

  public static final int PICTURE_HEIGHT = 47;

  private static final int UPPER_EDGE = 19;
  private static final int LOWER_EDGE = 28;
  private static final int MAX_LENGTH = 16;
  private static final int BAR_WIDTH = 6;
  private static final int VALVE_PER_PIXEL = 100;

  private DemandBars() {}

  /**
   * The bars for the valves of {@code demand}; a zone without demand and without surplus has none.
   */
  public static List<DemandBar> barsOf(DemandView demand) {
    List<DemandBar> bars = new ArrayList<>();
    addBar(bars, DemandZone.RESIDENTIAL, demand.getResValve());
    addBar(bars, DemandZone.COMMERCIAL, demand.getComValve());
    addBar(bars, DemandZone.INDUSTRIAL, demand.getIndValve());
    return List.copyOf(bars);
  }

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

  private static void addBar(List<DemandBar> bars, DemandZone zone, int valve) {
    int length = -level(zone, valve);
    if (length == 0) {
      return;
    }
    int start = valve <= 0 ? LOWER_EDGE : UPPER_EDGE;
    bars.add(
        new DemandBar(
            zone, zone.getLeft(), Math.min(start, start + length), BAR_WIDTH, Math.abs(length)));
  }
}
