package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.LandmarkTiles;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import org.junit.jupiter.api.Test;

/** What the player hears about landmarks: why none is placed, and a question before one goes. */
class LandmarkOutcomeTest {

  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();

  private ToolStroke stroke(MicropolisTool tool) {
    return tool.beginStroke(
        fixture.getCity().getToolTarget(),
        ToolOutcomeFixture.TILE.getX(),
        ToolOutcomeFixture.TILE.getY());
  }

  @Test
  void saysThatTheCityHasNoLandmarkToPlace() {
    fixture.getCity().getSettings().setMode(GameMode.MODERN);
    fixture.getOutcome().apply(stroke(MicropolisTool.LANDMARK));

    assertThat(fixture.getFeedback().getEvents()).containsExactly("NO_LANDMARK_LEFT", "UHUH");
  }

  @Test
  void asksBeforeALandmarkIsBulldozed() {
    fixture.putOnTarget(LandmarkTiles.CLOCK_TOWER);
    fixture.getOutcome().apply(stroke(MicropolisTool.BULLDOZER));

    assertThat(fixture.getFeedback().getWarning())
        .isEqualTo(new DemolitionWarning(18, /* undoable= */ false));
  }

  @Test
  void theWarningNamesTheLandmark() {
    fixture.putOnTarget(LandmarkTiles.CLOCK_TOWER);

    assertThat(
            new DemolitionCheck(fixture::getCity)
                .warningFor(stroke(MicropolisTool.BULLDOZER), /* undoAllowed= */ true)
                .landmark())
        .isTrue();
  }

  @Test
  void theWarningNamesTheLargeBuildingInsteadIfBothGo() {
    MicropolisTool.POWERPLANT.beginStroke(fixture.getCity().getToolTarget(), 12, 12).apply();
    fixture.putOnTarget(LandmarkTiles.CLOCK_TOWER);
    ToolStroke stroke = stroke(MicropolisTool.BULLDOZER);
    stroke.dragTo(12, 12);

    assertThat(
            new DemolitionCheck(fixture::getCity)
                .warningFor(stroke, /* undoAllowed= */ true)
                .landmark())
        .isFalse();
  }
}
