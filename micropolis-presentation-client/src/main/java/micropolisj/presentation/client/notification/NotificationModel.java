// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.notification;

import java.text.MessageFormat;
import java.util.EnumSet;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.function.Predicate;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.presentation.client.text.HousingWording;
import micropolisj.presentation.client.text.LocalizedBundle;
import org.jspecify.annotations.Nullable;

/** Decides which notice the pane shows for an event, whatever draws it. */
public final class NotificationModel {
  private static final ResourceBundle MESSAGE_STRINGS = new LocalizedBundle("strings.CityMessages");

  /** The markup of the texts that starts a new line. */
  private static final String LINE_BREAK = "<br>";

  private static final Set<MicropolisMessage> DISASTERS =
      EnumSet.of(
          MicropolisMessage.FIRE_REPORT,
          MicropolisMessage.MONSTER_REPORT,
          MicropolisMessage.TORNADO_REPORT,
          MicropolisMessage.EARTHQUAKE_REPORT,
          MicropolisMessage.PLANECRASH_REPORT,
          MicropolisMessage.SHIPWRECK_REPORT,
          MicropolisMessage.TRAIN_CRASH_REPORT,
          MicropolisMessage.COPTER_CRASH_REPORT,
          MicropolisMessage.FIREBOMBING_REPORT,
          MicropolisMessage.EXPLOSION_REPORT,
          MicropolisMessage.FLOOD_REPORT,
          MicropolisMessage.MELTDOWN_REPORT,
          MicropolisMessage.RIOTING_REPORT);

  private NotificationModel() {}

  /** Whether the message opens a notice, or is only advice shown in the message line. */
  public static boolean opensNotice(MicropolisMessage message, Predicate<CityRule> rules) {
    return message.isUseNotificationPane()
        || (message == MicropolisMessage.EARTHQUAKE_REPORT
            && rules.test(CityRule.EARTHQUAKE_NOTICE));
  }

  /** The notice of a message, with the place it happened or null for a message without one. */
  public static Notice ofMessage(MicropolisMessage message, @Nullable CityLocation place) {
    return ofMessage(message, place, HousingWording.costs());
  }

  /** The notice of a message, in the words about the housing problem of {@code housing}. */
  static Notice ofMessage(
      MicropolisMessage message, @Nullable CityLocation place, HousingWording housing) {
    String key = housing.keyFor(message.name());
    String detail = MESSAGE_STRINGS.getString(key + ".detail").replace(LINE_BREAK, "\n");
    return new Notice(
        MESSAGE_STRINGS.getString(key + ".title"), "", detail, "", kindOf(message), place, "");
  }

  /** The notice of a power outage that left so many zones dark. */
  static Notice ofPowerOutage(@Nullable CityLocation place, int darkZones) {
    Notice notice = ofMessage(MicropolisMessage.ZONES_LOST_POWER, place);
    if (darkZones == 0) {
      return notice;
    }
    String count =
        MessageFormat.format(MESSAGE_STRINGS.getString("ZONES_LOST_POWER.count"), darkZones);
    return new Notice(
        notice.title(),
        count,
        notice.detail(),
        notice.cause(),
        notice.kind(),
        notice.location(),
        notice.link());
  }

  static NoticeKind kindOf(MicropolisMessage message) {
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
      default -> DISASTERS.contains(message) ? NoticeKind.DISASTER : NoticeKind.ALERT;
    };
  }
}
