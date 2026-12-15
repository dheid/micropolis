package micropolisj.presentation.views.prompt;

import java.awt.Component;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.ResourceBundle;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.subsystem.platform.Spacing;

/**
 * A dialog whose buttons name their action. The primary button comes last and is the default; the
 * first of several is set apart from the others, because it cancels, leaves or destroys.
 */
@Getter(AccessLevel.PACKAGE)
final class ButtonDialog {

  private static final int SET_APART = 32;
  private static final int RELATED = 8;

  private final JOptionPane pane;
  private final List<JButton> buttons;
  private final JButton primary;

  /**
   * @param keys the strings of the buttons from left to right; a sibling key ending in {@code .key}
   *     names the mnemonic
   */
  ButtonDialog(Object message, int messageType, ResourceBundle strings, String... keys) {
    pane = new JOptionPane(message, messageType);
    buttons = List.of(keys).stream().map(key -> button(strings, key)).toList();
    primary = buttons.get(buttons.size() - 1);
    pane.setOptions(new Object[] {row()});
  }

  private JButton button(ResourceBundle strings, String key) {
    JButton button = new JButton(strings.getString(key));
    if (strings.containsKey(key + ".key")) {
      button.setMnemonic(strings.getString(key + ".key").charAt(0));
    }
    button.addActionListener(evt -> pane.setValue(button.getText()));
    return button;
  }

  private JPanel row() {
    JPanel row = new JPanel();
    row.setLayout(new BoxLayout(row, BoxLayout.LINE_AXIS));
    for (int i = 0; i < buttons.size(); i++) {
      if (i > 0) {
        row.add(Box.createRigidArea(Spacing.size(i == 1 ? SET_APART : RELATED, 0)));
      }
      row.add(buttons.get(i));
    }
    return row;
  }

  /** Whether the player closed the dialog with the button of this label. */
  boolean isAnswer(String label) {
    return label.equals(pane.getValue());
  }

  /** Shows the dialog and waits until the player has answered or closed it. */
  void show(Component parent, String title) {
    JDialog dialog = pane.createDialog(parent, title);
    dialog.getRootPane().setDefaultButton(primary);
    dialog.addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowOpened(WindowEvent event) {
            primary.requestFocusInWindow();
          }
        });
    dialog.setVisible(true);
    dialog.dispose();
  }
}
