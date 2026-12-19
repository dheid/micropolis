// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.view;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * The zone filter of the original: a range for each value of the city. A place passes if each of
 * its values lies in the range of that value.
 */
public record ZoneFilter(Map<FilterValue, ValueRange> ranges) {

  /** Copies the ranges, so that the filter cannot change. */
  public ZoneFilter {
    Map<FilterValue, ValueRange> copy = new EnumMap<>(FilterValue.class);
    copy.putAll(checkNotNull(ranges));
    ranges = Collections.unmodifiableMap(copy);
  }

  /** The filter that lets every place through. */
  public static ZoneFilter open() {
    Map<FilterValue, ValueRange> ranges = new EnumMap<>(FilterValue.class);
    for (FilterValue value : FilterValue.values()) {
      ranges.put(value, value.fullRange());
    }
    return new ZoneFilter(ranges);
  }

  /** The range of the value. */
  public ValueRange range(FilterValue value) {
    return checkNotNull(ranges.get(value), "no range for %s", value);
  }

  /** This filter with another range for one value. */
  public ZoneFilter with(FilterValue value, ValueRange range) {
    Map<FilterValue, ValueRange> changed = new EnumMap<>(FilterValue.class);
    changed.putAll(ranges);
    changed.put(checkNotNull(value), checkNotNull(range));
    return new ZoneFilter(changed);
  }

  /** Whether the tile at this place passes every range. */
  public boolean accepts(CityOverlays overlays, int xpos, int ypos) {
    for (Map.Entry<FilterValue, ValueRange> entry : ranges.entrySet()) {
      if (!entry.getKey().passes(entry.getValue(), overlays, xpos, ypos)) {
        return false;
      }
    }
    return true;
  }
}
