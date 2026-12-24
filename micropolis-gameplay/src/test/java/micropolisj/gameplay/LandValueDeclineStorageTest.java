// This file is part of MicropolisJ.
// Copyright (C) 2026 MicropolisJ contributors
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The falling years are not part of a city file. */
class LandValueDeclineStorageTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityStorage storage = new City(parts).getStorage();

  @Test
  void aLoadedCityStartsWithoutCounts() {
    PollutedHouse.settle(parts);
    PollutedHouse.pollute(parts);
    parts.getScans().scanLand(96);

    storage.restore(storage.capture());

    assertThat(PollutedHouse.fallingYears(parts)).isZero();
  }
}
