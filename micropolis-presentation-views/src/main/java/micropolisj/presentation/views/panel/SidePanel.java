package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Insets;
import java.util.function.IntSupplier;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.subsystem.platform.Spacing;

/**
 * The panel right of the map: the mini map on top, below it the messages and the evaluation, and
 * the notification of an event at the bottom, which the caller draws. The mini map and the
 * evaluation fold away.
 */
public final class SidePanel extends JPanel {
  private static final long serialVersionUID = 1L;

  /** Wide enough for the statistics, narrow enough to leave most of the window to the map. */
  private static final int WIDTH = 260;

  private static final String HEADING_STYLE = "h4";

  /** Room for about five messages, which the evaluation leaves when it unfolds. */
  private static final int MESSAGES_HEIGHT = 120;

  /**
   * Room for the heading, the map around the place and a few lines of text; the notification
   * scrolls if it needs more.
   */
  private static final int NOTIFICATION_HEIGHT = 360;

  /** Room for the heading and a few lines of the evaluation beside a notification. */
  private static final int EVALUATION_ROOM = 80;

  private final FoldingPane evaluationFold;
  private final JPanel messagesSection;
  private final JPanel messageArea = new JPanel(new BorderLayout());
  private final JComponent messageList;

  /** Where the divider below the messages was before a notification took their place. */
  private int messagesPlace;

  /** The width of the mini map without its caption, framed. */
  private final transient IntSupplier mapWidth;

  public SidePanel(
      MiniMapPanel miniMap,
      JComponent messages,
      EvaluationPane evaluation,
      JComponent notification,
      NotificationBoard board) {
    super(new BorderLayout());
    miniMap.preferWidth(WIDTH);
    // the messages scroll themselves, so that nothing is cut off with a large interface
    messageList = roomFor(messages);
    // the notification details a message, so it takes the place of the messages while shown
    messageArea.add(notification, BorderLayout.CENTER);
    messageArea.add(messageList, BorderLayout.CENTER);
    messagesSection = titled("side.messages", messageArea);
    evaluationFold =
        FoldingPane.below(
            messagesSection,
            titledBelowLine("side.evaluation", scrolling(evaluation)),
            "side.evaluation");
    mapWidth =
        () -> {
          Insets frame = miniMap.getInsets();
          return miniMap.getView().getPreferredSize().width + frame.left + frame.right;
        };
    add(FoldingPane.above(miniMap, evaluationFold, "side.mini_map"), BorderLayout.CENTER);
    notification.setPreferredSize(Spacing.size(WIDTH, NOTIFICATION_HEIGHT));
    board.subscribe(() -> showNotificationOrMessages(notification, board.isShown()));
  }

  private void showNotificationOrMessages(JComponent notification, boolean shown) {
    boolean wasShown = !messageList.isVisible();
    messageList.setVisible(!shown);
    messageArea.add(shown ? notification : messageList, BorderLayout.CENTER);
    messageArea.revalidate();
    if (shown && !wasShown) {
      messagesPlace = evaluationFold.getDividerLocation();
    }
    if (shown) {
      evaluationFold.setDividerLocation(roomForNotification());
    } else if (wasShown) {
      evaluationFold.setDividerLocation(messagesPlace);
    }
  }

  /** As much as the notification needs, while the evaluation keeps a few lines. */
  private int roomForNotification() {
    int room =
        evaluationFold.getHeight()
            - evaluationFold.getDividerSize()
            - Spacing.length(EVALUATION_ROOM);
    return Math.max(messagesPlace, Math.min(messagesSection.getPreferredSize().height, room));
  }

  /** Unfolds the evaluation, if it is folded. */
  public void showEvaluation() {
    evaluationFold.unfold();
  }

  private static JPanel titled(String key, JComponent content) {
    return section(heading(key), content);
  }

  /** A section set off from the one above by a line, which the divider alone hardly shows. */
  private static JPanel titledBelowLine(String key, JComponent content) {
    JPanel top = new JPanel(new BorderLayout());
    top.add(new JSeparator(), BorderLayout.PAGE_START);
    top.add(heading(key), BorderLayout.CENTER);
    return section(top, content);
  }

  private static JLabel heading(String key) {
    JLabel heading = new JLabel(STRINGS.getString(key));
    heading.putClientProperty(FlatClientProperties.STYLE_CLASS, HEADING_STYLE);
    heading.setBorder(Spacing.border(4, 6, 4, 6));
    return heading;
  }

  private static JPanel section(JComponent top, JComponent content) {
    JPanel section = new JPanel(new BorderLayout());
    section.add(top, BorderLayout.PAGE_START);
    section.add(content, BorderLayout.CENTER);
    return section;
  }

  private static JComponent roomFor(JComponent messages) {
    messages.setPreferredSize(Spacing.size(WIDTH, MESSAGES_HEIGHT));
    messages.setMinimumSize(Spacing.size(0, MESSAGES_HEIGHT));
    return messages;
  }

  /** Scrolls the content without a frame of its own, as the panel frames it already. */
  private static JScrollPane scrolling(JComponent content) {
    JScrollPane scroll = new JScrollPane(content);
    scroll.setBorder(Spacing.border(0, 0, 0, 0));
    return scroll;
  }

  /** As wide as the map, whatever the caption above it needs, so that the map keeps its room. */
  @Override
  public Dimension getPreferredSize() {
    return new Dimension(mapWidth.getAsInt(), super.getPreferredSize().height);
  }
}
