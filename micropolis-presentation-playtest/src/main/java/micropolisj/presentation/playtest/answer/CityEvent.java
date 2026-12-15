package micropolisj.presentation.playtest.answer;

import org.jspecify.annotations.Nullable;

/** A message of the city, where it happened if it has a place, and how often. */
public record CityEvent(
    String event, @Nullable Integer x, @Nullable Integer y, @Nullable Integer count) {}
