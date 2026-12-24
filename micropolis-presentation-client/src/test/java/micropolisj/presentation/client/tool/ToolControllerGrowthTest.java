package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.setting.Tunable;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import org.junit.jupiter.api.Test;

/** When a stroke being drawn says that it has taken in more tiles. */
class ToolControllerGrowthTest {
  private static final int X = 10;
  private static final int Y = 12;

  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();
  private final ToolController tools =
      new ToolController(
          new RecordingToolMapView(),
          fixture.getCity()::getToolTarget,
          fixture.getOutcome(),
          new ChalkPen(new ChalkBoard()));

  private void press(MicropolisTool tool) {
    tools.setTool(tool);
    tools.beginAt(X, Y);
  }

  @Test
  void eachFurtherTileIsReported() {
    press(MicropolisTool.ROADS);

    tools.drawTo(X + 1, Y);
    tools.drawTo(X + 2, Y);

    assertThat(fixture.getFeedback().getGrowths()).containsExactly("11,12", "12,12");
  }

  @Test
  void pressingAloneReportsNothing() {
    press(MicropolisTool.ROADS);

    assertThat(fixture.getFeedback().getGrowths()).isEmpty();
  }

  @Test
  void shrinkingTheStrokeReportsNothing() {
    press(MicropolisTool.ROADS);
    tools.drawTo(X + 3, Y);

    tools.drawTo(X + 1, Y);

    assertThat(fixture.getFeedback().getGrowths()).containsExactly("13,12");
  }

  @Test
  void movingWithinTheSameZoneReportsNothing() {
    press(MicropolisTool.RESIDENTIAL);

    tools.drawTo(X + 1, Y);

    assertThat(fixture.getFeedback().getGrowths()).isEmpty();
  }

  @Test
  void aStrokeThatCannotBePaidForIsSilent() {
    fixture.getCity().getBudget().setTotalFunds(Tunable.ROAD_COST.getDefaultValue());
    press(MicropolisTool.ROADS);

    tools.drawTo(X + 1, Y);

    assertThat(fixture.getFeedback().getGrowths()).isEmpty();
  }

  @Test
  void aStrokeThatFindsNothingToBuildIsSilent() {
    fixture.getCity().getCityMap().setTile(X + 1, Y, TileConstants.RIVER);
    press(MicropolisTool.BULLDOZER);

    tools.drawTo(X + 1, Y);

    assertThat(fixture.getFeedback().getGrowths()).isEmpty();
  }

  @Test
  void aStrokeReachingBeyondTheCityIsSilent() {
    tools.setTool(MicropolisTool.RESIDENTIAL);
    tools.beginAt(X, 3);

    tools.drawTo(X, 0);

    assertThat(fixture.getFeedback().getGrowths()).isEmpty();
  }
}
