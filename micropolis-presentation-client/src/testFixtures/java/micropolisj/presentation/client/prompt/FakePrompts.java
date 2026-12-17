package micropolisj.presentation.client.prompt;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.sample.SampleCity;

/** Answers the questions of the game the way a test tells it to. */
@Getter
public class FakePrompts implements UserPrompts {
  @Setter private SaveChoice saveChoice = SaveChoice.CANCEL;
  @Setter private ErrorChoice errorChoice = ErrorChoice.CLOSE;
  @Setter private Optional<File> fileToSave = Optional.empty();
  @Setter private Optional<File> fileToOpen = Optional.empty();
  @Setter private Optional<SampleCity> sampleToOpen = Optional.empty();
  @Setter private Optional<File> autosaveToOpen = Optional.empty();
  @Setter private boolean shutdownConfirmed;
  @Setter private boolean replaceConfirmed;

  /** Runs while the dialog of an unexpected error is open, once. */
  @Setter private Runnable whileShown = () -> {};

  private final List<String> details = new ArrayList<>();
  private final List<String> shown = new ArrayList<>();
  private final List<String> errors = new ArrayList<>();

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
  public Optional<SampleCity> chooseSampleCity() {
    return sampleToOpen;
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
  public void showInformation(String title, String text) {
    // nothing to remember
  }

  @Override
  public ErrorChoice showUnexpectedError(String message, String stackTrace) {
    shown.add("unexpected " + message);
    details.add(stackTrace);
    Runnable meanwhile = whileShown;
    whileShown = () -> {};
    meanwhile.run();
    return errorChoice;
  }

  @Override
  public boolean confirmShutdown() {
    return shutdownConfirmed;
  }
}
