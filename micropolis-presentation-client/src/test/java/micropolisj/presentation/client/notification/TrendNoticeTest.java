package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The warnings that crime or pollution is rising open a notice with a text (#1290). */
class TrendNoticeTest {

  @ParameterizedTest
  @EnumSource(
      value = MicropolisMessage.class,
      names = {"CRIME_RISING", "POLLUTION_RISING"})
  void opensAnAlertWithATextThatSaysWhatToDo(MicropolisMessage message) {
    Notice notice = NotificationModel.ofMessage(message, null);

    assertThat(notice.detail()).isNotBlank();
  }
}
