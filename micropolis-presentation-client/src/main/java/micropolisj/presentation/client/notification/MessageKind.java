package micropolisj.presentation.client.notification;

import micropolisj.gameplay.event.MicropolisMessage;

/** The sort of a line of the message log, which a front end marks in a color of its own. */
public enum MessageKind {
  /** Advice of the city's people: what the city needs. */
  ADVICE,
  /** Something went wrong in the city: a warning. */
  ALERT,
  /** A disaster or an accident. */
  DISASTER,
  /** Something to celebrate. */
  MILESTONE;

  private static final String REPORT = "_REPORT";

  // reports of disasters are alerts even where the original shows no notification for them
  static MessageKind ofMessage(MicropolisMessage message) {
    NoticeKind kind = NotificationModel.kindOf(message);
    if (kind == NoticeKind.MILESTONE) {
      return MILESTONE;
    }
    if (kind == NoticeKind.DISASTER) {
      return DISASTER;
    }
    boolean alert = message.isUseNotificationPane() || message.name().endsWith(REPORT);
    return alert ? ALERT : ADVICE;
  }
}
