package micropolisj.presentation.client.hint;

import micropolisj.foundation.map.CityLocation;
import org.jspecify.annotations.Nullable;

/** A situation the city is in, with the place where it is, or null for the city as a whole. */
record Finding(@Nullable CityLocation place) {}
