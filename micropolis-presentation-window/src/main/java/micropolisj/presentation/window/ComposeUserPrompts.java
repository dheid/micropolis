package micropolisj.presentation.window;

import static micropolisj.presentation.compose.file.CityFileDialogKt.chooseCityFile;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.CompletionStage;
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
import micropolisj.presentation.compose.SampleCityDialogKt;
import micropolisj.presentation.compose.dialog.DialogHost;
import org.jspecify.annotations.Nullable;

/** Asks the player with the dialogs of the game. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ComposeUserPrompts implements UserPrompts {
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private static final PromptSpecs SPECS = new PromptSpecs(STRINGS);

  private final DialogHost host;
  private final PromptDialog dialog;
  private final Supplier<InterfaceTheme> theme;
  private final float zoom;

  @Override
  public CompletionStage<SaveChoice> askSaveChanges() {
    return dialog.ask(SPECS.saveChanges()).thenApply(PromptAnswers::saveChoice);
  }

  @Override
  public CompletionStage<Optional<File>> chooseCityToSave(String proposedFile) {
    return chooseCityFile(
            "menu.game.save_as", /* saving= */ true, /* directory= */ null, proposedFile)
        .thenApply(Optional::ofNullable);
  }

  @Override
  public CompletionStage<Optional<File>> chooseCityToOpen() {
    return chooseCityFile(
            "menu.game.load", /* saving= */ false, /* directory= */ null, /* proposed= */ null)
        .thenApply(Optional::ofNullable);
  }

  @Override
  public CompletionStage<Optional<SampleCity>> chooseSampleCity() {
    return SampleCityDialogKt.chooseSampleCity(host, theme.get(), zoom)
        .thenApply(Optional::ofNullable);
  }

  @Override
  public CompletionStage<Optional<File>> chooseAutosaveToOpen(Path directory) {
    return chooseCityFile(
            "menu.game.restore_autosave",
            /* saving= */ false,
            directory.toFile(),
            /* proposed= */ null)
        .thenApply(Optional::ofNullable);
  }

  @Override
  public CompletionStage<Boolean> confirmReplace(File existing) {
    return dialog.ask(SPECS.replaceCity(existing.getName())).thenApply(PromptAnswers::isConfirmed);
  }

  @Override
  public CompletionStage<@Nullable Void> showError(String message) {
    PromptSpec spec = SPECS.plainError(message);
    return dialog.ask(spec).thenApply(button -> null);
  }

  @Override
  public CompletionStage<@Nullable Void> showInformation(String title, String text) {
    PromptSpec spec = SPECS.information(title, text);
    return dialog.ask(spec).thenApply(button -> null);
  }

  @Override
  public CompletionStage<ErrorChoice> showUnexpectedError(String message, String details) {
    PromptSpec spec = SPECS.unexpectedError(message, details);
    return dialog.ask(spec).thenApply(button -> PromptAnswers.errorChoice(spec, button));
  }

  @Override
  public CompletionStage<Boolean> confirmShutdown() {
    return dialog.ask(SPECS.shutdown()).thenApply(PromptAnswers::isConfirmed);
  }
}
