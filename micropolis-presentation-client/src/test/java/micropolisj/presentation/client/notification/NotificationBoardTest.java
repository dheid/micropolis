package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NotificationBoardTest {
  private static final CityLocation PLACE = new CityLocation(30, 24);

  private final MapSource city = new City(new Random(1)).getMapSource();
  private final NotificationBoard board = new NotificationBoard(city);

  private NotificationView shown() {
    return checkNotNull(board.getView());
  }

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void startsWithoutANotification() {
    assertThat(board.isShown()).isFalse();
  }

  @Test
  void showsTheNoticeOfAMessage() {
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE);

    assertThat(shown().notice().title()).isEqualTo("Crime Alert!");
  }

  @Test
  void showsTheMapOfTheCityAroundTheNotice() {
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE);

    assertThat(shown().tiles()).isSameAs(city.tiles());
  }

  @Test
  void ignoresAdviceThatOpensNoNotice() {
    board.cityMessage(MicropolisMessage.NEED_ROADS, PLACE);

    assertThat(board.isShown()).isFalse();
  }
}
