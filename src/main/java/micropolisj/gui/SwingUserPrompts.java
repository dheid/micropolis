package micropolisj.gui;

import static micropolisj.gui.MainWindow.EXTENSION;

import java.awt.Component;
import java.awt.Dimension;
import java.io.File;
import java.util.Optional;
import java.util.ResourceBundle;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Asks the player with dialogs on top of a window. */
final class SwingUserPrompts implements UserPrompts {
  private static final ResourceBundle STRINGS = MainWindow.strings;

  private final Component parent;

  SwingUserPrompts(Component parent) {
    this.parent = parent;
  }

  @Override
  public SaveChoice askSaveChanges() {
    int answer =
        JOptionPane.showConfirmDialog(
            parent,
            STRINGS.getString("main.save_query"),
            STRINGS.getString("PRODUCT"),
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.WARNING_MESSAGE);
    return switch (answer) {
      case JOptionPane.YES_OPTION -> SaveChoice.SAVE;
      case JOptionPane.CANCEL_OPTION -> SaveChoice.CANCEL;
      default -> SaveChoice.DISCARD;
    };
  }

  @Override
  public Optional<File> chooseCityToSave() {
    JFileChooser chooser = cityChooser();
    return chosen(chooser, chooser.showSaveDialog(parent));
  }

  @Override
  public Optional<File> chooseCityToOpen() {
    JFileChooser chooser = cityChooser();
    return chosen(chooser, chooser.showOpenDialog(parent));
  }

  @Override
  public boolean confirmReplace(File existing) {
    return new ReplaceCityPrompt(STRINGS).confirm(parent, existing);
  }

  @Override
  public void showError(Exception error) {
    JOptionPane.showMessageDialog(
        parent, error, STRINGS.getString("main.error_caption"), JOptionPane.ERROR_MESSAGE);
  }

  @Override
  public ErrorChoice showUnexpectedError(Throwable error) {
    int answer =
        JOptionPane.showOptionDialog(
            parent,
            error,
            STRINGS.getString("main.error_unexpected"),
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.ERROR_MESSAGE,
            null,
            new String[] {
              STRINGS.getString("main.error_show_stacktrace"),
              STRINGS.getString("main.error_close"),
              STRINGS.getString("main.error_shutdown")
            },
            STRINGS.getString("main.error_close"));
    return switch (answer) {
      case 0 -> ErrorChoice.SHOW_DETAILS;
      case 2 -> ErrorChoice.SHUT_DOWN;
      default -> ErrorChoice.CLOSE;
    };
  }

  @Override
  public void showErrorDetails(String stackTrace) {
    JTextPane text = new JTextPane();
    text.setEditable(false);
    text.setText(stackTrace);

    JScrollPane details = new JScrollPane(text);
    details.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
    details.setPreferredSize(new Dimension(480, 240));
    details.setMinimumSize(new Dimension(0, 0));
    JOptionPane.showMessageDialog(
        parent, details, STRINGS.getString("main.error_unexpected"), JOptionPane.ERROR_MESSAGE);
  }

  @Override
  public boolean confirmShutdown() {
    return JOptionPane.showConfirmDialog(
            parent,
            STRINGS.getString("error.shutdown_query"),
            STRINGS.getString("main.error_unexpected"),
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.WARNING_MESSAGE)
        == JOptionPane.OK_OPTION;
  }

  void showAbout(String version, Icon icon) {
    JComponent[] content = {new JLabel(version), new JLabel(STRINGS.getString("main.about_text"))};
    JOptionPane.showMessageDialog(
        parent, content, STRINGS.getString("main.about_caption"), JOptionPane.PLAIN_MESSAGE, icon);
  }

  private static JFileChooser cityChooser() {
    JFileChooser chooser = new JFileChooser();
    chooser.setFileFilter(new FileNameExtensionFilter(STRINGS.getString("cty_file"), EXTENSION));
    return chooser;
  }

  private static Optional<File> chosen(JFileChooser chooser, int answer) {
    return answer == JFileChooser.APPROVE_OPTION
        ? Optional.of(chooser.getSelectedFile())
        : Optional.empty();
  }
}
