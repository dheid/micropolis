package micropolisj.presentation.client.layout;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.minimap.FakeViewport;
import org.junit.jupiter.api.Test;

/** Choosing a map for the small map, as the View menu does. */
class WindowViewsMapCallTest {
  private final WindowViews views =
      new WindowViews(new City(new Random(1)).getMapSource(), new FakeViewport());

  @Test
  void callsForTheSmallMapEvenWhenItIsOpen() {
    views.showMap(MapState.CRIME_OVERLAY);

    assertThat(views.getSidePanel().view().miniMapCalls()).isEqualTo(1);
  }
}
