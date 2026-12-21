package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

class ViewGliderZoomTest {
  private static final int POINTER = GlidingViews.POINTER;

  private final MapView view = GlidingViews.view();
  private final ViewGlider glider = GlidingViews.gliding(view);

  private CityLocation tileAfter(long millis) {
    glider.frame(millis);
    return view.tileAt(POINTER, POINTER);
  }

  @Test
  void showsTheOldSizeWhenTheGlideBegins() {
    glider.zoomTo(32, POINTER, POINTER);
    glider.frame(1000);

    assertThat(view.getTileSize()).isEqualTo(16);
  }

  @Test
  void showsASizeBetweenTheTwoInTheMiddleOfTheGlide() {
    glider.zoomTo(32, POINTER, POINTER);
    glider.frame(1000);
    glider.frame(1090);

    assertThat(view.getTileSize()).isBetween(17, 31);
  }

  @Test
  void showsTheNewSizeAfterTheGlide() {
    glider.zoomTo(32, POINTER, POINTER);
    glider.frame(1000);
    glider.frame(1000 + ViewGlide.GLIDE_MILLIS);

    assertThat(view.getTileSize()).isEqualTo(32);
  }

  @Test
  void glidesUntilTheTargetIsReached() {
    glider.zoomTo(32, POINTER, POINTER);

    assertThat(glider.isMoving()).isTrue();
  }

  @Test
  void asksForNoFurtherFrameAfterTheGlide() {
    glider.zoomTo(32, POINTER, POINTER);
    glider.frame(1000);
    glider.frame(1000 + ViewGlide.GLIDE_MILLIS);

    assertThat(glider.isMoving()).isFalse();
  }

  @Test
  void keepsTheTileUnderThePointerAtEveryFrame() {
    glider.zoomTo(32, POINTER, POINTER);

    assertThat(
            List.of(
                tileAfter(1000),
                tileAfter(1045),
                tileAfter(1090),
                tileAfter(1135),
                tileAfter(1180)))
        .containsOnly(new CityLocation(16, 16));
  }

  @Test
  void namesTheTargetSizeWhileGliding() {
    glider.zoomTo(32, POINTER, POINTER);
    glider.frame(1000);

    assertThat(glider.getTargetTileSize()).isEqualTo(32);
  }
}
