package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import micropolisj.subsystem.platform.Spacing;

/**
 * The panel right of the map: the mini map on top, below it the messages, the evaluation and the
 * graphs as tabs, and the notice of an event at the bottom.
 */
public final class SidePanel extends JPanel {
  private static final long serialVersionUID = 1L;

  /** Wide enough for the statistics, narrow enough to leave most of the window to the map. */
  private static final int WIDTH = 260;

  /**
   * Narrower sides of the tabs than the look and feel gives them (12 pixels), so that the three
   * tabs fit into one row in most languages, and rows that stay in place where they need two: by
   * default the row of the chosen tab changes places with the other. FlatLaf enlarges the sides
   * with the interface.
   */
  private static final String STEADY_TABS = "tabInsets: 4,6,4,6; rotateTabRuns: false";

  private final JTabbedPane tabs = new JTabbedPane();
  private final JComponent evaluationTab;
  private final JComponent graphsTab;

  public SidePanel(
      MiniMapPanel miniMap,
      MessagesPane messages,
      EvaluationPane evaluation,
      GraphsPane graphs,
      NotificationPane notification) {
    super(new BorderLayout());
    miniMap.preferWidth(WIDTH);
    add(miniMap, BorderLayout.PAGE_START);
    addTab("side.messages", scrolling(messages));
    // scrolls, so that nothing is cut off with a large interface
    evaluationTab = addTab("side.evaluation", scrolling(evaluation));
    graphsTab = addTab("side.graphs", graphs);
    tabs.putClientProperty(FlatClientProperties.STYLE, STEADY_TABS);
    tabs.putClientProperty(
        FlatClientProperties.TABBED_PANE_TAB_AREA_ALIGNMENT,
        FlatClientProperties.TABBED_PANE_ALIGN_FILL);
    add(tabs, BorderLayout.CENTER);
    add(notification, BorderLayout.PAGE_END);
  }

  public void showEvaluation() {
    tabs.setSelectedComponent(evaluationTab);
  }

  public void showGraphs() {
    tabs.setSelectedComponent(graphsTab);
  }

  /** Scrolls the content without a frame of its own, as the tabs frame it already. */
  private static JScrollPane scrolling(JComponent content) {
    JScrollPane scroll = new JScrollPane(content);
    scroll.setBorder(Spacing.border(0, 0, 0, 0));
    return scroll;
  }

  private JComponent addTab(String key, JComponent content) {
    tabs.addTab(STRINGS.getString(key), null, content, STRINGS.getString(key + ".tip"));
    return content;
  }

  @Override
  public Dimension getPreferredSize() {
    return new Dimension(miniMap().width, super.getPreferredSize().height);
  }

  private Dimension miniMap() {
    return getComponent(0).getPreferredSize();
  }
}
