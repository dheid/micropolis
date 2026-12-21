package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

class ViewGliderZoomRetargetTest {
  private static final int POINTER = GlidingViews.POINTER;

  private final MapView view = GlidingViews.view();
  private final ViewGlider glider = GlidingViews.gliding(view);

  @Test
  void startsAnotherZoomFromTheSizeShown() {
    glider.zoomTo(32, POINTER, POINTER);
    glider.frame(1000);
    glider.frame(1090);
    int shown = view.getTileSize();
    glider.zoomTo(64, POINTER, POINTER);
    glider.frame(1090);

    assertThat(view.getTileSize()).isEqualTo(shown);
  }

  @Test
  void endsTheGlideAtTheTargetWhenGlidingIsSwitchedOff() {
    glider.zoomTo(32, POINTER, POINTER);
    glider.frame(1000);
    glider.setGliding(false);

    assertThat(view.getTileSize()).isEqualTo(32);
  }

  @Test
  void keepsTheTileOfThePointerWhenTheViewIsMovedDuringTheGlide() {
    glider.zoomTo(32, POINTER, POINTER);
    glider.frame(1000);
    glider.scrollBy(48, 0);
    CityLocation moved = view.tileAt(POINTER, POINTER);
    glider.frame(1000 + ViewGlide.GLIDE_MILLIS);

    assertThat(view.tileAt(POINTER, POINTER)).isEqualTo(moved);
  }
}
