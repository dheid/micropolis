package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.PORT;

import java.util.function.Predicate;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.Tiles;
import micropolisj.foundation.map.Waterfront;
import micropolisj.gameplay.setting.CityRule;

/** Tells a seaport that brings no trade, because it touches no water. */
public final class LandlockedSeaport {
  private static final int SIZE = 4;

  private LandlockedSeaport() {}

  /**
   * Whether {@code x}, {@code y} belongs to a seaport without water while {@link
   * CityRule#PORT_TRADE} and {@link CityRule#SEA_TRADE_NEEDS_WATER} are on.
   */
  public static boolean isAt(TileView map, Predicate<CityRule> rules, int x, int y) {
    if (!rules.test(CityRule.PORT_TRADE) || !rules.test(CityRule.SEA_TRADE_NEEDS_WATER)) {
      return false;
    }
    TileSpec spec = Tiles.require(map.getTile(x, y));
    int centerX = x - spec.getOwnerOffsetX();
    int centerY = y - spec.getOwnerOffsetY();
    return map.testBounds(centerX, centerY)
        && map.getTile(centerX, centerY) == PORT
        && !Waterfront.touches(map, centerX - 1, centerY - 1, SIZE);
  }
}
