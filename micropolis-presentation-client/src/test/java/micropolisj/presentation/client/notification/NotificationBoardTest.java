package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NotificationBoardTest {
  private static final CityLocation PLACE = new CityLocation(30, 24);

  private final MapSource city = new City(new Random(1)).getMapSource();
  private final NotificationBoard board = new NotificationBoard(city);

  private static ZoneStatus queried() {
    ZoneStatus zone = new ZoneStatus();
    zone.setBuilding(-1);
    zone.setPopDensity(1);
    zone.setLandValue(5);
    zone.setCrimeLevel(9);
    zone.setPollution(13);
    zone.setGrowthRate(17);
    return zone;
  }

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

  @Test
  void showsNoTableForAMessage() {
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE);

    assertThat(shown().rows()).isEmpty();
  }

  @Test
  void showsTheTableOfAQueriedZone() {
    board.showZoneStatus(PLACE.getX(), PLACE.getY(), queried());

    assertThat(shown().rows()).hasSize(6);
  }

  @Test
  void titlesAQueryWithTheQueryHeader() {
    board.showZoneStatus(PLACE.getX(), PLACE.getY(), queried());

    assertThat(shown().notice().kind()).isEqualTo(NoticeKind.QUERY);
  }
}
