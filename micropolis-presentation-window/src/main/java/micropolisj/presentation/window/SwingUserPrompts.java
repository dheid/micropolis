package micropolisj.presentation.window;

import java.awt.Component;
import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import java.util.ResourceBundle;
import javax.swing.JOptionPane;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.prompt.ErrorChoice;
import micropolisj.presentation.client.prompt.SaveChoice;
import micropolisj.presentation.client.prompt.UserPrompts;
import micropolisj.presentation.client.sample.SampleCity;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.views.dialog.SampleCityDialog;
import micropolisj.presentation.views.prompt.CityChooser;
import micropolisj.presentation.views.prompt.ConfirmationPrompt;
import micropolisj.presentation.views.prompt.ErrorPrompt;
import micropolisj.presentation.views.prompt.SavePrompt;

/** Asks the player with dialogs on top of a window. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class SwingUserPrompts implements UserPrompts {
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;

  private final Component parent;

  @Override
  public SaveChoice askSaveChanges() {
    return new SavePrompt(STRINGS).ask(parent);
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
  public Optional<SampleCity> chooseSampleCity() {
    return SampleCityDialog.choose(parent);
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
    ErrorPrompt.plain(STRINGS, message).ask(parent);
  }

  @Override
  public void showInformation(String title, String text) {
    JOptionPane.showMessageDialog(parent, text, title, JOptionPane.INFORMATION_MESSAGE);
  }

  @Override
  public ErrorChoice showUnexpectedError(String message, String details) {
    return ErrorPrompt.unexpected(STRINGS, message, details).ask(parent);
  }

  @Override
  public boolean confirmShutdown() {
    return ConfirmationPrompt.shutdown(STRINGS).confirm(parent);
  }
}
