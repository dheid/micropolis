package micropolisj.presentation.client.sidepanel;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SidePanelDividerTest {
  private static final int ROOM = 1000;

  private final SidePanelState state = new SidePanelState();

  @Test
  void givesTheMessagesTheirUsualHeight() {
    assertThat(state.messagesHeight(ROOM)).isEqualTo(SidePanelState.MESSAGES_HEIGHT);
  }

  @Test
  void dragsTheDividerBelowTheMessages() {
    state.moveDivider(50, ROOM);

    assertThat(state.messagesHeight(ROOM)).isEqualTo(SidePanelState.MESSAGES_HEIGHT + 50);
  }

  @Test
  void keepsTheMessagesAtTheirMinimumHeight() {
    state.moveDivider(-500, ROOM);

    assertThat(state.messagesHeight(ROOM)).isEqualTo(SidePanelState.MESSAGES_HEIGHT);
  }

  @Test
  void keepsTheDividerInsideThePanel() {
    state.moveDivider(5000, ROOM);

    assertThat(state.messagesHeight(ROOM)).isEqualTo(ROOM);
  }

  @Test
  void givesANotificationItsHeightLeavingRoomForTheEvaluation() {
    state.showNotification(true);

    assertThat(state.messagesHeight(ROOM)).isEqualTo(SidePanelState.NOTIFICATION_HEIGHT);
  }

  @Test
  void limitsANotificationToTheRoomLeftBesideTheEvaluation() {
    state.showNotification(true);

    assertThat(state.messagesHeight(300)).isEqualTo(300 - SidePanelState.EVALUATION_ROOM);
  }

  @Test
  void restoresTheDividerWhenTheNotificationCloses() {
    state.moveDivider(30, ROOM);
    state.showNotification(true);
    state.showNotification(false);

    assertThat(state.messagesHeight(ROOM)).isEqualTo(SidePanelState.MESSAGES_HEIGHT + 30);
  }

  @Test
  void ignoresTheDividerWhileANotificationIsShown() {
    state.showNotification(true);
    state.moveDivider(30, ROOM);
    state.showNotification(false);

    assertThat(state.messagesHeight(ROOM)).isEqualTo(SidePanelState.MESSAGES_HEIGHT);
  }
}
