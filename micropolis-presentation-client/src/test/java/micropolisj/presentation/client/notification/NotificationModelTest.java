package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NotificationModelTest {
  private static final CityLocation PLACE = new CityLocation(3, 4);

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void opensNoNoticeForAdvice() {
    assertThat(NotificationModel.opensNotice(MicropolisMessage.NEED_ROADS, rule -> true)).isFalse();
  }

  @Test
  void titlesTheNoticeWithTheTitleOfTheMessage() {
    Notice notice = NotificationModel.ofMessage(MicropolisMessage.HIGH_CRIME, PLACE);

    assertThat(notice.title()).isEqualTo("Crime Alert!");
  }

  @Test
  void fillsTheNoticeWithTheDetailOfTheMessage() {
    Notice notice = NotificationModel.ofMessage(MicropolisMessage.HIGH_CRIME, PLACE);

    assertThat(notice.detail()).doesNotContain("<");
  }

  @Test
  void turnsALineBreakOfTheDetailIntoANewline() {
    Notice notice = NotificationModel.ofMessage(MicropolisMessage.MONSTER_REPORT, PLACE);

    assertThat(notice.detail()).contains("goes.\nAll you");
  }

  @Test
  void pointsTheNoticeToTheLocationOfTheMessage() {
    Notice notice = NotificationModel.ofMessage(MicropolisMessage.HIGH_CRIME, PLACE);

    assertThat(notice.location()).isEqualTo(PLACE);
  }

  @Test
  void showsNoMapForAMessageWithoutLocation() {
    Notice notice = NotificationModel.ofMessage(MicropolisMessage.HIGH_CRIME, null);

    assertThat(notice.location()).isNull();
  }

  @Test
  void callsAMilestoneAMilestone() {
    Notice notice = NotificationModel.ofMessage(MicropolisMessage.POP_2K_REACHED, PLACE);

    assertThat(notice.kind()).isEqualTo(NoticeKind.MILESTONE);
  }

  @Test
  void callsADisasterADisaster() {
    Notice notice = NotificationModel.ofMessage(MicropolisMessage.MONSTER_REPORT, PLACE);
    assertThat(notice.kind()).isEqualTo(NoticeKind.DISASTER);
  }

  @Test
  void callsAProblemAnAlert() {
    Notice notice = NotificationModel.ofMessage(MicropolisMessage.HIGH_CRIME, PLACE);

    assertThat(notice.kind()).isEqualTo(NoticeKind.ALERT);
  }
}
