package micropolisj.presentation.client.sidepanel;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SidePanelMessagesTest {
  private final SidePanelState state = new SidePanelState();

  @Test
  void foldsTheMessages() {
    state.toggleMessages();

    assertThat(state.view().messagesFolded()).isTrue();
  }

  @Test
  void unfoldsTheMessagesAgain() {
    state.toggleMessages();
    state.toggleMessages();

    assertThat(state.view().messagesFolded()).isFalse();
  }
}
