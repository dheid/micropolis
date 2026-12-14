package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.map.TileConstants;
import micropolisj.engine.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EngineEventsAndBudgetTest {

  @Test
  void listenersHearAboutTilesSpritesAndOptions() {
    Micropolis city = TestTown.town(1);
    RecordingListener recorder = new RecordingListener();
    city.getMapEvents().addListener(recorder);
    city.getCityEvents().addListener(recorder);

    city.getCityMap().setTile(5, 5, TileConstants.WOODS);
    city.getSettings().setGameLevel(1);
    city.getDisasters().monster();
    TestTown.tick(city, 1500);

    assertThat(recorder.getEvents())
        .contains("tile", "options", "sprite", "census", "demand", "funds", "overlay");
  }

  @Test
  void removedListenersAreNotNotifiedAnymore() {
    Micropolis city = TestTown.flatCity(2);
    RecordingListener recorder = new RecordingListener();
    city.getMapEvents().addListener(recorder);
    city.getCityEvents().addListener(recorder);
    city.getMapEvents().removeListener(recorder);
    city.getCityEvents().removeListener(recorder);

    city.getCityMap().setTile(5, 5, TileConstants.WOODS);
    city.getSettings().setGameLevel(1);

    assertThat(recorder.getEvents()).isEmpty();
  }

  @ParameterizedTest(name = "with {0} funds the budget never spends more than exists")
  @ValueSource(ints = {0, 10, 60, 120, 300, 1000})
  void budgetIsCutToTheAvailableFunds(int funds) {
    Micropolis city = TestTown.town(3);
    TestTown.buildOk(city, MicropolisTool.FIRE, 30, 28);
    TestTown.buildOk(city, MicropolisTool.POLICE, 40, 28);
    TestTown.tick(city, 3000);
    city.getBudget().setTotalFunds(funds);

    BudgetNumbers budget = city.generateBudget();

    int spent = budget.getRoadFunded() + budget.getFireFunded() + budget.getPoliceFunded();
    assertThat(spent).isLessThanOrEqualTo(funds + budget.getTaxIncome());
  }

  @Test
  void zoneStatusDescribesEveryTile() {
    Micropolis city = TestTown.flatCity(4);
    for (int tile = 0; tile < 1024; tile++) {
      city.getCityMap().setTile(10, 10, (char) tile);
      ZoneStatus status = city.getZoneQuery().statusAt(10, 10);
      assertThat(status.getBuilding()).as("tile %d", tile).isBetween(-1, 60);
    }
  }
}
