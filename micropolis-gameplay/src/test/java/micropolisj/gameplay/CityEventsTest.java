package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CityEventsTest {

  private final CityEvents events = new CityEvents();
  private final RecordingListener listener = new RecordingListener();

  @Test
  void reportsToAddedListeners() {
    events.subscribe(listener);

    events.censusChanged();
    events.fundsChanged();

    assertThat(listener.getEvents()).containsExactly("census", "funds");
  }

  @Test
  void reportsNothingToRemovedListeners() {
    events.subscribe(listener);
    events.unsubscribe(listener);

    events.censusChanged();

    assertThat(listener.getEvents()).isEmpty();
  }
}
