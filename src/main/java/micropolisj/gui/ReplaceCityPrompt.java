package micropolisj.gui;

import java.awt.Component;
import java.io.File;
import java.text.MessageFormat;
import java.util.ResourceBundle;
import javax.swing.JDialog;
import javax.swing.JOptionPane;

/** Asks whether an existing city file may be replaced. Cancel is the default. */
final class ReplaceCityPrompt {

  private final String title;
  private final String question;
  private final String replace;
  private final String cancel;

  ReplaceCityPrompt(ResourceBundle strings) {
    title = strings.getString("main.replace_title");
    question = strings.getString("main.replace_query");
    replace = strings.getString("main.replace");
    cancel = strings.getString("main.cancel");
  }

  boolean confirm(Component parent, File file) {
    JOptionPane pane = pane(file.getName());
    JDialog dialog = pane.createDialog(parent, title);
    dialog.setVisible(true);
    dialog.dispose();
    return isConfirmed(pane);
  }

  JOptionPane pane(String fileName) {
    return new JOptionPane(
        MessageFormat.format(question, fileName),
        JOptionPane.WARNING_MESSAGE,
        JOptionPane.DEFAULT_OPTION,
        null,
        new Object[] {replace, cancel},
        cancel);
  }

  boolean isConfirmed(JOptionPane pane) {
    return replace.equals(pane.getValue());
  }
}
