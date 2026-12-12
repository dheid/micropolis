package micropolisj.gui;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Answers the questions of the game the way a test tells it to. */
class FakePrompts implements UserPrompts {
  SaveChoice saveChoice = SaveChoice.CANCEL;
  ErrorChoice errorChoice = ErrorChoice.CLOSE;
  Optional<File> fileToSave = Optional.empty();
  Optional<File> fileToOpen = Optional.empty();
  Optional<File> autosaveToOpen = Optional.empty();
  boolean shutdownConfirmed;
  boolean replaceConfirmed;
  final List<String> shown = new ArrayList<>();
  final List<String> errors = new ArrayList<>();

  @Override
  public SaveChoice askSaveChanges() {
    shown.add("save?");
    return saveChoice;
  }

  @Override
  public Optional<File> chooseCityToSave() {
    return fileToSave;
  }

  @Override
  public Optional<File> chooseCityToOpen() {
    return fileToOpen;
  }

  @Override
  public Optional<File> chooseAutosaveToOpen(Path directory) {
    return autosaveToOpen;
  }

  @Override
  public boolean confirmReplace(File existing) {
    shown.add("replace " + existing.getName() + "?");
    return replaceConfirmed;
  }

  @Override
  public void showError(String message) {
    shown.add("error");
    errors.add(message);
  }

  @Override
  public ErrorChoice showUnexpectedError(Throwable error) {
    shown.add("unexpected " + error.getMessage());
    return errorChoice;
  }

  @Override
  public void showErrorDetails(String stackTrace) {
    shown.add(stackTrace);
  }

  @Override
  public boolean confirmShutdown() {
    return shutdownConfirmed;
  }
}
