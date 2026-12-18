package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MapViewTest {
  private final MapView view = MapViews.sized(120, 100, 16, 200, 160);

  private int[] origin() {
    return new int[] {view.getOriginX(), view.getOriginY()};
  }

  @Test
  void scrollsToAPixelOfTheMap() {
    view.scrollTo(300, 200);

    assertThat(origin()).containsExactly(300, 200);
  }

  @Test
  void neverScrollsBeforeTheStartOfTheMap() {
    view.scrollTo(-5, -7);

    assertThat(origin()).containsExactly(0, 0);
  }

  @Test
  void neverScrollsPastTheEndOfTheMap() {
    view.scrollTo(5000, 5000);

    assertThat(origin()).containsExactly(120 * 16 - 200, 100 * 16 - 160);
  }

  @Test
  void staysAtTheStartWhileTheMapIsSmallerThanTheView() {
    view.resize(3000, 2000);
    view.scrollTo(40, 40);

    assertThat(origin()).containsExactly(0, 0);
  }

  @Test
  void scrollsByPixels() {
    view.scrollTo(100, 100);
    view.scrollBy(-30, 20);

    assertThat(origin()).containsExactly(70, 120);
  }

  @Test
  void keepsTheViewInsideASmallerMapOfAnotherCity() {
    view.scrollTo(1000, 1000);

    view.showMap(20, 20);

    assertThat(origin()).containsExactly(20 * 16 - 200, 20 * 16 - 160);
  }
}
