package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityRect;
import org.junit.jupiter.api.Test;

class MapViewVisibleTilesTest {
  private final MapView view = new MapView(120, 100, 16);

  @Test
  void followsScrollingAndCountsPartlyShownTiles() {
    view.resize(160, 80);
    view.scrollTo(40, 16);

    assertThat(view.getVisibleTiles()).isEqualTo(new CityRect(2, 1, 11, 5));
  }

  @Test
  void followsZooming() {
    view.resize(160, 80);
    view.zoomTo(32, 0, 0);

    assertThat(view.getVisibleTiles()).isEqualTo(new CityRect(0, 0, 5, 3));
  }

  @Test
  void endsAtTheEdgeOfAMapSmallerThanTheView() {
    view.resize(4000, 4000);

    assertThat(view.getVisibleTiles()).isEqualTo(new CityRect(0, 0, 120, 100));
  }
}
