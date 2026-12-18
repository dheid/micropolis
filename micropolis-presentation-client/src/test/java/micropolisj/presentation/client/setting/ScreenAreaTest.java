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
}
