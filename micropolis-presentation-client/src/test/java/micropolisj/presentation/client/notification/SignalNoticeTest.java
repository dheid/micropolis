package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** What a musical signal tells is told by a text too, because nothing is told by sound alone. */
class SignalNoticeTest {
  @ParameterizedTest
  @EnumSource(
      mode = EnumSource.Mode.MATCH_ANY,
      names = {"POP_.*_REACHED", "SCENARIO_WON", "SCENARIO_LOST"})
  void opensANotice(MicropolisMessage message) {
    assertThat(NotificationModel.opensNotice(message, rule -> true)).isTrue();
  }

  @ParameterizedTest
  @EnumSource(
      mode = EnumSource.Mode.MATCH_ANY,
      names = {"POP_.*_REACHED", "SCENARIO_WON", "SCENARIO_LOST"})
  void saysInItsTitleWhatHappened(MicropolisMessage message) {
    assertThat(NotificationModel.ofMessage(message, /* place= */ null).title()).isNotBlank();
  }
}
