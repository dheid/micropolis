package micropolisj.presentation.window;

import java.awt.Component;
import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Supplier;
import javax.swing.JOptionPane;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.presentation.client.prompt.ErrorChoice;
import micropolisj.presentation.client.prompt.PromptAnswers;
import micropolisj.presentation.client.prompt.PromptDialog;
import micropolisj.presentation.client.prompt.PromptSpec;
import micropolisj.presentation.client.prompt.PromptSpecs;
import micropolisj.presentation.client.prompt.SaveChoice;
import micropolisj.presentation.client.prompt.UserPrompts;
import micropolisj.presentation.client.sample.SampleCity;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.views.prompt.CityChooser;

/** Asks the player with dialogs on top of a window. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class SwingUserPrompts implements UserPrompts {
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private static final PromptSpecs SPECS = new PromptSpecs(STRINGS);

  private final Component parent;
  private final PromptDialog dialog;
  private final Supplier<InterfaceTheme> theme;

  @Override
  public SaveChoice askSaveChanges() {
    return PromptAnswers.saveChoice(dialog.ask(SPECS.saveChanges()));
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
    return SampleCityDialog.choose(parent, theme);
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
    return PromptAnswers.isConfirmed(dialog.ask(SPECS.replaceCity(existing.getName())));
  }

  @Override
  public void showError(String message) {
    dialog.ask(SPECS.plainError(message));
  }

  @Override
  public void showInformation(String title, String text) {
    JOptionPane.showMessageDialog(parent, text, title, JOptionPane.INFORMATION_MESSAGE);
  }

  @Override
  public ErrorChoice showUnexpectedError(String message, String details) {
    PromptSpec spec = SPECS.unexpectedError(message, details);
    return PromptAnswers.errorChoice(spec, dialog.ask(spec));
  }

  @Override
  public boolean confirmShutdown() {
    return PromptAnswers.isConfirmed(dialog.ask(SPECS.shutdown()));
  }
}
