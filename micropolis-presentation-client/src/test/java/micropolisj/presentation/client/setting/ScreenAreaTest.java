// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ScreenAreaTest {
  private static final ScreenArea SCREEN = new ScreenArea(0, 0, 1920, 1080);

  @Test
  void containsItself() {
    assertThat(SCREEN.contains(SCREEN)).isTrue();
  }

  @Test
  void containsASmallerAreaInside() {
    assertThat(SCREEN.contains(new ScreenArea(100, 50, 1200, 800))).isTrue();
  }

  @Test
  void doesNotContainAnAreaReachingOver() {
    assertThat(SCREEN.contains(new ScreenArea(1000, 50, 1200, 800))).isFalse();
  }

  @Test
  void doesNotContainAnAreaStartingBefore() {
    assertThat(SCREEN.contains(new ScreenArea(-1, 0, 100, 100))).isFalse();
  }

  @Test
  void leavesAnAreaInsideWhereItIs() {
    ScreenArea inside = new ScreenArea(100, 50, 1200, 800);

    assertThat(SCREEN.keepInside(inside)).isEqualTo(inside);
  }

  @Test
  void movesAnAreaReachingOverTheRightAndTheBottomBackInside() {
    assertThat(SCREEN.keepInside(new ScreenArea(1000, 500, 1040, 900)))
        .isEqualTo(new ScreenArea(880, 180, 1040, 900));
  }

  @Test
  void movesAnAreaStartingBeforeAnotherScreenOntoIt() {
    ScreenArea second = new ScreenArea(1920, 30, 1280, 770);

    assertThat(second.keepInside(new ScreenArea(1900, 0, 640, 400)))
        .isEqualTo(new ScreenArea(1920, 30, 640, 400));
  }

  @Test
  void showsTheUpperLeftCornerOfAnAreaThatIsTooLarge() {
    assertThat(SCREEN.keepInside(new ScreenArea(300, 200, 2000, 1200)))
        .isEqualTo(new ScreenArea(0, 0, 2000, 1200));
  }
}
