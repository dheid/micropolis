package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import micropolisj.subsystem.platform.Spacing;

/**
 * The panel right of the map: the mini map on top, below it the messages and the evaluation, and
 * the notice of an event at the bottom. The mini map and the evaluation fold away.
 */
public final class SidePanel extends JPanel {
  private static final long serialVersionUID = 1L;

  /** Wide enough for the statistics, narrow enough to leave most of the window to the map. */
  private static final int WIDTH = 260;

  private static final String HEADING = "h4";

  /** Room for about five messages, which the evaluation leaves when it unfolds. */
  private static final int MESSAGES_HEIGHT = 120;

  private final FoldingPane evaluationFold;
  private final FoldingPane miniMapFold;

  public SidePanel(
      MiniMapPanel miniMap,
      MessagesPane messages,
      EvaluationPane evaluation,
      NotificationPane notification) {
    super(new BorderLayout());
    miniMap.preferWidth(WIDTH);
    // scroll, so that nothing is cut off with a large interface
    evaluationFold =
        FoldingPane.below(
            titled("side.messages", roomFor(scrolling(messages))),
            titled("side.evaluation", scrolling(evaluation)),
            "side.evaluation");
    miniMapFold = FoldingPane.above(miniMap, evaluationFold, "side.mini_map");
    add(miniMapFold, BorderLayout.CENTER);
    add(notification, BorderLayout.PAGE_END);
  }

  /** Unfolds the evaluation, if it is folded. */
  public void showEvaluation() {
    evaluationFold.unfold();
  }

  private static JPanel titled(String key, JComponent content) {
    JLabel heading = new JLabel(STRINGS.getString(key));
    heading.putClientProperty(FlatClientProperties.STYLE_CLASS, HEADING);
    heading.setBorder(Spacing.border(4, 6, 4, 6));
    JPanel section = new JPanel(new BorderLayout());
    section.add(heading, BorderLayout.PAGE_START);
    section.add(content, BorderLayout.CENTER);
    return section;
  }

  private static JScrollPane roomFor(JScrollPane messages) {
    messages.setMinimumSize(Spacing.size(0, MESSAGES_HEIGHT));
    return messages;
  }

  /** Scrolls the content without a frame of its own, as the panel frames it already. */
  private static JScrollPane scrolling(JComponent content) {
    JScrollPane scroll = new JScrollPane(content);
    scroll.setBorder(Spacing.border(0, 0, 0, 0));
    return scroll;
  }

  @Override
  public Dimension getPreferredSize() {
    return new Dimension(miniMap().width, super.getPreferredSize().height);
  }

  private Dimension miniMap() {
    return miniMapFold.getTopComponent().getPreferredSize();
  }
}
