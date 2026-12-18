package micropolisj.presentation.window;

import static micropolisj.presentation.compose.file.CityFileDialogKt.chooseCityFile;

import java.awt.Component;
import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Supplier;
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

/** Asks the player with dialogs on top of a window. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ComposeUserPrompts implements UserPrompts {
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private static final PromptSpecs SPECS = new PromptSpecs(STRINGS);

  private final Component parent;
  private final PromptDialog dialog;
  private final Supplier<InterfaceTheme> theme;
  private final float zoom;

  @Override
  public SaveChoice askSaveChanges() {
    return PromptAnswers.saveChoice(dialog.ask(SPECS.saveChanges()));
  }

  @Override
  public Optional<File> chooseCityToSave() {
    return Optional.ofNullable(
        chooseCityFile(parent, "menu.game.save_as", /* saving= */ true, /* directory= */ null));
  }

  @Override
  public Optional<File> chooseCityToOpen() {
    return Optional.ofNullable(
        chooseCityFile(parent, "menu.game.load", /* saving= */ false, /* directory= */ null));
  }

  @Override
  public Optional<SampleCity> chooseSampleCity() {
    return SampleCityDialog.choose(parent, theme, zoom);
  }

  @Override
  public Optional<File> chooseAutosaveToOpen(Path directory) {
    return Optional.ofNullable(
        chooseCityFile(
            parent, "menu.game.restore_autosave", /* saving= */ false, directory.toFile()));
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
    dialog.ask(SPECS.information(title, text));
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
