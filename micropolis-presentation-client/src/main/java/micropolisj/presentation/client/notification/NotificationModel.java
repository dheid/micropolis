// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.notification;

import java.util.ResourceBundle;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedBundle;
import org.jspecify.annotations.Nullable;

/** Decides which notice the pane shows for an event, whatever draws it. */
public final class NotificationModel {
  private static final ResourceBundle MESSAGE_STRINGS = new LocalizedBundle("strings.CityMessages");

  /** The markup of the texts that starts a new line. */
  private static final String LINE_BREAK = "<br>";

  private NotificationModel() {}

  /** Whether the message opens a notice, or is only advice shown in the message line. */
  public static boolean opensNotice(MicropolisMessage message) {
    return message.isUseNotificationPane();
  }

  /** The notice of a message, with the place it happened or null for a message without one. */
  public static Notice ofMessage(MicropolisMessage message, @Nullable CityLocation place) {
    String detail = MESSAGE_STRINGS.getString(message.name() + ".detail").replace(LINE_BREAK, "\n");
    return new Notice(
        MESSAGE_STRINGS.getString(message.name() + ".title"), detail, kindOf(message), place);
  }

  /** The notice of a queried zone, whose table the front end adds. */
  public static Notice ofQuery(CityLocation zone) {
    return new Notice(
        GuiStrings.STRINGS.getString("notification.query_hdr"), "", NoticeKind.QUERY, zone);
  }

  private static NoticeKind kindOf(MicropolisMessage message) {
    if (message.isPraise()) {
      return NoticeKind.MILESTONE;
    }
    return switch (message) {
      case POP_2K_REACHED,
          POP_10K_REACHED,
          POP_50K_REACHED,
          POP_100K_REACHED,
          POP_500K_REACHED,
          SCENARIO_WON ->
          NoticeKind.MILESTONE;
      default -> NoticeKind.ALERT;
    };
  }
}
