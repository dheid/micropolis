// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SpeedTest {

  @Test
  void superSlowAdvancesMoreSlowlyThanSlow() {
    assertThat(Speed.SUPER_SLOW.getAnimationDelay()).isGreaterThan(Speed.SLOW.getAnimationDelay());
  }

  @Test
  void keepsTheOrdinalsStoredInSaveFiles() {
    assertThat(Speed.values())
        .startsWith(Speed.PAUSED, Speed.SLOW, Speed.NORMAL, Speed.FAST, Speed.SUPER_FAST);
  }
}
