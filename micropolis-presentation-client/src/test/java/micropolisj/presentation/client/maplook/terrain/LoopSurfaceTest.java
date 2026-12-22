package micropolisj.presentation.client.maplook.terrain;

import static micropolisj.foundation.map.TileConstants.LOMASK;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import micropolisj.foundation.map.TileLoops;
import micropolisj.presentation.client.maplook.WaterShimmer;
import org.junit.jupiter.api.Test;

/**
 * The tile shader moves the surface of a place as the picture of the tile numbers says, which the
 * next image of a loop does not change.
 */
class LoopSurfaceTest {
  private static List<Integer> surfacesOf(int tile) {
    return List.of(WaterShimmer.surfaceOf(tile), TreeSway.surfaceOf(tile), Surf.surfaceOf(tile));
  }

  @Test
  void movesTheSameSurfaceForEveryImageOfALoop() {
    assertThat(IntStream.range(0, LOMASK).filter(TileLoops::isLooping))
        .isNotEmpty()
        .allMatch(tile -> surfacesOf(tile).equals(surfacesOf(TileLoops.imageAfter(tile, 1))));
  }
}
