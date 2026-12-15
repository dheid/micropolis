package micropolisj.presentation.views.prompt;

import java.awt.Component;
import java.text.MessageFormat;
import java.util.ResourceBundle;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import micropolisj.gameplay.Disaster;

/** Asks before something is destroyed. The button names the action and Cancel is the default. */
public final class ConfirmationPrompt {

  private final String title;
  private final String question;
  private final String action;
  private final String cancel;

  private ConfirmationPrompt(ResourceBundle strings, String title, String question, String action) {
    this.title = title;
    this.question = question;
    this.action = action;
    cancel = strings.getString("main.cancel");
  }

  public static ConfirmationPrompt replaceCity(ResourceBundle strings, String fileName) {
    return new ConfirmationPrompt(
        strings,
        strings.getString("main.replace_title"),
        MessageFormat.format(strings.getString("main.replace_query"), fileName),
        strings.getString("main.replace"));
  }

  public static ConfirmationPrompt disaster(ResourceBundle strings, Disaster disaster) {
    return new ConfirmationPrompt(
        strings,
        strings.getString("menu.disasters." + disaster.name()),
        strings.getString("disaster." + disaster.name() + ".query"),
        strings.getString("disaster." + disaster.name() + ".start"));
  }

  public static ConfirmationPrompt demolition(ResourceBundle strings) {
    return new ConfirmationPrompt(
        strings,
        strings.getString("demolish.title"),
        strings.getString("demolish.query"),
        strings.getString("demolish.confirm"));
  }

  public static ConfirmationPrompt shutdown(ResourceBundle strings) {
    return new ConfirmationPrompt(
        strings,
        strings.getString("main.error_unexpected"),
        strings.getString("error.shutdown_query"),
        strings.getString("main.error_shutdown"));
  }

  public boolean confirm(Component parent) {
    JOptionPane pane = pane();
    JDialog dialog = pane.createDialog(parent, title);
    dialog.setVisible(true);
    dialog.dispose();
    return isConfirmed(pane);
  }

  JOptionPane pane() {
    return new JOptionPane(
        question,
        JOptionPane.WARNING_MESSAGE,
        JOptionPane.DEFAULT_OPTION,
        null,
        new Object[] {action, cancel},
        cancel);
  }

  boolean isConfirmed(JOptionPane pane) {
    return action.equals(pane.getValue());
  }
}
