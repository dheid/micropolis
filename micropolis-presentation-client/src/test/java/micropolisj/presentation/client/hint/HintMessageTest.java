package micropolisj.presentation.client.hint;

import static micropolisj.gameplay.event.MicropolisMessage.BROWNOUTS_REPORT;
import static micropolisj.gameplay.event.MicropolisMessage.NEED_STATIONS;
import static micropolisj.presentation.client.hint.HintSite.buildHomes;
import static micropolisj.presentation.client.hint.HintSite.buildRails;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.presentation.client.notification.PlacedMessage;
import org.junit.jupiter.api.Test;

/** Hints that explain a message, which is only a line of text, and the line of a hint. */
class HintMessageTest {
  private final HintTown town = new HintTown();

  private void report(MicropolisMessage message) {
    town.getLog().appendCityMessage(message, null);
    town.getHints().cityMessage(message, null);
    town.census();
  }

  @Test
  void explainsTheCallForTrainStations() {
    buildRails(town.getCity());

    report(NEED_STATIONS);

    assertThat(town.title()).isEqualTo("Rails Without a Station");
  }

  @Test
  void leavesStationsAloneWhereTripsNeedNone() {
    town.getCity().getSettings().switchRule(CityRule.TRAIN_STATIONS, /* on= */ false);
    buildRails(town.getCity());

    report(NEED_STATIONS);

    assertThat(town.title()).isEmpty();
  }

  @Test
  void explainsABrownout() {
    report(BROWNOUTS_REPORT);

    assertThat(town.title()).isEqualTo("Power Grid Overloaded");
  }

  @Test
  void leadsABrownoutToThePowerGrid() {
    report(BROWNOUTS_REPORT);

    assertThat(town.getBoard().getOpenMessage()).isEqualTo(BROWNOUTS_REPORT);
  }

  @Test
  void putsTheExplanationInTheListInPlaceOfTheMessage() {
    report(BROWNOUTS_REPORT);

    assertThat(town.lines()).containsExactly(town.notice().detail());
  }

  @Test
  void keepsAHintInTheMessageListWithItsPlace() {
    buildHomes(town.getCity());

    town.census();

    assertThat(town.getLog().lines().get(0).place())
        .isEqualTo(new PlacedMessage(MicropolisMessage.ZONES_LOST_POWER, new CityLocation(15, 8)));
  }
}
