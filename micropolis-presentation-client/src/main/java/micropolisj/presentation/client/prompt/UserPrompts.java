package micropolisj.presentation.client.prompt;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import micropolisj.presentation.client.sample.SampleCity;
import org.jspecify.annotations.Nullable;

/**
 * The questions and messages that need the player, so that tests can answer them. Each returns at
 * once and completes when the player has answered or closed the message, on the UI thread.
 */
public interface UserPrompts {
  CompletionStage<SaveChoice> askSaveChanges();

  /**
   * Asks where to save the city.
   *
   * @param proposedFile the file name filled in, which the player may change; empty for none
   */
  CompletionStage<Optional<File>> chooseCityToSave(String proposedFile);

  CompletionStage<Optional<File>> chooseCityToOpen();

  CompletionStage<Optional<SampleCity>> chooseSampleCity();

  CompletionStage<Optional<File>> chooseAutosaveToOpen(Path directory);

  CompletionStage<Boolean> confirmReplace(File existing);

  CompletionStage<@Nullable Void> showError(String message);

  CompletionStage<@Nullable Void> showInformation(String title, String text);

  /** Tells the player about an unexpected error in their language and asks what to do now. */
  CompletionStage<ErrorChoice> showUnexpectedError(String message, String details);

  CompletionStage<Boolean> confirmShutdown();
}
