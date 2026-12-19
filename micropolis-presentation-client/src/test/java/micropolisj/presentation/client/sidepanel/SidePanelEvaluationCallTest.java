package micropolisj.presentation.client.sidepanel;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** Asking for an evaluation that is open already still points the panel at it. */
class SidePanelEvaluationCallTest {
  private final SidePanelState state = new SidePanelState();

  @Test
  void countsEveryCallForTheEvaluation() {
    state.showEvaluation();
    state.showEvaluation();

    assertThat(state.view().evaluationCalls()).isEqualTo(2);
  }

  @Test
  void tellsItsViewsWhenTheOpenEvaluationIsCalledFor() {
    AtomicInteger changes = new AtomicInteger();
    state.subscribe(changes::incrementAndGet);

    state.showEvaluation();

    assertThat(changes).hasValue(1);
  }
}
