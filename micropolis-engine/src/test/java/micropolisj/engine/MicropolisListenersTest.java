package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.map.TileConstants;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/** Observer registration on the engine. */
class MicropolisListenersTest {

  private static final class CountingMapListener implements MapListener {
    final AtomicInteger tileChanges = new AtomicInteger();

    @Override
    public void mapOverlayDataChanged() {
      // nothing to do
    }

    @Override
    public void spriteMoved(Sprite sprite) {
      // nothing to do
    }

    @Override
    public void tileChanged(int xpos, int ypos) {
      tileChanges.incrementAndGet();
    }

    @Override
    public void wholeMapChanged() {
      // nothing to do
    }
  }

  private static final class CountingCityListener implements CityListener {
    final AtomicInteger fundsChanges = new AtomicInteger();

    @Override
    public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
      // nothing to do
    }

    @Override
    public void citySound(Sound sound, CityLocation loc) {
      // nothing to do
    }

    @Override
    public void fundsChanged() {
      fundsChanges.incrementAndGet();
    }

    @Override
    public void optionsChanged() {
      // nothing to do
    }
  }

  @Test
  void mapListenerIsToldAboutTileChanges() {
    Micropolis city = TestTown.flatCity(1);
    CountingMapListener listener = new CountingMapListener();
    city.addMapListener(listener);

    city.setTile(10, 10, TileConstants.RIVER);

    assertThat(listener.tileChanges).hasValue(1);
  }

  @Test
  void removedMapListenerIsNoLongerNotified() {
    Micropolis city = TestTown.flatCity(2);
    CountingMapListener listener = new CountingMapListener();
    city.addMapListener(listener);
    city.removeMapListener(listener);

    city.setTile(10, 10, TileConstants.RIVER);

    assertThat(listener.tileChanges).hasValue(0);
  }

  @Test
  void cityListenerIsToldAboutFundsChanges() {
    Micropolis city = TestTown.flatCity(3);
    CountingCityListener listener = new CountingCityListener();
    city.addListener(listener);

    city.spend(5);

    assertThat(listener.fundsChanges.get()).isPositive();
  }

  @Test
  void removedCityListenerIsNoLongerNotified() {
    Micropolis city = TestTown.flatCity(4);
    CountingCityListener listener = new CountingCityListener();
    city.addListener(listener);
    city.removeListener(listener);

    city.spend(5);

    assertThat(listener.fundsChanges).hasValue(0);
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
