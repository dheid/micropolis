package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.TREEBASE;
import static micropolisj.foundation.map.TileConstants.WOODS5;
import static micropolisj.foundation.map.TileConstants.isFountain;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.CityCenter;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.view.ZoneStrength;

/**
 * Derives what is good about the surroundings of a zone that grows by the land value. It only
 * reads, so the simulation is not changed by asking.
 */
@RequiredArgsConstructor
public final class PlaceStrengths {
  /** A third of the distance from the center that still counts for the land value. */
  private static final int CENTER_REACH = 20;

  private static final int SURROUNDING_REACH = 4;

  /** Four natural tiles in a block add 30 to its land value. */
  private static final int ENOUGH_TILES = 4;

  /** The last tile of the river edges in tiles.rc; water is every tile from the river to it. */
  private static final int LAST_WATER = 20;

  private final CityMap map;
  private final CityCenter center;
  private final CityCenterTrust trust;
  private final CitySettings settings;

  /** The strengths around the center tile of a zone at {@code x}, {@code y}. */
  public List<ZoneStrength> strengthsAt(int x, int y) {
    List<ZoneStrength> strengths = new ArrayList<>();
    if (isNearCenter(x, y)) {
      strengths.add(ZoneStrength.CENTER_NEARBY);
    }
    if (hasEnoughNear(x, y, tile -> tile >= RIVER && tile <= LAST_WATER)) {
      strengths.add(ZoneStrength.WATER_NEARBY);
    }
    boolean greenFountains = settings.has(CityRule.FOUNTAINS_ARE_GREEN);
    if (hasEnoughNear(
        x,
        y,
        tile -> (tile >= TREEBASE && tile <= WOODS5) || (greenFountains && isFountain(tile)))) {
      strengths.add(ZoneStrength.GREEN_NEARBY);
    }
    return strengths;
  }

  private boolean hasEnoughNear(int x, int y, IntPredicate kind) {
    int found = 0;
    for (int column = x - SURROUNDING_REACH; column <= x + SURROUNDING_REACH; column++) {
      for (int row = y - SURROUNDING_REACH; row <= y + SURROUNDING_REACH; row++) {
        if (map.testBounds(column, row) && kind.test(map.getTile(column, row))) {
          found++;
        }
      }
    }
    return found >= ENOUGH_TILES;
  }

  /** Whether the center of the city, computed from its zones, is close by. */
  private boolean isNearCenter(int x, int y) {
    return trust.isKnown()
        && Math.abs(x - center.getCenterX()) + Math.abs(y - center.getCenterY()) <= CENTER_REACH;
  }
}
