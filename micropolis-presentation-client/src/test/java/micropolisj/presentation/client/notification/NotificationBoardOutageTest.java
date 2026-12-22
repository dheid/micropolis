package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The notice of a power outage says how many zones were dark when it opened. */
class NotificationBoardOutageTest {
  private final Locale before = Locale.getDefault();
  private final City city = new City(new Random(1));
  private GameMode mode = GameMode.MODERN;
  private final NotificationBoard board =
      new NotificationBoard(city.getMapSource(), rule -> false, () -> mode);

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @AfterEach
  void restoreTheLocale() {
    Locale.setDefault(before);
  }

  private void buildDarkZones(int count) {
    for (int zone = 0; zone < count; zone++) {
      city.getCityMap().setTile(zone % 20 * 4 + 1, zone / 20 * 4 + 1, RESCLR);
    }
  }

  private void openOutageNotice(int darkZones) {
    buildDarkZones(darkZones);
    board.cityMessage(MicropolisMessage.ZONES_LOST_POWER, null, 0);
  }

  private String shownDetail() {
    return checkNotNull(board.getView()).notice().detail();
  }

  @Test
  void startsWithTheNumberOfDarkZones() {
    openOutageNotice(18);

    assertThat(shownDetail()).startsWith("18 zones have no power.\n\nA power plant");
  }

  @Test
  void speaksOfOneZoneInTheSingular() {
    openOutageNotice(1);

    assertThat(shownDetail()).startsWith("1 zone has no power.\n\n");
  }

  @Test
  void leavesTheNumberOutWhereNoZoneIsDark() {
    openOutageNotice(0);

    assertThat(shownDetail()).startsWith("A power plant");
  }

  @Test
  void keepsTheNumberInTheNewLanguage() {
    openOutageNotice(18);
    buildDarkZones(30);
    Locale.setDefault(Locale.GERMAN);

    board.languageChanged();

    assertThat(shownDetail()).startsWith("18 Zonen haben keinen Strom.\n\n");
  }

  @Test
  void keepsTheNumberWhenTheModeChanges() {
    openOutageNotice(18);
    buildDarkZones(30);
    mode = GameMode.CLASSIC;

    board.modeChanged();

    assertThat(shownDetail()).startsWith("18 zones have no power.");
  }
}
