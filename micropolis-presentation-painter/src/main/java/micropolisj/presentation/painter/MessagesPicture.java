package micropolisj.presentation.painter;

import java.awt.GridLayout;
import java.text.MessageFormat;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.presentation.client.notification.MessageLine;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.text.GuiStrings;

/** What the messages of the side panel say, one label per line, for the playtest pictures. */
final class MessagesPicture {
  /** A message that was added only once shows no count. */
  private static final int ONCE = 1;

  private MessagesPicture() {}

  static JPanel create(MessageLog log) {
    JPanel picture = new JPanel(new GridLayout(0, 1));
    log.lines().stream().map(MessagesPicture::text).forEach(text -> picture.add(new JLabel(text)));
    return picture;
  }

  private static String text(MessageLine line) {
    if (line.count() == ONCE) {
      return line.text();
    }
    return MessageFormat.format(
        GuiStrings.STRINGS.getString("messages.repeated"), line.text(), line.count());
  }
}
