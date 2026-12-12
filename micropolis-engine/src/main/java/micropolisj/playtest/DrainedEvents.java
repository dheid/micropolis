package micropolisj.playtest;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** The events since the last answer, both absent if there were none. */
record DrainedEvents(@Nullable List<CityEvent> events, @Nullable Integer moreEvents) {}
