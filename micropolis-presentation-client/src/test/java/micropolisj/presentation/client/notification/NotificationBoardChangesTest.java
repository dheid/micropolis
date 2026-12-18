package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** How the board follows the player and the city. */
class NotificationBoardChangesTest {
  private static final CityLocation PLACE = new CityLocation(30, 24);

  private final NotificationBoard board =
      new NotificationBoard(new City(new Random(1)).getMapSource());

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void hidesTheNotificationWhenItIsDismissed() {
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE);

    board.dismiss();

    assertThat(board.isShown()).isFalse();
  }

  @Test
  void dismissesTheNotificationWhenANewCityReplacesTheOld() {
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE);

    board.showCity(new City(new Random(2)).getMapSource());

    assertThat(board.isShown()).isFalse();
  }

  @Test
  void showsTheMapOfTheNewCityAfterwards() {
    MapSource other = new City(new Random(2)).getMapSource();
    board.showCity(other);

    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE);

    assertThat(board.getView()).extracting(NotificationView::tiles).isSameAs(other.tiles());
  }

  @Test
  void tellsListenersWhenItChanges() {
    AtomicInteger calls = new AtomicInteger();
    board.subscribe(calls::incrementAndGet);

    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE);
    board.dismiss();

    assertThat(calls).hasValue(2);
  }

  @Test
  void stopsTellingAListenerThatUnsubscribed() {
    AtomicInteger calls = new AtomicInteger();
    Runnable unsubscribe = board.subscribe(calls::incrementAndGet);
    unsubscribe.run();

    board.dismiss();

    assertThat(calls).hasValue(0);
  }
}
