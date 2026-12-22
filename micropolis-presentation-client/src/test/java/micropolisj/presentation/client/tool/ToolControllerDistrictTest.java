package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import micropolisj.presentation.client.map.MapToolLayer;
import org.junit.jupiter.api.Test;

/** The zones a train station would serve, marked while its tool is in hand. */
class ToolControllerDistrictTest {
  private static final int X = 30;
  private static final int Y = 30;
  private static final CityLocation HOMES = new CityLocation(X + 8, Y);

  private final City city = new ToolOutcomeFixture().getCity();
  private final MapToolLayer view = new MapToolLayer();
  private final ToolController tools =
      new ToolController(
          view,
          city::getToolTarget,
          new ToolOutcomeFixture().getOutcome(),
          new ChalkPen(new ChalkBoard()));

  ToolControllerDistrictTest() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getCityMap().setTile(HOMES.getX(), HOMES.getY(), TileConstants.RESCLR);
  }

  private void pointAt(MicropolisTool tool) {
    tools.setTool(tool);
    tools.showAt(X, Y);
  }

  @Test
  void marksTheZonesATrainStationWouldServe() {
    pointAt(MicropolisTool.TRAIN_STATION);

    assertThat(view.getReach()).containsExactly(HOMES);
  }

  @Test
  void tellsThatTheMarkedPlacesAreZones() {
    pointAt(MicropolisTool.TRAIN_STATION);

    assertThat(view.getReachKind()).isEqualTo(ReachKind.ZONES);
  }

  @Test
  void marksNoZonesWithTheRuleOff() {
    city.getSettings().switchRule(CityRule.WALK_TO_STATIONS, /* on= */ false);

    pointAt(MicropolisTool.TRAIN_STATION);

    assertThat(view.getReach()).isEmpty();
  }

  @Test
  void marksNoZonesWhereTheStationCannotBeBuilt() {
    city.getCityMap().setTile(X, Y, TileConstants.RIVER);

    pointAt(MicropolisTool.TRAIN_STATION);

    assertThat(view.getReach()).isEmpty();
  }

  @Test
  void marksNoZonesForAPoliceStation() {
    pointAt(MicropolisTool.POLICE);

    assertThat(view.getReach()).isEmpty();
  }

  @Test
  void forgetsTheZonesWhenAnotherToolIsTakenUp() {
    pointAt(MicropolisTool.TRAIN_STATION);

    tools.setTool(MicropolisTool.RESIDENTIAL);

    assertThat(view.getReach()).isEmpty();
  }
}
