package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EngineEventsAndBudgetTest {

  @Test
  void listenersHearAboutTilesSpritesAndOptions() {
    City city = TownFixture.town(1);
    RecordingListener recorder = new RecordingListener();
    city.getMapEvents().subscribe(recorder);
    city.getCityEvents().subscribe(recorder);

    city.getCityMap().setTile(5, 5, TileConstants.WOODS);
    city.getSettings().setGameLevel(1);
    city.getDisasters().monster();
    TownFixture.tick(city, 1500);

    assertThat(recorder.getEvents())
        .contains("tile", "options", "sprite", "census", "demand", "funds", "overlay");
  }

  @Test
  void removedListenersAreNotNotifiedAnymore() {
    City city = TownFixture.flatCity(2);
    RecordingListener recorder = new RecordingListener();
    city.getMapEvents().subscribe(recorder);
    city.getCityEvents().subscribe(recorder);
    city.getMapEvents().unsubscribe(recorder);
    city.getCityEvents().unsubscribe(recorder);

    city.getCityMap().setTile(5, 5, TileConstants.WOODS);
    city.getSettings().setGameLevel(1);

    assertThat(recorder.getEvents()).isEmpty();
  }

  @ParameterizedTest(name = "with {0} funds the budget never spends more than exists")
  @ValueSource(ints = {0, 10, 60, 120, 300, 1000})
  void budgetIsCutToTheAvailableFunds(int funds) {
    City city = TownFixture.town(3);
    TownFixture.buildOk(city, MicropolisTool.FIRE, 30, 28);
    TownFixture.buildOk(city, MicropolisTool.POLICE, 40, 28);
    TownFixture.tick(city, 3000);
    city.getBudget().setTotalFunds(funds);

    BudgetNumbers budget = city.getBudgetNumbers().get();

    int spent = budget.getRoadFunded() + budget.getFireFunded() + budget.getPoliceFunded();
    assertThat(spent).isLessThanOrEqualTo(funds + budget.getTaxIncome());
  }

  @Test
  void zoneStatusDescribesEveryTile() {
    City city = TownFixture.flatCity(4);
    for (int tile = 0; tile < 1024; tile++) {
      city.getCityMap().setTile(10, 10, (char) tile);
      ZoneStatus status = city.getZoneQuery().statusAt(10, 10);
      assertThat(status.getBuilding()).as("tile %d", tile).isBetween(-1, 60);
    }
  }
}
