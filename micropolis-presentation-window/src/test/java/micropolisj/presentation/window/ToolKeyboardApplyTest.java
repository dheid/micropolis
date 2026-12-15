package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** Building and querying with the keys, which press, draw and release without the mouse. */
class ToolKeyboardApplyTest {
  private final ToolFixture fixture = new ToolFixture();

  @Test
  void drawsALineOfRoadsWithTheKeys() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.getTools().beginAt(10, 10);
    fixture.getTools().drawTo(13, 10);
    fixture.getTools().finishDrawing();

    // four tiles of road at ten each
    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(1_000_000 - 4 * 10);
  }

  @Test
  void buildsNothingBeforeTheLineIsFinished() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.getTools().beginAt(10, 10);
    fixture.getTools().drawTo(13, 10);

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(1_000_000);
  }

  @Test
  void drawsWhileTheLineIsBeingSet() {
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.getTools().beginAt(10, 10);

    assertThat(fixture.getTools().isDrawing()).isTrue();
  }

  @Test
  void buildsNothingWithoutATool() {
    fixture.getTools().beginAt(10, 10);
    fixture.getTools().finishDrawing();

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
  }

  @Test
  void theQueryToolAnswersWithoutDrawing() {
    fixture.getTools().setTool(MicropolisTool.QUERY);
    fixture.getTools().beginAt(10, 10);

    assertThat(fixture.getTools().isDrawing()).isFalse();
  }

  @Test
  void queriesWithTheKeys() {
    fixture.getTools().setTool(MicropolisTool.QUERY);
    fixture.getTools().beginAt(10, 10);

    assertThat(fixture.getFeedback().getEvents()).containsExactly(RecordingToolFeedback.QUERY);
  }
}
