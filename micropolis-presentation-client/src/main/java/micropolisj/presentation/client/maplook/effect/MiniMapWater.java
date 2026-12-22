package micropolisj.presentation.client.maplook.effect;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.maplook.WaterShimmer;

/** Whether a city has water that the small map lets shimmer. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MiniMapWater {
  /** Whether a tile of {@code tiles} holds open water. */
  public static boolean isIn(TileView tiles) {
    for (int y = 0; y < tiles.getHeight(); y++) {
      for (int x = 0; x < tiles.getWidth(); x++) {
        if (WaterShimmer.surfaceOf(tiles.getTile(x, y) & TileConstants.NUMBER_MASK)
            == WaterShimmer.OPEN_WATER) {
          return true;
        }
      }
    }
    return false;
  }
}
