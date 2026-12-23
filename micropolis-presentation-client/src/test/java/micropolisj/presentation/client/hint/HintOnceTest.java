package micropolisj.presentation.client.hint;

import static micropolisj.presentation.client.hint.HintSite.buildHomes;
import static micropolisj.presentation.client.hint.HintSite.flatCity;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.tutorial.Tutorial;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Each hint comes once, across all cities, until the player asks to see them again. */
class HintOnceTest {
  private static final String BOLT = "A Zone Without Power";

  private final HintTown town = new HintTown();

  @BeforeEach
  void zoneHomes() {
    buildHomes(town.getCity());
  }

  @Test
  void explainsTheFirstZoneWithoutPower() {
    town.census();

    assertThat(town.title()).isEqualTo(BOLT);
  }

  @Test
  void explainsItOnlyOnce() {
    town.census();

    town.closeAndWait();

    assertThat(town.title()).isEmpty();
  }

  @Test
  void keepsTheHintReadAfterARestart() {
    town.census();
    UserSettings restarted = new UserSettings(town.getPreferences());
    NotificationBoard board = HintSite.boardOf(town.getCity());
    Hints hints =
        Hints.watching(
            restarted, board, new MessageLog(), new Tutorial(), HintSite.watched(town.getCity()));

    hints.censusChanged();

    assertThat(board.isShown()).isFalse();
  }

  @Test
  void keepsTheHintReadInAnotherCity() {
    town.census();
    City other = flatCity();
    buildHomes(other);
    town.getHints().follow(HintSite.watched(other));

    town.closeAndWait();

    assertThat(town.title()).isEmpty();
  }

  @Test
  void explainsItAgainOnceThePlayerAsksForIt() {
    town.census();
    town.getSettings().forgetHints();

    town.closeAndWait();

    assertThat(town.title()).isEqualTo(BOLT);
  }

  @Test
  void storesTheReadHintAtOnce() {
    town.census();

    assertThat(new UserSettings(town.getPreferences()).getSeenHints())
        .containsExactly("UNPOWERED_ZONE");
  }
}
