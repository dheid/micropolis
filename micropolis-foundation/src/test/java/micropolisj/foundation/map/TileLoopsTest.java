package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.FOOTBALLGAME1;
import static micropolisj.foundation.map.TileConstants.FOOTBALLGAME2;
import static micropolisj.foundation.map.TileConstants.FOUNTAIN;
import static micropolisj.foundation.map.TileConstants.HTRFBASE;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.LTRFBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.TINYEXP;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Which tiles repeat their images, and which image they show after some frames. */
class TileLoopsTest {

  /** The first images of the radar, the smoke of the coal plant and the nuclear plant. */
  private static final int RADAR = 832;

  private static final int COAL_SMOKE = 916;
  private static final int NUCLEAR_SWIRL = 952;

  /** A tile number that tiles.rc does not define. */
  private static final int UNKNOWN_TILE = LOMASK;

  @ParameterizedTest
  @ValueSource(
      ints = {
        FIRE,
        LTRFBASE,
        HTRFBASE,
        RADAR,
        FOUNTAIN,
        COAL_SMOKE,
        FOOTBALLGAME1,
        FOOTBALLGAME2,
        NUCLEAR_SWIRL
      })
  void repeatsTheImagesOfALoop(int tile) {
    assertThat(TileLoops.isLooping(tile)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {ROADS, TINYEXP, TINYEXP + 7, UNKNOWN_TILE})
  void repeatsNoStillTileAndNoExplosion(int tile) {
    assertThat(TileLoops.isLooping(tile)).isFalse();
  }

  @Test
  void showsOneImageAFrame() {
    assertThat(IntStream.range(0, 4).map(frames -> TileLoops.imageAfter(LTRFBASE, frames)))
        .containsExactly(80, 128, 112, 96);
  }

  @Test
  void startsOverAfterTheLastImage() {
    assertThat(TileLoops.imageAfter(FIRE + 5, 4)).isEqualTo(FIRE + 1);
  }

  @Test
  void startsOverWhenTheFrameCounterOverflows() {
    assertThat(TileLoops.imageAfter(FIRE, Integer.MIN_VALUE + 1)).isEqualTo(FIRE + 1);
  }

  @ParameterizedTest
  @ValueSource(ints = {ROADS, TINYEXP, UNKNOWN_TILE})
  void keepsATileThatDoesNotLoop(int tile) {
    assertThat(TileLoops.imageAfter(tile, 3)).isEqualTo(tile);
  }

  @Test
  void turnsATileOfASequenceThatEndsIntoTheNextOne() {
    assertThat(TileLoops.successorOf(TINYEXP)).isEqualTo(TINYEXP + 1);
  }

  @ParameterizedTest
  @ValueSource(ints = {ROADS, FIRE, LTRFBASE, UNKNOWN_TILE})
  void leavesStillTilesAndLoopsOnTheMap(int tile) {
    assertThat(TileLoops.successorOf(tile)).isEqualTo(tile);
  }

  /** The simulation may not behave differently for another image of the same loop. */
  @Test
  void allImagesOfALoopHaveTheSameProperties() {
    assertThat(IntStream.range(0, LOMASK).filter(TileLoops::isLooping))
        .isNotEmpty()
        .allMatch(tile -> propertiesOf(tile).equals(propertiesOf(TileLoops.imageAfter(tile, 1))));
  }

  private static List<Object> propertiesOf(int tile) {
    TileSpec spec = Tiles.require(tile);
    return Arrays.asList(
        spec.isCanBulldoze(),
        spec.isCanBurn(),
        spec.isCanConduct(),
        spec.isOverWater(),
        spec.isZone(),
        spec.getAttribute("behavior"),
        spec.getDescriptionNumber(),
        spec.getPollutionValue(),
        spec.getOwner(),
        spec.getOnPower(),
        spec.getOnShutdown());
  }
}
