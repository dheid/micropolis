package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CityEventsTest {

  private final CityEvents events = new CityEvents();
  private final RecordingListener listener = new RecordingListener();

  @Test
  void reportsToAddedListeners() {
    events.add(listener);

    events.censusChanged();
    events.fundsChanged();

    assertThat(listener.getEvents()).containsExactly("census", "funds");
  }

  @Test
  void reportsNothingToRemovedListeners() {
    events.add(listener);
    events.remove(listener);

    events.censusChanged();

    assertThat(listener.getEvents()).isEmpty();
  }
}
