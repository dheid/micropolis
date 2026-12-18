package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.PointerButton;
import org.junit.jupiter.api.Test;

/** Taking strokes back with undo and applying them again with redo. */
class ToolUndoTest {
  private static final int FUNDS = 1_000_000;

  private final ToolFixture fixture = new ToolFixture();

  ToolUndoTest() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.click(PointerButton.PRIMARY);
  }

  @Test
  void undoRefundsTheLastStroke() {
    fixture.getOutcome().undo();

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(FUNDS);
  }

  @Test
  void undoMarksTheCityChanged() {
    fixture.getFeedback().getEvents().clear();

    fixture.getOutcome().undo();

    assertThat(fixture.getFeedback().getEvents())
        .containsExactly(RecordingToolFeedback.BUILT_EVENT);
  }

  @Test
  void redoChargesTheStrokeAgain() {
    int afterBuilding = fixture.getCity().getBudget().getTotalFunds();
    fixture.getOutcome().undo();

    fixture.getOutcome().redo();

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(afterBuilding);
  }

  @Test
  void tellsThePlayerWhenRedoIsUnaffordable() {
    fixture.getOutcome().undo();
    fixture.getCity().getBudget().setTotalFunds(0);
    fixture.getFeedback().getEvents().clear();

    fixture.getOutcome().redo();

    assertThat(fixture.getFeedback().getEvents()).containsExactly("INSUFFICIENT_FUNDS");
  }

  @Test
  void anotherCityCannotUndoTheStrokesOfThePrevious() {
    fixture.getOutcome().forgetStrokes();

    fixture.getOutcome().undo();

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isLessThan(FUNDS);
  }
}
