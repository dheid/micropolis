package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.text.HousingWording;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The solved housing problem is worded as an eased shortage, in the notice and in the list. */
class HousingShortageMessageTest {
  private static final String EASED =
      "The housing shortage has eased: fewer people are waiting for a home.";

  private final Locale before = Locale.getDefault();
  private final City city = new City(new Random(1));
  private final NotificationBoard board =
      new NotificationBoard(
          city.getMapSource(),
          rule -> city.getSettings().has(rule),
          () -> city.getSettings().getOptions().mode());
  private final MessageLog log = new MessageLog(HousingWording.forCity(city::getSettings));

  @BeforeEach
  void startModernInEnglish() {
    Locale.setDefault(Locale.ENGLISH);
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.HOUSING_FROM_DEMAND, /* on= */ true);
  }

  @AfterEach
  void restoreTheLocale() {
    Locale.setDefault(before);
  }

  private String noticeDetail() {
    return checkNotNull(board.getView()).notice().detail();
  }

  @Test
  void theNoticeSaysThatTheShortageEased() {
    board.cityMessage(MicropolisMessage.HOUSING_SOLVED, null, 0);

    assertThat(noticeDetail()).isEqualTo(EASED);
  }

  @Test
  void theNoticeCreditsNewHomesWithEasingTheShortage() {
    board.cityMessage(MicropolisMessage.HOUSING_SOLVED_BY_HOMES, null, 0);

    assertThat(noticeDetail())
        .isEqualTo("The housing shortage has eased: the new homes have helped.");
  }

  @Test
  void theOpenNoticeSpeaksOfCostsOnceTheRuleIsOff() {
    board.cityMessage(MicropolisMessage.HOUSING_SOLVED, null, 0);
    city.getSettings().switchRule(CityRule.HOUSING_FROM_DEMAND, /* on= */ false);

    board.modeChanged();

    assertThat(noticeDetail())
        .isEqualTo("Housing costs are no longer a top problem: they have fallen.");
  }

  @Test
  void theListSaysThatTheShortageEased() {
    log.appendCityMessage(MicropolisMessage.HOUSING_SOLVED, null);

    assertThat(log.lines()).extracting(MessageLine::text).containsExactly(EASED);
  }

  @Test
  void theLineSpeaksOfCostsOnceTheRuleIsOff() {
    log.appendCityMessage(MicropolisMessage.HOUSING_SOLVED, null);
    city.getSettings().switchRule(CityRule.HOUSING_FROM_DEMAND, /* on= */ false);

    assertThat(log.lines())
        .extracting(MessageLine::text)
        .containsExactly("Housing costs are no longer a top problem: they have fallen.");
  }
}
