package micropolisj.gui;

import java.awt.Component;
import java.awt.Dimension;
import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import java.util.ResourceBundle;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.ScrollPaneConstants;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gui.platform.Spacing;
import micropolisj.gui.prompt.CityChooser;
import micropolisj.gui.prompt.ConfirmationPrompt;
import micropolisj.gui.prompt.ErrorChoice;
import micropolisj.gui.prompt.SaveChoice;
import micropolisj.gui.prompt.UserPrompts;
import micropolisj.gui.text.GuiStrings;

/** Asks the player with dialogs on top of a window. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class SwingUserPrompts implements UserPrompts {
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;

  private final Component parent;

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
    return CityChooser.choose(chooser -> chooser.showSaveDialog(parent));
  }

  @Override
  public Optional<File> chooseCityToOpen() {
    return CityChooser.choose(chooser -> chooser.showOpenDialog(parent));
  }

  @Override
  public Optional<File> chooseAutosaveToOpen(Path directory) {
    return CityChooser.choose(chooser -> {
      chooser.setCurrentDirectory(directory.toFile());
      return chooser.showOpenDialog(parent);
    });
  }

  @Override
  public boolean confirmReplace(File existing) {
    return ConfirmationPrompt.replaceCity(STRINGS, existing.getName()).confirm(parent);
  }

  @Override
  public void showError(String message) {
    JOptionPane.showMessageDialog(
        parent, message, STRINGS.getString("main.error_caption"), JOptionPane.ERROR_MESSAGE);
  }

  @Override
  public ErrorChoice showUnexpectedError(String message) {
    int answer =
        JOptionPane.showOptionDialog(
            parent,
            message,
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
    details.setPreferredSize(Spacing.size(480, 240));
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
}
