package micropolisj.presentation.views.panel;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import micropolisj.subsystem.platform.Spacing;

/** The column beside the map: status, speed, mini map, messages and notifications. */
public final class Sidebar extends JPanel {
  private static final long serialVersionUID = 1L;

  public Sidebar(
      DemandButton demand,
      StatusPanel status,
      SpeedControls speed,
      MiniMapPanel miniMap,
      MessagesPane messagesPane,
      NotificationPane notifications) {
    super(new GridBagLayout());

    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 0;
    constraints.anchor = GridBagConstraints.LAST_LINE_START;
    constraints.insets = Spacing.insets(4, 4, 4, 4);
    constraints.weightx = 1.0;
    add(demand, constraints);

    constraints.gridx = 1;
    constraints.weightx = 0.0;
    constraints.fill = GridBagConstraints.BOTH;
    constraints.insets = Spacing.insets(4, 20, 4, 4);
    add(status, constraints);

    constraints.gridx = 0;
    constraints.gridy = 1;
    constraints.gridwidth = 2;
    constraints.anchor = GridBagConstraints.PAGE_START;
    constraints.insets = Spacing.insets(0, 0, 0, 0);
    add(speed, constraints);

    constraints.gridy = 2;
    add(miniMap, constraints);

    constraints.gridy = 3;
    constraints.weighty = 1.0;
    JScrollPane messages = new JScrollPane(messagesPane);
    messages.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
    messages.setPreferredSize(new Dimension(0, 0));
    messages.setMinimumSize(new Dimension(0, 0));
    add(messages, constraints);

    constraints.gridy = 4;
    constraints.weighty = 0.0;
    add(notifications, constraints);
  }
}
