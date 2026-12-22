package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import org.junit.jupiter.api.Test;

/** What the player does with the tools tells the front end when the card of a query may close. */
class ToolControllerQueryCardTest {
  private static final int X = 10;
  private static final int Y = 12;

  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();
  private final ToolController tools =
      new ToolController(
          new RecordingToolMapView(),
          fixture.getCity()::getToolTarget,
          fixture.getOutcome(),
          new ChalkPen(new ChalkBoard()));

  @Test
  void usingABuildingToolIsAnAction() {
    tools.setTool(MicropolisTool.ROADS);
    tools.beginAt(X, Y);

    assertThat(fixture.getFeedback().getPlayerActions()).isPositive();
  }

  @Test
  void usingTheBulldozerIsAnAction() {
    tools.setTool(MicropolisTool.BULLDOZER);
    tools.beginAt(X, Y);

    assertThat(fixture.getFeedback().getPlayerActions()).isPositive();
  }

  @Test
  void choosingAnotherToolIsAnAction() {
    tools.setTool(MicropolisTool.QUERY);
    tools.setTool(MicropolisTool.ROADS);

    assertThat(fixture.getFeedback().getPlayerActions()).isPositive();
  }

  @Test
  void aNewQueryIsNoActionBecauseItReplacesTheCard() {
    tools.setTool(MicropolisTool.QUERY);
    int before = fixture.getFeedback().getPlayerActions();
    tools.beginAt(X, Y);

    assertThat(fixture.getFeedback().getPlayerActions()).isEqualTo(before);
  }

  @Test
  void choosingTheToolAgainIsNoAction() {
    tools.setTool(MicropolisTool.QUERY);
    int before = fixture.getFeedback().getPlayerActions();
    tools.setTool(MicropolisTool.QUERY);

    assertThat(fixture.getFeedback().getPlayerActions()).isEqualTo(before);
  }

  @Test
  void movingTheCursorOnlyLooks() {
    tools.setTool(MicropolisTool.ROADS);
    int before = fixture.getFeedback().getPlayerActions();
    tools.showAt(X, Y);

    assertThat(fixture.getFeedback().getPlayerActions()).isEqualTo(before);
  }
}
