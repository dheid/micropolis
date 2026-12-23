package micropolisj.presentation.client.hint;

import static micropolisj.presentation.client.hint.HintSite.buildHomes;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Hints neither cover other notices nor chase each other. */
class HintQueueTest {
  private final HintTown town = new HintTown();

  @BeforeEach
  void twoSituations() {
    buildHomes(town.getCity());
    town.getCity().getBudget().setTotalFunds(0);
  }

  @Test
  void leavesAnOpenNoticeAlone() {
    town.getBoard().cityMessage(MicropolisMessage.MONSTER_REPORT, null, 0);

    town.census();

    assertThat(town.getBoard().getOpenMessage()).isEqualTo(MicropolisMessage.MONSTER_REPORT);
  }

  @Test
  void opensTheMostUrgentHintFirstAndOnlyThat() {
    town.census();
    town.census();

    assertThat(town.getSettings().getSeenHints()).containsExactly("NO_FUNDS");
  }

  @Test
  void waitsACensusAfterTheLastNoticeWasClosed() {
    town.census();
    town.getBoard().dismiss();

    town.census();

    assertThat(town.getBoard().isShown()).isFalse();
  }

  @Test
  void opensTheNextHintAfterAQuietCensus() {
    town.census();

    town.closeAndWait();

    assertThat(town.title()).isEqualTo("A Zone Without Power");
  }

  @Test
  void keepsAHintForLaterWhileNoticesAreOff() {
    town.getBoard().setOpening(false);

    town.census();

    assertThat(town.getSettings().getSeenHints()).isEmpty();
  }

  @Test
  void countsTheNoticeOfAnOutageAsTheExplanation() {
    town.getHints().cityMessage(MicropolisMessage.ZONES_LOST_POWER, null);

    assertThat(town.getSettings().getSeenHints())
        .containsExactlyInAnyOrder("UNPOWERED_ZONE", "BROWNOUT");
  }

  @Test
  void keepsThemUnreadWhereTheNoticeOfAnOutageIsSwitchedOff() {
    town.getSettings().setOptions(town.getSettings().getOptions().withExplanations(false));

    town.getHints().cityMessage(MicropolisMessage.ZONES_LOST_POWER, null);

    assertThat(town.getSettings().getSeenHints()).isEmpty();
  }
}
