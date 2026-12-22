package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static micropolisj.foundation.map.TileConstants.WIND_PLANT;
import static micropolisj.foundation.map.TileConstants.isConductive;

import com.google.common.collect.ImmutableSet;
import java.util.Arrays;
import java.util.Set;
import java.util.function.BooleanSupplier;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.route.TripRoads;
import micropolisj.gameplay.setting.CityRule;

/**
 * Whether power and a road would reach a zone, so that the player learns it before building the
 * zone. It only reads the map and draws no random number. Whether the plants have capacity left is
 * not checked, because the bolt on the zone tells that.
 */
public final class SiteCheck {

  /** Offsets of the neighbors to the north, east, south and west. */
  private static final int[] DX = {0, 1, 0, -1};

  private static final int[] DY = {-1, 0, 1, 0};

  /** A zone reaches this far from its center to each side. */
  private static final int ZONE_RADIUS = 1;

  private final TileView tiles;
  private final BooleanSupplier zonesNeedRoads;
  private final TripRoads roads;

  /** The tiles to walk, as {@code y * width + x}; made once, because the pointer asks often. */
  private final int[] queue;

  private final boolean[] seen;
  private int queued;

  public SiteCheck(ToolTarget target) {
    tiles = target;
    zonesNeedRoads = () -> target.hasRule(CityRule.ZONES_NEED_ROADS);
    roads = new TripRoads(target);
    queue = new int[target.getWidth() * target.getHeight()];
    seen = new boolean[queue.length];
  }

  /**
   * What a zone with its center at the given place would lack; nothing while {@link
   * CityRule#ZONES_NEED_ROADS} is off.
   */
  public Set<SiteNeed> missingAt(int centerX, int centerY) {
    if (!zonesNeedRoads.getAsBoolean()) {
      return ImmutableSet.of();
    }
    boolean hasRoad = roads.startAround(centerX, centerY) != -1;
    if (reachesPlant(centerX, centerY)) {
      return hasRoad ? ImmutableSet.of() : ImmutableSet.of(SiteNeed.ROAD);
    }
    return hasRoad
        ? ImmutableSet.of(SiteNeed.POWER)
        : ImmutableSet.of(SiteNeed.ROAD, SiteNeed.POWER);
  }

  /** Walks the conducting tiles breadth-first, from the sides of the zone to the first plant. */
  private boolean reachesPlant(int centerX, int centerY) {
    Arrays.fill(seen, false);
    queued = 0;
    int beside = ZONE_RADIUS + 1;
    for (int offset = -ZONE_RADIUS; offset <= ZONE_RADIUS; offset++) {
      offer(centerX + offset, centerY - beside);
      offer(centerX + offset, centerY + beside);
      offer(centerX - beside, centerY + offset);
      offer(centerX + beside, centerY + offset);
    }
    for (int head = 0; head < queued; head++) {
      int x = queue[head] % tiles.getWidth();
      int y = queue[head] / tiles.getWidth();
      char tile = tiles.getTile(x, y);
      if (tile == POWERPLANT || tile == NUCLEAR || tile == WIND_PLANT) {
        return true;
      }
      for (int direction = 0; direction < DX.length; direction++) {
        int nextX = x + DX[direction];
        int nextY = y + DY[direction];
        if (Math.abs(nextX - centerX) > ZONE_RADIUS || Math.abs(nextY - centerY) > ZONE_RADIUS) {
          offer(nextX, nextY);
        }
      }
    }
    return false;
  }

  private void offer(int x, int y) {
    if (tiles.testBounds(x, y)
        && !seen[y * tiles.getWidth() + x]
        && isConductive(tiles.getTile(x, y))) {
      seen[y * tiles.getWidth() + x] = true;
      queue[queued] = y * tiles.getWidth() + x;
      queued++;
    }
  }
}
