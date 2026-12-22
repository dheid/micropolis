package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EarthquakeNoticeTest {
  private static final CityLocation PLACE = new CityLocation(60, 50);

  private final City city = new City(new Random(1));
  private final NotificationBoard board =
      new NotificationBoard(city.getMapSource(), city.getSettings()::has, () -> GameMode.CLASSIC);

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private void shake() {
    board.cityMessage(MicropolisMessage.EARTHQUAKE_REPORT, PLACE, 0);
  }

  @Test
  void opensNoNoticeInTheClassicMode() {
    shake();

    assertThat(board.isShown()).isFalse();
  }

  @Test
  void opensNoNoticeWithTheRuleOff() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.EARTHQUAKE_NOTICE, /* on= */ false);
    shake();

    assertThat(board.isShown()).isFalse();
  }

  @Test
  void showsTheEarthquakeAndItsPlaceWithTheRuleOn() {
    city.getSettings().setMode(GameMode.MODERN);
    shake();

    assertThat(board.getView())
        .extracting(view -> view.notice().title(), view -> view.notice().location())
        .containsExactly("Earthquake!", PLACE);
  }

  @Test
  void opensNoNoticeWhileNoticesAreOff() {
    city.getSettings().setMode(GameMode.MODERN);
    board.setOpening(false);
    shake();

    assertThat(board.isShown()).isFalse();
  }
}
