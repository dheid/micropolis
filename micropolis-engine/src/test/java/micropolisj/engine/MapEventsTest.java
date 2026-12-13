package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class MapEventsTest {

  private final MapEvents events = new MapEvents();
  private final RecordingListener listener = new RecordingListener();

  @Test
  void reportsToAddedListeners() {
    events.addListener(listener);

    events.tileChanged(1, 2);
    events.wholeMapChanged();

    assertThat(listener.getEvents()).containsExactly("tile", "map");
  }

  @Test
  void reportsNothingToRemovedListeners() {
    events.addListener(listener);
    events.removeListener(listener);

    events.tileChanged(1, 2);

    assertThat(listener.getEvents()).isEmpty();
  }

  @Test
  void reportsEarthquakesUntilTheListenerIsRemoved() {
    AtomicInteger earthquakes = new AtomicInteger();
    EarthquakeListener counter = earthquakes::incrementAndGet;
    events.addEarthquakeListener(counter);

    events.earthquakeStarted();
    events.removeEarthquakeListener(counter);
    events.earthquakeStarted();

    assertThat(earthquakes).hasValue(1);
  }
}
