package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** An open notice is worded in the new language when the player switches it. */
class NotificationBoardLanguageTest {
  private static final CityLocation PLACE = new CityLocation(30, 24);

  private final Locale before = Locale.getDefault();
  private final NotificationBoard board =
      new NotificationBoard(
          new City(new Random(1)).getMapSource(), rule -> false, () -> GameMode.CLASSIC);

  private Notice notice() {
    return checkNotNull(board.getView()).notice();
  }

  @BeforeEach
  void startInEnglish() {
    Locale.setDefault(Locale.ENGLISH);
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE, 0);
  }

  @AfterEach
  void restoreTheLocale() {
    Locale.setDefault(before);
  }

  @Test
  void theOpenNoticeTakesTheTitleOfTheNewLanguage() {
    Locale.setDefault(Locale.GERMAN);

    board.languageChanged();

    assertThat(notice())
        .isEqualTo(NotificationModel.ofMessage(MicropolisMessage.HIGH_CRIME, PLACE));
  }

  @Test
  void theNoticeIsNotEnglishAnyMore() {
    Locale.setDefault(Locale.GERMAN);

    board.languageChanged();

    assertThat(notice().title()).isNotEqualTo("Crime Alert!");
  }

  @Test
  void theNoticeKeepsItsPlace() {
    Locale.setDefault(Locale.GERMAN);

    board.languageChanged();

    assertThat(notice().location()).isEqualTo(PLACE);
  }

  @Test
  void theViewsLearnOfTheChange() {
    AtomicInteger notified = new AtomicInteger();
    board.subscribe(notified::incrementAndGet);

    board.languageChanged();

    assertThat(notified).hasValue(1);
  }

  @Test
  void aClosedBoardStaysClosed() {
    board.dismiss();

    board.languageChanged();

    assertThat(board.isShown()).isFalse();
  }
}
