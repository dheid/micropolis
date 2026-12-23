package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import micropolisj.presentation.client.maplook.motion.ChimneyTiles;
import org.junit.jupiter.api.Test;

/** The smoke that stands still over a chimney where the moving smoke does not run. */
class StillPlumeTest {
  private static final float MOUTH_X = ChimneyTiles.SOURCE_X / 16f;
  private static final float MOUTH_Y = ChimneyTiles.SOURCE_Y / 16f;

  private final List<PlumePuff> puffs =
      IntStream.range(0, StillPlume.size()).mapToObj(StillPlume::puff).toList();

  @Test
  void hasThreePuffs() {
    assertThat(puffs).hasSize(3);
  }

  @Test
  void risesAboveTheMouthOfTheChimney() {
    assertThat(puffs)
        .extracting(PlumePuff::centerY)
        .isSortedAccordingTo((lower, upper) -> Float.compare(upper, lower))
        .allMatch(y -> y < MOUTH_Y);
  }

  @Test
  void driftsWithTheWindToTheRight() {
    assertThat(puffs).extracting(PlumePuff::centerX).isSorted().allMatch(x -> x >= MOUTH_X);
  }

  @Test
  void growsUpward() {
    assertThat(puffs).extracting(PlumePuff::diameter).doesNotHaveDuplicates().isSorted();
  }

  @Test
  void fadesUpward() {
    assertThat(puffs)
        .extracting(PlumePuff::alpha)
        .doesNotHaveDuplicates()
        .isSortedAccordingTo((first, next) -> Integer.compare(next, first))
        .allMatch(alpha -> alpha > 0 && alpha <= 255);
  }

  @Test
  void belongsToTheModernPicturesOfEitherResolution() {
    assertThat(StillPlume.belongsTo(new GraphicsSet(GraphicsSet.modern().folder(), 32))).isTrue();
  }

  @Test
  void isNoPartOfTheClassicPictures() {
    assertThat(StillPlume.belongsTo(GraphicsSet.classic())).isFalse();
  }
}
