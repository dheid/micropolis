// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.view;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class ZoneFilterTest {

  private static boolean accepts(FilterValue value, int measured, int minimum, int maximum) {
    return ZoneFilter.open()
        .with(value, new ValueRange(minimum, maximum))
        .accepts(FixedOverlays.measuring(value, measured), 0, 0);
  }

  @ParameterizedTest
  @EnumSource(FilterValue.class)
  void rejectsAValueBelowTheMinimum(FilterValue value) {
    assertThat(accepts(value, 40, 41, 100)).isFalse();
  }

  @ParameterizedTest
  @EnumSource(FilterValue.class)
  void rejectsAValueAboveTheMaximum(FilterValue value) {
    assertThat(accepts(value, 101, 41, 100)).isFalse();
  }

  @ParameterizedTest
  @CsvSource({"41", "100"})
  void acceptsAValueOnABound(int measured) {
    assertThat(accepts(FilterValue.CRIME, measured, 41, 100)).isTrue();
  }

  @Test
  void ignoresARangeWhoseMinimumIsAboveItsMaximum() {
    assertThat(accepts(FilterValue.CRIME, 10, 200, 100)).isTrue();
  }

  @Test
  void aMaximumAtTheEndOfTheScaleDoesNotLimit() {
    assertThat(accepts(FilterValue.POLICE_COVERAGE, 1500, 100, 1000)).isTrue();
  }

  @Test
  void aMinimumAtTheStartOfTheScaleDoesNotLimit() {
    assertThat(accepts(FilterValue.GROWTH_RATE, -300, -200, 0)).isTrue();
  }

  @Test
  void theOpenFilterAcceptsEveryPlace() {
    assertThat(ZoneFilter.open().accepts(FixedOverlays.measuring(FilterValue.CRIME, 9999), 0, 0))
        .isTrue();
  }

  @Test
  void keepsTheRangesOfTheOtherValues() {
    ZoneFilter filter = ZoneFilter.open().with(FilterValue.CRIME, new ValueRange(1, 2));

    assertThat(filter.range(FilterValue.POLLUTION)).isEqualTo(FilterValue.POLLUTION.fullRange());
  }
}
