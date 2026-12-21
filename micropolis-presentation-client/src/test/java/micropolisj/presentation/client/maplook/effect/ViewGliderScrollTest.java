package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

class ViewGliderScrollTest {
  private final MapView view = GlidingViews.view();
  private final ViewGlider glider = GlidingViews.gliding(view);

  @Test
  void stillShowsTheOldPlaceWhenTheGlideBegins() {
    glider.scrollBy(160, 0);
    glider.frame(1000);

    assertThat(view.getOriginX()).isEqualTo(160);
  }

  @Test
  void showsAPlaceBetweenTheTwoInTheMiddleOfTheGlide() {
    glider.scrollBy(160, 0);
    glider.frame(1000);
    glider.frame(1090);

    assertThat(view.getOriginX()).isBetween(161, 319);
  }

  @Test
  void showsTheNewPlaceAfterTheGlide() {
    glider.scrollBy(160, -80);
    glider.frame(1000);
    glider.frame(1000 + ViewGlide.GLIDE_MILLIS);

    assertThat(new int[] {view.getOriginX(), view.getOriginY()}).containsExactly(320, 80);
  }

  @Test
  void asksForNoFurtherFrameAfterTheGlide() {
    glider.scrollBy(160, 0);
    glider.frame(1000);
    glider.frame(1000 + ViewGlide.GLIDE_MILLIS);

    assertThat(glider.isMoving()).isFalse();
  }

  @Test
  void addsAKeyStepToTheTargetOfTheGlideUnderWay() {
    glider.scrollBy(100, 0);
    glider.frame(1000);
    glider.frame(1050);
    glider.scrollBy(100, 0);
    glider.frame(1050);
    glider.frame(1050 + ViewGlide.GLIDE_MILLIS);

    assertThat(view.getOriginX()).isEqualTo(360);
  }

  @Test
  void neverTargetsPlacesBeyondTheEdgeOfTheMap() {
    glider.scrollBy(100_000, 0);
    glider.frame(1000);
    glider.scrollBy(-100, 0);
    glider.frame(1000);
    glider.frame(1000 + ViewGlide.GLIDE_MILLIS);

    assertThat(view.getOriginX()).isEqualTo(120 * 16 - 400 - 100);
  }

  @Test
  void followsAPointerThatDragsTheViewDuringTheGlide() {
    glider.scrollBy(160, 0);
    glider.frame(1000);
    view.scrollTo(0, 0);
    glider.frame(1090);

    assertThat(view.getOriginX()).isZero();
  }

  @Test
  void stopsTheGlideWhenTheViewMovesByItself() {
    glider.scrollBy(160, 0);
    glider.frame(1000);
    view.scrollTo(0, 0);
    glider.frame(1090);

    assertThat(glider.isMoving()).isFalse();
  }

  @Test
  void jumpsWhenGlidingIsOff() {
    glider.setGliding(false);
    glider.scrollBy(160, 0);

    assertThat(view.getOriginX()).isEqualTo(320);
  }

  @Test
  void jumpsToThePlaceWhenGlidingIsSwitchedOffDuringTheGlide() {
    glider.scrollBy(160, 0);
    glider.frame(1000);
    glider.setGliding(false);

    assertThat(view.getOriginX()).isEqualTo(320);
  }
}
