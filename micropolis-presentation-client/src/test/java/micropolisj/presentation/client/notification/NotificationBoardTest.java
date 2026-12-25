package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NotificationBoardTest {
  private static final String VERSION = "2.10.0";
  private static final CityLocation PLACE = new CityLocation(30, 24);
  private static final String ADDRESS = "https://github.com/dheid/micropolis/releases/tag/v2.10.0";

  private final MapSource city = new City(new Random(1)).getMapSource();
  private final NotificationBoard board =
      new NotificationBoard(city, rule -> false, () -> GameMode.CLASSIC);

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
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE, 0);

    assertThat(shown().notice().title()).isEqualTo("Crime Alert!");
  }

  @Test
  void showsTheMapOfTheCityAroundTheNotice() {
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE, 0);

    assertThat(shown().city()).isSameAs(city);
  }

  @Test
  void announcesANewerRelease() {
    board.announceRelease(VERSION, ADDRESS, uri -> true);

    assertThat(shown().notice().detail())
        .isEqualTo("Version " + VERSION + " of Micropolis is available.");
  }

  @Test
  void offersTheReleasePageWithTheNotice() {
    board.announceRelease(VERSION, ADDRESS, uri -> true);

    assertThat(shown().notice().link()).isEqualTo(ADDRESS);
  }

  @Test
  void opensTheReleasePageAndClosesTheNotice() {
    List<URI> opened = new ArrayList<>();
    board.announceRelease(
        VERSION,
        ADDRESS,
        uri -> {
          opened.add(uri);
          return true;
        });
    board.getButtonAction().run();

    assertThat(opened).containsExactly(URI.create(ADDRESS));
  }

  @Test
  void keepsTheNoticeWhenNoBrowserStarts() {
    board.announceRelease(VERSION, ADDRESS, uri -> false);
    board.getButtonAction().run();

    assertThat(board.isShown()).isTrue();
  }

  @Test
  void ignoresAdviceThatOpensNoNotice() {
    board.cityMessage(MicropolisMessage.NEED_ROADS, PLACE, 0);

    assertThat(board.isShown()).isFalse();
  }
}
