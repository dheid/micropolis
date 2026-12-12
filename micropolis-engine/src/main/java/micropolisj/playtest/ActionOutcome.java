package micropolisj.playtest;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** What an action did: its outcome, the changes of the status and the events. */
record ActionOutcome(
    @Nullable String outcome,
    StatusChanges changes,
    @Nullable List<CityEvent> events,
    @Nullable Integer moreEvents) {}
