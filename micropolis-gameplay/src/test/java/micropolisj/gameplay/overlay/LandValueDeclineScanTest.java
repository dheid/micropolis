// This file is part of MicropolisJ.
// Copyright (C) 2026 MicropolisJ contributors
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.PollutedHouse;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** When the scans of the overlays count a falling year. */
class LandValueDeclineScanTest {

  private final CityParts parts = TownFixture.flatParts(1);

  LandValueDeclineScanTest() {
    PollutedHouse.settle(parts);
    PollutedHouse.pollute(parts);
  }

  @Test
  void theScanOfTheWeekThatTurnsTheYearCountsTheFall() {
    parts.getScans().scanLand(96);

    assertThat(PollutedHouse.fallingYears(parts)).isOne();
  }

  @Test
  void theScansWithinTheYearCountNothing() {
    parts.getScans().scanLand(95);

    assertThat(PollutedHouse.fallingYears(parts)).isZero();
  }
}
