package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.isRailLine;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;

/**
 * The pollution of a busy rail line: noise and diesel (#1304). Only a line with a capacity has a
 * traffic density that says how busy it is, so the rule needs {@code RAIL_CAPACITY} and {@code
 * CHEAPEST_ROUTES} too.
 */
@RequiredArgsConstructor
public final class RailNoise {

  /** The density above which a line is busy: below it {@link TrafficMap} animates no cars. */
  private static final int BUSY_ABOVE = 64;

  /** The density above which a line is crowded: from there {@link TrafficMap} calls it heavy. */
  private static final int CROWDED_ABOVE = 192;

  /**
   * Half of the 50 that a road of light traffic emits in the tile data, because a train carries
   * more people over the same ground than the cars it replaces.
   */
  static final int BUSY_RAIL_POLLUTION = 25;

  /** Half of the 75 that a road of heavy traffic emits, rounded down. */
  static final int CROWDED_RAIL_POLLUTION = 37;

  private final OverlayView traffic;
  private final CitySettings settings;

  /** What a tile emits in addition to its own pollution value, 0 for all but a busy rail. */
  public int pollutionOf(int tile, int x, int y) {
    if (!isRailLine(tile) || !isOn()) {
      return 0;
    }
    int density = traffic.valueAt(x, y);
    if (density > CROWDED_ABOVE) {
      return CROWDED_RAIL_POLLUTION;
    }
    return density > BUSY_ABOVE ? BUSY_RAIL_POLLUTION : 0;
  }

  private boolean isOn() {
    return settings.has(CityRule.RAIL_NOISE)
        && settings.has(CityRule.RAIL_CAPACITY)
        && settings.has(CityRule.CHEAPEST_ROUTES);
  }
}
