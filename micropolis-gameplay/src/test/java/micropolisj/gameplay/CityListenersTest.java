package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** Observer registration on the engine. */
class CityListenersTest {

  @Test
  void mapListenerIsToldAboutTileChanges() {
    City city = TownFixture.flatCity(1);
    CountingMapListener listener = new CountingMapListener();
    city.getMapEvents().subscribe(listener);

    city.getCityMap().setTile(10, 10, TileConstants.RIVER);

    assertThat(listener.getTileChanges()).hasValue(1);
  }

  @Test
  void removedMapListenerIsNoLongerNotified() {
    City city = TownFixture.flatCity(2);
    CountingMapListener listener = new CountingMapListener();
    city.getMapEvents().subscribe(listener);
    city.getMapEvents().unsubscribe(listener);

    city.getCityMap().setTile(10, 10, TileConstants.RIVER);

    assertThat(listener.getTileChanges()).hasValue(0);
  }

  @Test
  void cityListenerIsToldAboutFundsChanges() {
    City city = TownFixture.flatCity(3);
    CountingCityListener listener = new CountingCityListener();
    city.getCityEvents().subscribe(listener);

    city.getToolTarget().spend(5);

    assertThat(listener.getFundsChanges().get()).isPositive();
  }

  @Test
  void removedCityListenerIsNoLongerNotified() {
    City city = TownFixture.flatCity(4);
    CountingCityListener listener = new CountingCityListener();
    city.getCityEvents().subscribe(listener);
    city.getCityEvents().unsubscribe(listener);

    city.getToolTarget().spend(5);

    assertThat(listener.getFundsChanges()).hasValue(0);
  }

  @Test
  void cityListenerMayLeaveWhileTheOthersAreTold() {
    City city = TownFixture.flatCity(6);
    CityEvents events = city.getCityEvents();
    CountingCityListener last = new CountingCityListener();
    events.subscribe(new LeavingCityListener(events));
    events.subscribe(last);

    city.getToolTarget().spend(5);

    assertThat(last.getFundsChanges().get()).isPositive();
  }

  @Test
  void removedEarthquakeListenerIsNoLongerNotified() {
    City city = TownFixture.town(5);
    AtomicInteger notified = new AtomicInteger();
    EarthquakeListener listener = notified::incrementAndGet;
    city.getMapEvents().addEarthquakeListener(listener);
    city.getMapEvents().removeEarthquakeListener(listener);

    city.getDisasters().earthquake();

    assertThat(notified).hasValue(0);
  }
}
