package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Which parts of the window the player opens for the tutorial. */
class TutorialPanelReportTest {
  private final WatchedWindow evaluating = new WatchedWindow(PlayerAction.OPENED_EVALUATION);

  @Test
  void seesAPlayerWhoAsksForTheEvaluation() {
    evaluating.getViews().showEvaluation();

    assertThat(evaluating.hasSeenIt()).isTrue();
  }

  @Test
  void seesAPlayerWhoUnfoldsTheEvaluation() {
    evaluating.getViews().getSidePanel().toggleEvaluation();
    evaluating.getViews().getSidePanel().toggleEvaluation();

    assertThat(evaluating.hasSeenIt()).isTrue();
  }

  @Test
  void seesAPlayerWhoUnfoldsTheSidePanelWithTheEvaluation() {
    evaluating.getViews().getSide().toggle();
    evaluating.getViews().getSide().toggle();

    assertThat(evaluating.hasSeenIt()).isTrue();
  }

  @Test
  void takesFoldingTheEvaluationForNoOpening() {
    evaluating.getViews().getSidePanel().toggleEvaluation();

    assertThat(evaluating.hasSeenIt()).isFalse();
  }

  @Test
  void takesAnotherCardOfTheSidePanelForNoEvaluation() {
    evaluating.getViews().getSidePanel().toggleMessages();

    assertThat(evaluating.hasSeenIt()).isFalse();
  }
}
