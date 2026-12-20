package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The map hears of a tool that was used, with its tiles, and of nothing else. */
class ToolOutcomeAnswerTest {
  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();

  @Test
  void reportsAStrokeThatSucceededWithItsTiles() {
    fixture.getOutcome().apply(fixture.roadStroke());

    assertThat(fixture.getFeedback().getApplications()).containsExactly("ROADS [10,10,1x1]");
  }

  @Test
  void reportsAZoneWithTheTilesAroundItsCenter() {
    fixture
        .getOutcome()
        .apply(
            MicropolisTool.RESIDENTIAL.beginStroke(
                fixture.getCity().getToolTarget(), ToolOutcomeFixture.TILE.getX(), 10));

    assertThat(fixture.getFeedback().getApplications()).containsExactly("RESIDENTIAL [9,9,3x3]");
  }

  @Test
  void reportsNothingForAStrokeWithoutFunds() {
    fixture.getCity().getBudget().setTotalFunds(0);

    fixture.getOutcome().apply(fixture.roadStroke());

    assertThat(fixture.getFeedback().getApplications()).isEmpty();
  }

  @Test
  void reportsNothingForAStrokeThatTheCityRefuses() {
    fixture.putOnTarget(TileConstants.RIVER);

    fixture.getOutcome().apply(fixture.roadStroke());

    assertThat(fixture.getFeedback().getApplications()).isEmpty();
  }

  @Test
  void reportsNothingForAStrokeTakenBack() {
    fixture.getOutcome().apply(fixture.roadStroke());
    fixture.getOutcome().undo();

    assertThat(fixture.getFeedback().getApplications()).hasSize(1);
  }
}
