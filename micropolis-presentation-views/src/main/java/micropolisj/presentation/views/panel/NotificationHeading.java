package micropolisj.presentation.views.panel;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.JLabel;
import micropolisj.gameplay.event.MicropolisMessage;

/** The colors of the heading of a notification, which tell praise from alarm and from a query. */
final class NotificationHeading {
  private NotificationHeading() {}

  static void colorFor(JLabel heading, MicropolisMessage message) {
    color(heading, kindOf(message));
  }

  static void colorForQuery(JLabel heading) {
    color(heading, "query");
  }

  private static String kindOf(MicropolisMessage message) {
    if (message.isPraise()) {
      return "milestone";
    }
    return switch (message) {
      case POP_2K_REACHED,
          POP_10K_REACHED,
          POP_50K_REACHED,
          POP_100K_REACHED,
          POP_500K_REACHED,
          SCENARIO_WON ->
          "milestone";
      default -> "alert";
    };
  }

  // a style is applied again when the theme changes, a color set directly would stay
  private static void color(JLabel heading, String kind) {
    heading.putClientProperty(
        FlatClientProperties.STYLE,
        "foreground: $Micropolis.notification.foreground;"
            + " background: $Micropolis.notification."
            + kind
            + ".background");
  }
}
