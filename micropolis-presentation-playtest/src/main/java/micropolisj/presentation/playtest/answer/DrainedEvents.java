package micropolisj.presentation.playtest.answer;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** The events since the last answer, both absent if there were none. */
public record DrainedEvents(@Nullable List<CityEvent> events, @Nullable Integer moreEvents) {
  // Copies the collections, so that an answer does not change after it was made.
  public DrainedEvents {
    events = events == null ? null : List.copyOf(events);
  }
}
