package micropolisj.presentation.painter;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.stream.Stream;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.presentation.client.notification.NotificationView;
import micropolisj.subsystem.platform.Spacing;

/**
 * What a query tells about a place as plain text: the playtest shows what the notification pane of
 * the game says, not the map around the place.
 */
final class ZonePicture {
  private ZonePicture() {}

  static JComponent create(NotificationView notification) {
    JPanel picture = new JPanel(new BorderLayout());
    picture.setBorder(Spacing.border(8, 8, 8, 8));
    picture.add(new JLabel(notification.notice().title()), BorderLayout.PAGE_START);
    JPanel table = new JPanel(new GridLayout(0, 2, Spacing.length(8), Spacing.length(2)));
    table.setBorder(Spacing.border(8, 0, 0, 0));
    notification.rows().stream()
        .flatMap(row -> Stream.of(row.label(), row.value()))
        .forEach(text -> table.add(new JLabel(text)));
    picture.add(table, BorderLayout.CENTER);
    return picture;
  }
}
