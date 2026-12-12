package micropolisj.gui;

import java.io.File;
import java.util.Optional;

/** The questions and messages that need the player, so that tests can answer them. */
interface UserPrompts {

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

  boolean confirmReplace(File existing);

  void showError(Exception error);

  ErrorChoice showUnexpectedError(Throwable error);

  void showErrorDetails(String stackTrace);

  boolean confirmShutdown();
}
