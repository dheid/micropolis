package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

class ViewGliderRequestsTest {
  private final MapView view = GlidingViews.view();
  private final ViewGlider glider = GlidingViews.gliding(view);

  @Test
  void countsTheGlidesThatWereAskedFor() {
    glider.scrollBy(10, 0);
    glider.zoomTo(32, GlidingViews.POINTER, GlidingViews.POINTER);

    assertThat(glider.getRequests()).isEqualTo(2);
  }

  @Test
  void countsNoJumpWhileGlidingIsOff() {
    glider.setGliding(false);
    glider.scrollBy(10, 0);

    assertThat(glider.getRequests()).isZero();
  }

  @Test
  void tellsTheListenersWhenAGlideIsAskedFor() {
    int[] told = new int[1];
    glider.subscribe(() -> told[0]++);
    glider.scrollBy(10, 0);

    assertThat(told).containsExactly(1);
  }
}
