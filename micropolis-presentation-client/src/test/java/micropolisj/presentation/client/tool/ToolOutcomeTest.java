package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** Querying tiles and applying strokes that succeed, with the feedback the player gets. */
class ToolOutcomeTest {
  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();

  @Test
  void queryingATileOfTheCityReportsIt() {
    fixture.getOutcome().query(ToolOutcomeFixture.TILE);

    assertThat(fixture.getFeedback().getEvents()).containsExactly(RecordingToolFeedback.QUERY);
  }

  @Test
  void queryingOutsideTheCityReportsNothing() {
    fixture.getOutcome().query(new CityLocation(-1, -1));

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
  }

  @Test
  void applyingAStrokeChargesTheFunds() {
    fixture.getOutcome().apply(fixture.roadStroke());

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isLessThan(ToolOutcomeFixture.FUNDS);
  }

  @Test
  void applyingAStrokeReportsTheBuilding() {
    fixture.getOutcome().apply(fixture.roadStroke());

    assertThat(fixture.getFeedback().getEvents()).contains(RecordingToolFeedback.BUILT_EVENT);
  }

  @Test
  void notesTheStrokeForAProblemReport() {
    fixture.getOutcome().apply(fixture.roadStroke());

    assertThat(fixture.getJournal()).containsExactly("ROADS at 10,10: SUCCESS");
  }

  @Test
  void strokeWithoutFundsSaysSo() {
    fixture.getCity().getBudget().setTotalFunds(0);

    fixture.getOutcome().apply(fixture.roadStroke());

    assertThat(fixture.getFeedback().getEvents()).containsExactly("INSUFFICIENT_FUNDS", "SORRY");
  }
}
