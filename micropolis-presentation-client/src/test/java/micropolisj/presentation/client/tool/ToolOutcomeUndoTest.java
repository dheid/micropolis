package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Taking strokes back with undo and applying them again with redo. */
class ToolOutcomeUndoTest {
  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();

  @Test
  void undoRefundsTheLastStroke() {
    fixture.getOutcome().apply(fixture.roadStroke());

    fixture.getOutcome().undo();

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(ToolOutcomeFixture.FUNDS);
  }

  @Test
  void undoReportsTheChangedCity() {
    fixture.getOutcome().apply(fixture.roadStroke());
    fixture.getFeedback().getEvents().clear();

    fixture.getOutcome().undo();

    assertThat(fixture.getFeedback().getEvents())
        .containsExactly(RecordingToolFeedback.BUILT_EVENT);
  }

  @Test
  void redoChargesTheStrokeAgain() {
    fixture.getOutcome().apply(fixture.roadStroke());
    int afterBuilding = fixture.getCity().getBudget().getTotalFunds();
    fixture.getOutcome().undo();

    fixture.getOutcome().redo();

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(afterBuilding);
  }

  @Test
  void redoWithoutFundsSaysSo() {
    fixture.getOutcome().apply(fixture.roadStroke());
    fixture.getOutcome().undo();
    fixture.getCity().getBudget().setTotalFunds(0);
    fixture.getFeedback().getEvents().clear();

    fixture.getOutcome().redo();

    assertThat(fixture.getFeedback().getEvents()).containsExactly("INSUFFICIENT_FUNDS");
  }

  @Test
  void forgettingStrokesLeavesNothingToUndo() {
    fixture.getOutcome().apply(fixture.roadStroke());
    fixture.getOutcome().forgetStrokes();

    fixture.getOutcome().undo();

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isLessThan(ToolOutcomeFixture.FUNDS);
  }

  @Test
  void redoWithNothingUndoneReportsNothing() {
    fixture.getOutcome().redo();

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
  }
}
