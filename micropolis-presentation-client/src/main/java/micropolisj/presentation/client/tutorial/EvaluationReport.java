package micropolisj.presentation.client.tutorial;

import micropolisj.presentation.client.layout.WindowViews;

/**
 * Listens to the side panel and reports the player who opens the evaluation: who unfolds it or the
 * panel with it, or asks for it where it is already shown, as with the demand gauge.
 */
final class EvaluationReport implements Runnable {
  private final Tutorial tutorial;
  private final WindowViews views;
  private boolean isShown;
  private int calls;

  EvaluationReport(Tutorial tutorial, WindowViews views) {
    this.tutorial = tutorial;
    this.views = views;
    isShown = views.shown().evaluation();
    calls = views.getSidePanel().view().evaluationCalls();
  }

  @Override
  public void run() {
    boolean wasShown = isShown;
    int callsBefore = calls;
    isShown = views.shown().evaluation();
    calls = views.getSidePanel().view().evaluationCalls();
    if ((isShown && !wasShown) || calls != callsBefore) {
      tutorial.playerDid(PlayerAction.OPENED_EVALUATION);
    }
  }
}
