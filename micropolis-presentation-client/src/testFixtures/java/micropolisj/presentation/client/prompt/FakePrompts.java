package micropolisj.presentation.client.prompt;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.sample.SampleCity;
import org.jspecify.annotations.Nullable;

/**
 * Answers the questions of the game the way a test tells it to. The answers arrive at once, or when
 * the stage set with {@link #setAnswered} completes, as when the player takes their time.
 */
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

  /** Completes when the player answers; the answers are those set by then. */
  @Setter private CompletionStage<?> answered = CompletableFuture.completedStage(true);

  /** Runs while the dialog of an unexpected error is open, once. */
  @Setter private Runnable whileShown = () -> {};

  /** The file names filled in when the player was asked where to save. */
  private final List<String> proposed = new ArrayList<>();

  private final List<String> details = new ArrayList<>();
  private final List<String> shown = new ArrayList<>();
  private final List<String> errors = new ArrayList<>();
  private final List<String> information = new ArrayList<>();

  @Override
  public CompletionStage<SaveChoice> askSaveChanges() {
    shown.add("save?");
    return answered.thenApply(ignored -> saveChoice);
  }

  @Override
  public CompletionStage<Optional<File>> chooseCityToSave(String proposedFile) {
    proposed.add(proposedFile);
    return answered.thenApply(ignored -> fileToSave);
  }

  @Override
  public CompletionStage<Optional<File>> chooseCityToOpen() {
    return answered.thenApply(ignored -> fileToOpen);
  }

  @Override
  public CompletionStage<Optional<SampleCity>> chooseSampleCity() {
    return answered.thenApply(ignored -> sampleToOpen);
  }

  @Override
  public CompletionStage<Optional<File>> chooseAutosaveToOpen(Path directory) {
    return answered.thenApply(ignored -> autosaveToOpen);
  }

  @Override
  public CompletionStage<Boolean> confirmReplace(File existing) {
    shown.add("replace " + existing.getName() + "?");
    return answered.thenApply(ignored -> replaceConfirmed);
  }

  @Override
  public CompletionStage<@Nullable Void> showError(String message) {
    shown.add("error");
    errors.add(message);
    return answered.thenApply(ignored -> null);
  }

  @Override
  public CompletionStage<@Nullable Void> showInformation(String title, String text) {
    information.add(text);
    return answered.thenApply(ignored -> null);
  }

  @Override
  public CompletionStage<ErrorChoice> showUnexpectedError(String message, String stackTrace) {
    shown.add("unexpected " + message);
    details.add(stackTrace);
    Runnable meanwhile = whileShown;
    whileShown = () -> {};
    meanwhile.run();
    return answered.thenApply(ignored -> errorChoice);
  }

  @Override
  public CompletionStage<Boolean> confirmShutdown() {
    return answered.thenApply(ignored -> shutdownConfirmed);
  }
}
