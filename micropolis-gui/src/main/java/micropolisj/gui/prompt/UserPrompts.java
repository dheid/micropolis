package micropolisj.gui.prompt;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;

/** The questions and messages that need the player, so that tests can answer them. */
public interface UserPrompts {

  enum SaveChoice {
    SAVE,
    DISCARD,
    CANCEL
  }

  enum ErrorChoice {
    SHOW_DETAILS,
    CLOSE,
    SHUT_DOWN
  }

  SaveChoice askSaveChanges();

  Optional<File> chooseCityToSave();

  Optional<File> chooseCityToOpen();

  Optional<File> chooseAutosaveToOpen(Path directory);

  boolean confirmReplace(File existing);

  void showError(String message);

  ErrorChoice showUnexpectedError(Throwable error);

  void showErrorDetails(String stackTrace);

  boolean confirmShutdown();
}
