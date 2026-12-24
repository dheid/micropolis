package micropolisj.presentation.client.sidepanel;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class SidePanelStateTest {
  private final SidePanelState state = new SidePanelState();

  @Test
  void startsWithBothPartsUnfolded() {
    assertThat(state.view())
        .isEqualTo(
            new SidePanelView(
                /* miniMapFolded= */ false,
                /* messagesFolded= */ false,
                /* evaluationFolded= */ false,
                /* goalsFolded= */ false,
                /* chronicleFolded= */ false,
                /* evaluationCalls= */ 0,
                /* miniMapCalls= */ 0));
  }

  @Test
  void foldsAndUnfoldsTheMiniMap() {
    state.toggleMiniMap();

    assertThat(state.view().miniMapFolded()).isTrue();
  }

  @Test
  void unfoldsTheMiniMapAgain() {
    state.toggleMiniMap();
    state.toggleMiniMap();

    assertThat(state.view().miniMapFolded()).isFalse();
  }

  @Test
  void foldsTheEvaluation() {
    state.toggleEvaluation();

    assertThat(state.view().evaluationFolded()).isTrue();
  }

  @Test
  void foldsTheGoals() {
    state.toggleGoals();

    assertThat(state.view().goalsFolded()).isTrue();
  }

  @Test
  void showEvaluationUnfoldsAFoldedEvaluation() {
    state.toggleEvaluation();
    state.showEvaluation();

    assertThat(state.view().evaluationFolded()).isFalse();
  }

  @Test
  void showEvaluationLeavesAnUnfoldedEvaluationAlone() {
    state.showEvaluation();

    assertThat(state.view().evaluationFolded()).isFalse();
  }

  @Test
  void tellsListenersAboutAChange() {
    AtomicInteger calls = new AtomicInteger();
    state.subscribe(calls::incrementAndGet);
    state.toggleMiniMap();

    assertThat(calls).hasValue(1);
  }

  @Test
  void stopsTellingAListenerThatUnsubscribed() {
    AtomicInteger calls = new AtomicInteger();
    state.subscribe(calls::incrementAndGet).run();
    state.toggleMiniMap();

    assertThat(calls).hasValue(0);
  }
}
