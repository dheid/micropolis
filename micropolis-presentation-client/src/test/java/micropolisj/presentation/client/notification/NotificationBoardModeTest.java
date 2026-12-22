// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NotificationBoardModeTest {
  private GameMode mode = GameMode.MODERN;

  private final NotificationBoard board =
      new NotificationBoard(new City(new Random(1)).getMapSource(), rule -> false, () -> mode);

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private String shownDetail() {
    return checkNotNull(board.getView()).notice().detail();
  }

  @Test
  void tellsTheCauseOfADisasterInTheModernMode() {
    board.cityMessage(MicropolisMessage.FIRE_REPORT, null, 0);

    assertThat(shownDetail()).endsWith("fund them in full.");
  }

  @Test
  void dropsTheCauseWhenTheCitySwitchesToTheClassicMode() {
    board.cityMessage(MicropolisMessage.FIRE_REPORT, null, 0);
    mode = GameMode.CLASSIC;

    board.modeChanged();

    assertThat(shownDetail()).isEqualTo("A fire has been reported!");
  }

  @Test
  void leavesTheViewsAloneWhereTheWordsStayTheSame() {
    AtomicInteger calls = new AtomicInteger();
    board.cityMessage(MicropolisMessage.FIRE_REPORT, null, 0);
    board.subscribe(calls::incrementAndGet);

    board.modeChanged();

    assertThat(calls).hasValue(0);
  }
}
