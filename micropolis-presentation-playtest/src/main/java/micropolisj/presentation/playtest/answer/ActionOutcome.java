package micropolisj.presentation.playtest.answer;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** What an action did: its outcome, the changes of the status and the events. */
public record ActionOutcome(
    @Nullable String outcome,
    StatusChanges changes,
    @Nullable List<CityEvent> events,
    @Nullable Integer moreEvents) {
  // Copies the collections, so that an answer does not change after it was made.
  public ActionOutcome {
    events = events == null ? null : List.copyOf(events);
  }
}
