package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.map.TileConstants;
import micropolisj.engine.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EngineEventsAndBudgetTest {

  private static final class Recorder implements MapListener, CityListener {
    final List<String> events = new ArrayList<>();

    @Override
    public void mapOverlayDataChanged() {
      events.add("overlay");
    }

    @Override
    public void spriteMoved(Sprite sprite) {
      events.add("sprite");
    }

    @Override
    public void tileChanged(int xpos, int ypos) {
      events.add("tile");
    }

    @Override
    public void wholeMapChanged() {
      events.add("map");
    }

    @Override
    public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
      events.add("message");
    }

    @Override
    public void citySound(Sound sound, CityLocation loc) {
      events.add("sound");
    }

    @Override
    public void optionsChanged() {
      events.add("options");
    }

    @Override
    public void demandChanged() {
      events.add("demand");
    }

    @Override
    public void evaluationChanged() {
      events.add("evaluation");
    }

    @Override
    public void censusChanged() {
      events.add("census");
    }

    @Override
    public void fundsChanged() {
      events.add("funds");
    }
  }

  @Test
  void listenersHearAboutTilesSpritesAndOptions() {
    Micropolis city = TestTown.town(1);
    Recorder recorder = new Recorder();
    city.addMapListener(recorder);
    city.addListener(recorder);

    city.setTile(5, 5, TileConstants.WOODS);
    city.setGameLevel(1);
    city.makeMonster();
    TestTown.tick(city, 1500);

    assertThat(recorder.events)
        .contains("tile", "options", "sprite", "census", "demand", "funds", "overlay");
  }

  @Test
  void removedListenersAreNotNotifiedAnymore() {
    Micropolis city = TestTown.flatCity(2);
    Recorder recorder = new Recorder();
    city.addMapListener(recorder);
    city.addListener(recorder);
    city.removeMapListener(recorder);
    city.removeListener(recorder);

    city.setTile(5, 5, TileConstants.WOODS);
    city.setGameLevel(1);

    assertThat(recorder.events).isEmpty();
  }

  @ParameterizedTest(name = "with {0} funds the budget never spends more than exists")
  @ValueSource(ints = {0, 10, 60, 120, 300, 1000})
  void budgetIsCutToTheAvailableFunds(int funds) {
    Micropolis city = TestTown.town(3);
    TestTown.buildOk(city, MicropolisTool.FIRE, 30, 28);
    TestTown.buildOk(city, MicropolisTool.POLICE, 40, 28);
    TestTown.tick(city, 3000);
    city.setFunds(funds);

    BudgetNumbers budget = city.generateBudget();

    int spent = budget.getRoadFunded() + budget.getFireFunded() + budget.getPoliceFunded();
    assertThat(spent).isLessThanOrEqualTo(funds + budget.getTaxIncome());
  }

  @Test
  void zoneStatusDescribesEveryTile() {
    Micropolis city = TestTown.flatCity(4);
    for (int tile = 0; tile < 1024; tile++) {
      city.setTile(10, 10, (char) tile);
      ZoneStatus status = city.queryZoneStatus(10, 10);
      assertThat(status.getBuilding()).as("tile %d", tile).isBetween(-1, 60);
    }
  }
}
