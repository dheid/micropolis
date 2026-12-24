package micropolisj.presentation.client.game;

import java.util.concurrent.CompletionStage;

/** The windows that the items of the Help menu open. */
public interface HelpWindows {
  void manual();

  CompletionStage<Boolean> tutorial(String lessonKey);

  void checkForUpdates();

  void reportProblem();

  void secrets();

  void about();
}
