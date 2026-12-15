package micropolisj.presentation.client.prompt;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import micropolisj.presentation.client.sample.SampleCity;

/** The questions and messages that need the player, so that tests can answer them. */
public interface UserPrompts {

  SaveChoice askSaveChanges();

  Optional<File> chooseCityToSave();

  Optional<File> chooseCityToOpen();

  Optional<SampleCity> chooseSampleCity();

  Optional<File> chooseAutosaveToOpen(Path directory);

  boolean confirmReplace(File existing);

  void showError(String message);

  void showInformation(String title, String text);

  /** Tells the player about an unexpected error in their language and asks what to do now. */
  ErrorChoice showUnexpectedError(String message, String details);

  boolean confirmShutdown();
}
