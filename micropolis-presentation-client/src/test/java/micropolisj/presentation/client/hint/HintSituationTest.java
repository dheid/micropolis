package micropolisj.presentation.client.hint;

import static micropolisj.presentation.client.hint.HintSite.buildHomes;
import static micropolisj.presentation.client.hint.HintSite.buildPower;
import static micropolisj.presentation.client.hint.HintSite.buildRoad;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** Which situations of a city are explained, and where the rule must be on. */
class HintSituationTest {
  private final HintTown town = new HintTown();

  @Test
  void showsWhereTheZoneIs() {
    buildHomes(town.getCity());

    town.census();

    assertThat(town.notice().location()).isEqualTo(new CityLocation(15, 8));
  }

  @Test
  void explainsTheSignOfAMissingRoad() {
    buildHomes(town.getCity());
    buildPower(town.getCity());

    town.census();

    assertThat(town.title()).isEqualTo("A Zone Without a Road");
  }

  @Test
  void leavesTheRoadAloneWhereZonesNeedNone() {
    town.getCity().getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ false);
    buildHomes(town.getCity());
    buildPower(town.getCity());

    town.census();

    assertThat(town.title()).isEmpty();
  }

  @Test
  void explainsAnEmptyTreasury() {
    town.getCity().getBudget().setTotalFunds(0);

    town.census();

    assertThat(town.title()).isEqualTo("The Treasury Is Empty");
  }

  @Test
  void explainsHomesWhoseTripsReachNoDestination() {
    // drifting smoke would change which homes grow and send trips within the two years
    town.getCity().getSettings().switchRule(CityRule.WIND_DRIFTS_POLLUTION, /* on= */ false);
    town.readAllBut(Hint.NO_DESTINATION);
    buildHomes(town.getCity());
    buildPower(town.getCity());
    buildRoad(town.getCity());

    town.runTwoYears();

    assertThat(town.title()).isEqualTo("Nowhere to Go");
  }

  @Test
  void leavesDestinationsAloneWhereTripsWanderAsInTheOriginal() {
    town.getCity().getSettings().switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ false);
    town.readAllBut(Hint.NO_DESTINATION);
    buildHomes(town.getCity());
    buildPower(town.getCity());
    buildRoad(town.getCity());

    town.runTwoYears();

    assertThat(town.title()).isEmpty();
  }

  @Test
  void saysNothingInAClassicCity() {
    town.getCity().getSettings().setMode(GameMode.CLASSIC);
    town.getCity().getBudget().setTotalFunds(0);
    buildHomes(town.getCity());

    town.census();

    assertThat(town.title()).isEmpty();
  }

  @Test
  void saysNothingWithTheHintsSwitchedOff() {
    town.getSettings().setOptions(town.getSettings().getOptions().withHints(false));
    buildHomes(town.getCity());

    town.census();

    assertThat(town.title()).isEmpty();
  }
}
