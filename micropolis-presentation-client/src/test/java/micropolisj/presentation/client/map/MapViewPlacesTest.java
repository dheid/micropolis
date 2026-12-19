package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.chalk.ChalkPoint;
import org.junit.jupiter.api.Test;

class MapViewPlacesTest {
  private final MapView view = MapViews.sized(120, 100, 16, 200, 160);

  private int[] origin() {
    return new int[] {view.getOriginX(), view.getOriginY()};
  }

  @Test
  void zoomingKeepsTheSpotUnderThePointerInPlace() {
    view.scrollTo(300, 200);

    view.zoomTo(24, 50, 60);

    // 24 px tiles instead of 16: the map point (350, 260) is now at (525, 390), 50/60 from the edge
    assertThat(origin()).containsExactly(475, 330);
  }

  @Test
  void keepsTheChalkOnTheMap() {
    assertThat(view.chalkPointAt(-5, 10_000)).isEqualTo(new ChalkPoint(0, 100 * 16 - 1));
  }

  @Test
  void findsTheTileUnderAPixelOfTheView() {
    view.scrollTo(100, 40);

    assertThat(view.tileAt(20, 10)).isEqualTo(new CityLocation(7, 3));
  }

  @Test
  void tellsWhetherATileIsWhollyInView() {
    view.scrollTo(100, 40);

    assertThat(
            new boolean[] {
              view.showsWhole(new CityLocation(7, 3)),
              view.showsWhole(new CityLocation(6, 3)),
              view.showsWhole(new CityLocation(18, 3))
            })
        .containsExactly(true, false, false);
  }

  @Test
  void revealsATileWithOneTileOfRoomAround() {
    view.reveal(new CityLocation(30, 40));

    assertThat(origin()).containsExactly(32 * 16 - 200, 42 * 16 - 160);
  }

  @Test
  void callsTheListenersWhenItScrolls() {
    AtomicInteger calls = new AtomicInteger();
    view.subscribe(calls::incrementAndGet);

    view.scrollTo(10, 10);

    assertThat(calls).hasValue(1);
  }

  @Test
  void stopsCallingAfterTheSubscriptionEnded() {
    AtomicInteger calls = new AtomicInteger();
    view.subscribe(calls::incrementAndGet).run();

    view.scrollTo(10, 10);

    assertThat(calls).hasValue(0);
  }
}
