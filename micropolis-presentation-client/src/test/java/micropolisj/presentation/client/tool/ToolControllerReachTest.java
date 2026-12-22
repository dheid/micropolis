package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolTarget;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import micropolisj.presentation.client.map.MapToolLayer;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

/** A station placed with the pointer at 10,12 touches the road in row 10. */
class ToolControllerReachTest {
  private static final int X = 10;
  private static final int Y = 12;
  private static final int ROW = 10;
  private static final CityLocation ROAD = new CityLocation(X, ROW);

  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();
  private final AtomicReference<ToolTarget> target = new AtomicReference<>(roadCity());
  private final MapToolLayer view = new MapToolLayer();
  private final ToolController tools =
      new ToolController(view, target::get, fixture.getOutcome(), new ChalkPen(new ChalkBoard()));

  private static ToolTarget roadCity() {
    City city = new ToolOutcomeFixture().getCity();
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.ROAD_BOUND_COVERAGE, /* on= */ true);
    city.getCityMap().setTile(X, ROW, TileConstants.ROADS);
    return city.getToolTarget();
  }

  private void pointAt(MicropolisTool tool, int y) {
    tools.setTool(tool);
    tools.showAt(X, y);
  }

  @Test
  void showsTheRoadsAPoliceStationWouldReach() {
    pointAt(MicropolisTool.POLICE, Y);

    assertThat(view.getReach()).containsExactly(ROAD);
  }

  @Test
  void showsNoRoadsForAResidentialZone() {
    pointAt(MicropolisTool.POLICE, Y);

    pointAt(MicropolisTool.RESIDENTIAL, Y);

    assertThat(view.getReach()).isEmpty();
  }

  @Test
  void showsNoRoadsWhereTheStationCannotBeBuilt() {
    target.get().setTile(X, Y, TileConstants.RIVER);

    pointAt(MicropolisTool.FIRE, Y);

    assertThat(view.getReach()).isEmpty();
  }

  @Test
  void showsTheRoadsWhileTheStationIsDragged() {
    tools.setTool(MicropolisTool.FIRE);
    tools.beginAt(X, Y + 20);

    tools.drawTo(X, Y);

    assertThat(view.getReach()).containsExactly(ROAD);
  }

  @Test
  void forgetsTheRoadsWithACancelledStroke() {
    tools.setTool(MicropolisTool.POLICE);
    tools.beginAt(X, Y);

    tools.cancelStroke();

    assertThat(view.getReach()).isEmpty();
  }

  @Test
  void forgetsTheRoadsWhenAnotherToolIsTakenUp() {
    pointAt(MicropolisTool.POLICE, Y);

    tools.setTool(MicropolisTool.RESIDENTIAL);

    assertThat(view.getReach()).isEmpty();
  }

  @Test
  void letsGoOfAReplacedCity() {
    pointAt(MicropolisTool.POLICE, Y);
    ReleaseProbe probe = new ReleaseProbe(target.get());
    target.set(roadCity());

    pointAt(MicropolisTool.RESIDENTIAL, Y);

    assertThat(probe.isReleased()).isTrue();
  }
}
