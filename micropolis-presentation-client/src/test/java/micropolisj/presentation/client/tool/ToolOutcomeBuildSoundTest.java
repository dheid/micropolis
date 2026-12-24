package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** What a built stroke says about its sound. */
class ToolOutcomeBuildSoundTest {
  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();

  @Test
  void aBuiltStrokeNamesItsTool() {
    fixture.getOutcome().apply(fixture.roadStroke());

    assertThat(fixture.getFeedback().getEvents()).containsExactly("built with ROADS", "built");
  }

  @Test
  void takingAStrokeBackAndAgainNamesNoTool() {
    fixture.getOutcome().apply(fixture.roadStroke());
    fixture.getFeedback().getEvents().clear();

    fixture.getOutcome().undo();
    fixture.getOutcome().redo();

    assertThat(fixture.getFeedback().getEvents()).containsExactly("built", "built");
  }
}
