package micropolisj.presentation.client.game;

import java.util.concurrent.CompletionStage;

/** The windows that menu items open or close. */
public interface MenuWindows {
  void newCity();

  void settings();

  void rules();

  void about();

  void budget();

  void checkForUpdates();

  void manual();

  CompletionStage<Boolean> tutorial(String lessonKey);

  void reportProblem();

  void secrets();

  void exit();
}
