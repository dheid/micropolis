// This file is part of MicropolisJ.
// Copyright (C) 2026 MicropolisJ contributors
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.PollutedHouse;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

/** The falling years of the land value in the checkpoints of a city. */
class LandValueDeclineLayoutTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityCheckpoints checkpoints = new City(parts).getStorage().getCheckpoints();

  LandValueDeclineLayoutTest() {
    PollutedHouse.settle(parts);
    PollutedHouse.pollute(parts);
  }

  @Test
  void aCheckpointKeepsTheCounts() {
    parts.getScans().scanLand(96);
    CityCheckpoint checkpoint = checkpoints.capture();
    parts.getScans().scanLand(144);

    checkpoints.restore(checkpoint);

    assertThat(PollutedHouse.fallingYears(parts)).isOne();
  }

  @Test
  void aRestoredYearIsNotCountedTwice() {
    CityCheckpoint checkpoint = checkpoints.capture();
    parts.getScans().scanLand(96);
    checkpoints.restore(checkpoint);

    parts.getScans().scanLand(96);

    assertThat(PollutedHouse.fallingYears(parts)).isOne();
  }

  @Test
  void aCheckpointFromBeforeTheCountsRestoresACityWithoutAny() throws IOException {
    parts.getScans().scanLand(96);

    checkpoints.restore(EarlierLayoutsTest.read(StateLayout.GOALS));

    assertThat(parts.getScans().getLandValueDecline().valueAt(PollutedHouse.X, PollutedHouse.Y))
        .isZero();
  }
}
