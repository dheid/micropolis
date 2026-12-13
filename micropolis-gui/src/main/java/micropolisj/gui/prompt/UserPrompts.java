package micropolisj.gui.prompt;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;

/** The questions and messages that need the player, so that tests can answer them. */
public interface UserPrompts {

  SaveChoice askSaveChanges();

  Optional<File> chooseCityToSave();

  Optional<File> chooseCityToOpen();

  Optional<File> chooseAutosaveToOpen(Path directory);

  boolean confirmReplace(File existing);

  void showError(String message);

  /** Tells the player about an unexpected error in their language and asks what to do now. */
  ErrorChoice showUnexpectedError(String message);

  void showErrorDetails(String stackTrace);

  boolean confirmShutdown();
}
