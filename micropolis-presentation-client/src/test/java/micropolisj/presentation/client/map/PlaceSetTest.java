package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The places of a map that have to be looked at again, as a set of numbers. */
class PlaceSetTest {
  private final PlaceSet places = new PlaceSet(5);

  private List<Integer> held() {
    List<Integer> held = new ArrayList<>();
    places.forEach(held::add);
    return held;
  }

  @Test
  void holdsEachPlaceOnce() {
    places.set(3, /* held= */ true);
    places.set(3, /* held= */ true);

    assertThat(held()).containsExactly(3);
  }

  @Test
  void forgetsAPlaceAndKeepsTheOthers() {
    places.set(1, /* held= */ true);
    places.set(3, /* held= */ true);
    places.set(4, /* held= */ true);

    places.set(1, /* held= */ false);

    assertThat(held()).containsExactlyInAnyOrder(3, 4);
  }

  @Test
  void changesNothingWhenItForgetsAPlaceItDoesNotHold() {
    places.set(2, /* held= */ true);

    places.set(0, /* held= */ false);

    assertThat(held()).containsExactly(2);
  }
}
