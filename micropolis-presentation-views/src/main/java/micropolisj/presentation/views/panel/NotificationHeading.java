package micropolisj.presentation.views.panel;

import com.formdev.flatlaf.FlatClientProperties;
import java.util.Locale;
import javax.swing.JLabel;
import micropolisj.presentation.client.notification.NoticeKind;

/** The colors of the heading of a notification, which tell praise from alarm and from a query. */
final class NotificationHeading {
  private NotificationHeading() {}

  static void colorFor(JLabel heading, NoticeKind kind) {
    color(heading, kind.name().toLowerCase(Locale.ROOT));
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
