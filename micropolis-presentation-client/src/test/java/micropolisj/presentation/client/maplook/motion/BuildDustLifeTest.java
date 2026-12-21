package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Random;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** How long the dust lives, and when no frame is needed for it. */
class BuildDustLifeTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final CityRect ZONE = new CityRect(4, 5, 3, 3);

  private final MapView view = new MapView(120, 100, TILE_SIZE);
  private final BuildFeedback feedback = new BuildFeedback(view, new Random(1));

  BuildDustLifeTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void isSettledBeforeAnythingIsUsed() {
    assertThat(feedback.isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileTheDustLives() {
    feedback.applied(MicropolisTool.RESIDENTIAL, ZONE);
    feedback.advance(BuildFeedback.DUST_MILLIS - 1);

    assertThat(feedback.isSettled()).isFalse();
  }

  @Test
  void isSettledOnceTheDustIsGone() {
    feedback.applied(MicropolisTool.RESIDENTIAL, ZONE);
    feedback.advance(BuildFeedback.DUST_MILLIS);

    assertThat(feedback.isSettled()).isTrue();
  }

  @Test
  void showsNoDustOnceItIsGone() {
    feedback.applied(MicropolisTool.RESIDENTIAL, ZONE);
    feedback.advance(BuildFeedback.DUST_MILLIS);

    assertThat(PuffList.puffsOf(feedback)).isEmpty();
  }

  @Test
  void fadesTheDustOut() {
    feedback.applied(MicropolisTool.RESIDENTIAL, ZONE);
    int young = PuffList.puffsOf(feedback).get(0).alpha();
    feedback.advance(BuildFeedback.DUST_MILLIS - 1);

    assertThat(PuffList.puffsOf(feedback).get(0).alpha()).isLessThan(young);
  }

  @Test
  void raisesTheDustAsItAges() {
    feedback.applied(MicropolisTool.RESIDENTIAL, ZONE);
    float low = PuffList.puffsOf(feedback).get(0).y();
    feedback.advance(BuildFeedback.DUST_MILLIS / 2);

    assertThat(PuffList.puffsOf(feedback).get(0).y()).isLessThan(low);
  }

  @Test
  void rejectsNegativeTime() {
    assertThatThrownBy(() -> feedback.advance(-1)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void isSettledAfterItIsCleared() {
    feedback.applied(MicropolisTool.RESIDENTIAL, ZONE);
    feedback.clear();

    assertThat(feedback.isSettled()).isTrue();
  }
}
