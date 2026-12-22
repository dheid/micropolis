// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class DisasterCausesTest {

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static String causeOf(MicropolisMessage message, GameMode mode) {
    return new DisasterCauses(() -> mode).noticeOf(message, null).cause();
  }

  @ParameterizedTest
  @EnumSource(
      value = MicropolisMessage.class,
      names = {
        "FIRE_REPORT",
        "FLOOD_REPORT",
        "TORNADO_REPORT",
        "EARTHQUAKE_REPORT",
        "MONSTER_REPORT",
        "MELTDOWN_REPORT"
      })
  void tellsTheCauseOfADisasterInTheModernMode(MicropolisMessage message) {
    assertThat(causeOf(message, GameMode.MODERN)).isNotEmpty();
  }

  @Test
  void tellsWhyAMonsterCame() {
    assertThat(causeOf(MicropolisMessage.MONSTER_REPORT, GameMode.MODERN))
        .isEqualTo(
            "Monsters come by chance only to heavily polluted cities. To cut pollution, ease"
                + " traffic jams and use nuclear instead of coal power.");
  }

  @Test
  void tellsNoCauseInTheClassicMode() {
    assertThat(causeOf(MicropolisMessage.MONSTER_REPORT, GameMode.CLASSIC)).isEmpty();
  }

  @Test
  void tellsNoCauseForAMessageWithoutOne() {
    assertThat(causeOf(MicropolisMessage.HIGH_CRIME, GameMode.MODERN)).isEmpty();
  }
}
