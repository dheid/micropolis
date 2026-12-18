package micropolisj.presentation.client.sidepanel;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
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

  @Test
  void aNotificationOpensTheFoldedMessages() {
    state.toggleMessages();
    state.showNotification(true);

    assertThat(state.view().messagesFolded()).isFalse();
  }

  @Test
  void aFurtherNotificationOpensTheMessagesFoldedMeanwhile() {
    state.showNotification(true);
    state.toggleMessages();
    state.showNotification(true);

    assertThat(state.view().messagesFolded()).isFalse();
  }

  @Test
  void tellsListenersWhenAFurtherNotificationOpensTheMessages() {
    AtomicInteger calls = new AtomicInteger();
    state.showNotification(true);
    state.toggleMessages();
    state.subscribe(calls::incrementAndGet);
    state.showNotification(true);

    assertThat(calls).hasValue(1);
  }

  @Test
  void closingANotificationKeepsTheMessagesFolded() {
    state.toggleMessages();
    state.showNotification(false);

    assertThat(state.view().messagesFolded()).isTrue();
  }
}
