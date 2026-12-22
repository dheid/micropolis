package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A tool of the modern mode says that the city does not offer it (#398). */
class ToolOutcomeRuleTest {

  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();

  @Test
  void aToolWhoseRuleIsOffSaysSo() {
    fixture
        .getOutcome()
        .apply(
            MicropolisTool.WIND.beginStroke(
                fixture.getCity().getToolTarget(),
                ToolOutcomeFixture.TILE.getX(),
                ToolOutcomeFixture.TILE.getY()));

    assertThat(fixture.getFeedback().getEvents()).containsExactly("TOOL_NOT_OFFERED", "UHUH");
  }
}
