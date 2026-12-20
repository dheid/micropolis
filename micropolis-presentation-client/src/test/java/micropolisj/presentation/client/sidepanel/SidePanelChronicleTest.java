package micropolisj.presentation.client.sidepanel;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SidePanelChronicleTest {

  private final SidePanelState state = new SidePanelState();

  @Test
  void showsTheChronicleAtFirst() {
    assertThat(state.view().chronicleFolded()).isFalse();
  }

  @Test
  void foldsTheChronicleAway() {
    state.toggleChronicle();

    assertThat(state.view().chronicleFolded()).isTrue();
  }
}
