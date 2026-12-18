package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CompletableFuture;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import org.junit.jupiter.api.Test;

/** Strokes that the city refuses, and the reason the player gets. */
class ToolOutcomeRefusalTest {
  private static final String UH_UH = "UHUH";

  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();

  @Test
  void strokeOnWaterRefusesIt() {
    fixture.putOnTarget(TileConstants.RIVER);

    fixture.getOutcome().apply(fixture.roadStroke());

    assertThat(fixture.getFeedback().getEvents()).containsExactly("CANNOT_BUILD_ON_WATER", UH_UH);
  }

  @Test
  void strokeOnHouseRefusesItUntilBulldozed() {
    fixture.putOnTarget(TileConstants.HOUSE);

    fixture.getOutcome().apply(fixture.roadStroke());

    assertThat(fixture.getFeedback().getEvents()).containsExactly("BULLDOZE_FIRST", UH_UH);
  }

  @Test
  void demolishingALargeBuildingNeedsConfirmation() {
    fixture.putOnTarget(TileConstants.STADIUM);

    fixture.getOutcome().apply(bulldozerStroke());

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
  }

  @Test
  void zoningOnTheCenterOfABuildingRefusesIt() {
    fixture.putOnTarget(TileConstants.STADIUM);

    fixture.getOutcome().apply(zoningStroke());

    assertThat(fixture.getFeedback().getEvents()).containsExactly("BUILDING_IN_THE_WAY", UH_UH);
  }

  @Test
  void demolishesNothingBeforeThePlayerHasAnswered() {
    fixture.putOnTarget(TileConstants.STADIUM);
    fixture.getFeedback().setDemolitionAnswer(new CompletableFuture<>());

    fixture.getOutcome().apply(bulldozerStroke());

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
  }

  @Test
  void demolishesALargeBuildingOnceThePlayerConfirms() {
    fixture.putOnTarget(TileConstants.STADIUM);
    CompletableFuture<Boolean> answer = new CompletableFuture<>();
    fixture.getFeedback().setDemolitionAnswer(answer);
    fixture.getOutcome().apply(bulldozerStroke());

    answer.complete(true);

    assertThat(fixture.getFeedback().getEvents()).contains(RecordingToolFeedback.BUILT_EVENT);
  }

  private ToolStroke bulldozerStroke() {
    return MicropolisTool.BULLDOZER.beginStroke(
        fixture.getCity().getToolTarget(),
        ToolOutcomeFixture.TILE.getX(),
        ToolOutcomeFixture.TILE.getY());
  }

  private ToolStroke zoningStroke() {
    return MicropolisTool.RESIDENTIAL.beginStroke(
        fixture.getCity().getToolTarget(),
        ToolOutcomeFixture.TILE.getX(),
        ToolOutcomeFixture.TILE.getY());
  }

  @Test
  void parkOnTreesRefusesIt() {
    fixture.putOnTarget(TileConstants.TREEBASE);

    fixture.getOutcome().apply(parkStroke());

    assertThat(fixture.getFeedback().getEvents()).containsExactly("TREES_IN_THE_WAY", UH_UH);
  }

  private ToolStroke parkStroke() {
    return MicropolisTool.PARK.beginStroke(
        fixture.getCity().getToolTarget(),
        ToolOutcomeFixture.TILE.getX(),
        ToolOutcomeFixture.TILE.getY());
  }
}
