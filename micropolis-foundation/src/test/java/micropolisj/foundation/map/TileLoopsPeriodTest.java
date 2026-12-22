package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.LTRFBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** How long the loops are, so that a view can count its frames within a period of all of them. */
class TileLoopsPeriodTest {

  @Test
  void countsTheImagesOfALoop() {
    assertThat(TileLoops.lengthOf(LTRFBASE)).isEqualTo(4);
  }

  @Test
  void countsNoImagesOfAStillTile() {
    assertThat(TileLoops.lengthOf((int) ROADS)).isZero();
  }

  @Test
  void endsEveryLoopWithItsPeriod() {
    assertThat(IntStream.range(0, LOMASK).filter(TileLoops::isLooping))
        .allMatch(tile -> TileLoops.period() % TileLoops.lengthOf(tile) == 0);
  }
}
