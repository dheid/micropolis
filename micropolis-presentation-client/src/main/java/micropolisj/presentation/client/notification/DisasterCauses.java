// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ResourceBundle;
import java.util.Set;
import java.util.function.Supplier;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.text.LocalizedBundle;
import org.jspecify.annotations.Nullable;

/**
 * Adds to the notice of a disaster why it happened and what the player can do about it, an aid of
 * the modern mode.
 */
final class DisasterCauses {
  private static final ResourceBundle MESSAGE_STRINGS = new LocalizedBundle("strings.CityMessages");

  private static final String PARAGRAPH = "\n\n";

  private static final Set<MicropolisMessage> CAUSED =
      Set.of(
          MicropolisMessage.FIRE_REPORT,
          MicropolisMessage.FLOOD_REPORT,
          MicropolisMessage.TORNADO_REPORT,
          MicropolisMessage.EARTHQUAKE_REPORT,
          MicropolisMessage.MONSTER_REPORT,
          MicropolisMessage.MELTDOWN_REPORT);

  private final Supplier<GameMode> mode;

  DisasterCauses(Supplier<GameMode> mode) {
    this.mode = checkNotNull(mode);
  }

  /** The notice of a message, with the cause below its detail where there is one to tell. */
  Notice noticeOf(MicropolisMessage message, @Nullable CityLocation place) {
    return explain(message, NotificationModel.ofMessage(message, place));
  }

  /** The notice of the message, with the cause below its detail where there is one to tell. */
  Notice explain(MicropolisMessage message, Notice notice) {
    if (mode.get() != GameMode.MODERN || !CAUSED.contains(message)) {
      return notice;
    }
    String cause = MESSAGE_STRINGS.getString(message.name() + ".cause");
    return new Notice(
        notice.title(),
        notice.detail() + PARAGRAPH + cause,
        notice.kind(),
        notice.location(),
        notice.link());
  }
}
