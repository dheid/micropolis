// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TimePeriodTest {

  @Test
  void offersTenYearsAndOneHundredTwentyYears() {
    assertThat(TimePeriod.values())
        .containsExactly(TimePeriod.TEN_YEARS, TimePeriod.ONETWENTY_YEARS);
  }

  @Test
  void parsesItsNameBackToTheConstant() {
    assertThat(TimePeriod.valueOf("ONETWENTY_YEARS")).isEqualTo(TimePeriod.ONETWENTY_YEARS);
  }
}
