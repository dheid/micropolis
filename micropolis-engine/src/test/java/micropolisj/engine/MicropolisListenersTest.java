package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;

/** Observer registration on the engine. */
class MicropolisListenersTest {

  @Test
  void mapListenerIsToldAboutTileChanges() {
    Micropolis city = TestTown.flatCity(1);
    CountingMapListener listener = new CountingMapListener();
    city.addMapListener(listener);

    city.setTile(10, 10, TileConstants.RIVER);

    assertThat(listener.getTileChanges()).hasValue(1);
  }

  @Test
  void removedMapListenerIsNoLongerNotified() {
    Micropolis city = TestTown.flatCity(2);
    CountingMapListener listener = new CountingMapListener();
    city.addMapListener(listener);
    city.removeMapListener(listener);

    city.setTile(10, 10, TileConstants.RIVER);

    assertThat(listener.getTileChanges()).hasValue(0);
  }

  @Test
  void cityListenerIsToldAboutFundsChanges() {
    Micropolis city = TestTown.flatCity(3);
    CountingCityListener listener = new CountingCityListener();
    city.addListener(listener);

    city.spend(5);

    assertThat(listener.getFundsChanges().get()).isPositive();
  }

  @Test
  void removedCityListenerIsNoLongerNotified() {
    Micropolis city = TestTown.flatCity(4);
    CountingCityListener listener = new CountingCityListener();
    city.addListener(listener);
    city.removeListener(listener);

    city.spend(5);

    assertThat(listener.getFundsChanges()).hasValue(0);
  }

  @Test
  void removedEarthquakeListenerIsNoLongerNotified() {
    Micropolis city = TestTown.town(5);
    AtomicInteger notified = new AtomicInteger();
    EarthquakeListener listener = notified::incrementAndGet;
    city.addEarthquakeListener(listener);
    city.removeEarthquakeListener(listener);

    city.makeEarthquake();

    assertThat(notified).hasValue(0);
  }
}
