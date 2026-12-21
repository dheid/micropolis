package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.presentation.client.minimap.ViewFrame;
import org.junit.jupiter.api.Test;

class MapViewportTest {
  private final MapView view = MapViews.sized(120, 100, 16, 160, 160);
  private final MapViewport viewport = new MapViewport(view);

  private int[] origin() {
    return new int[] {view.getOriginX(), view.getOriginY()};
  }

  @Test
  void framesTheShownPartInTiles() {
    view.scrollTo(32, 16);

    assertThat(viewport.frame()).isEqualTo(new ViewFrame(2, 1, 10, 10));
  }

  @Test
  void centersOnAPlaceInTiles() {
    viewport.centerOn(60, 50);

    assertThat(origin()).containsExactly(60 * 16 - 80, 50 * 16 - 80);
  }

  @Test
  void pansThreeTilesAStep() {
    viewport.pan(1, 1, /* wholeScreen= */ false);

    assertThat(origin()).containsExactly(48, 48);
  }

  @Test
  void pansAWholeScreen() {
    viewport.pan(1, 0, /* wholeScreen= */ true);

    assertThat(origin()).containsExactly(160, 0);
  }

  @Test
  void reportsWhenTheShownPartChanges() {
    AtomicInteger calls = new AtomicInteger();
    viewport.subscribe(calls::incrementAndGet);

    viewport.pan(0, 1, /* wholeScreen= */ false);

    assertThat(calls).hasValue(1);
  }

  @Test
  void leavesAStepOfTheKeysToTheMover() {
    RecordingViewMover mover = new RecordingViewMover();
    new MapViewport(view, mover).pan(1, -1, /* wholeScreen= */ false);

    assertThat(mover.getCalls()).containsExactly("scroll 48 -48");
  }
}
