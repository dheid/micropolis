package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** The view zoomed in so far that it is smaller than three tiles. */
class MapViewCloseUpTest {

  private static final CityLocation TILE = new CityLocation(30, 40);

  private final MapView view = new MapView(120, 100, 96);

  @Test
  void revealsATileInTheMiddleIfTheRoomAroundItDoesNotFit() {
    view.resize(150, 200);

    view.reveal(TILE);

    assertThat(new int[] {view.getOriginX(), view.getOriginY()})
        .containsExactly(30 * 96 - 27, 40 * 96 - 52);
  }

  @Test
  void revealsTheStartOfATileThatIsLargerThanTheView() {
    view.resize(80, 60);

    view.reveal(TILE);

    assertThat(new int[] {view.getOriginX(), view.getOriginY()}).containsExactly(30 * 96, 40 * 96);
  }
}
