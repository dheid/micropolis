package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import org.junit.jupiter.api.Test;

class ToolOutcomeDemolitionTest {
  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();

  @Test
  void asksWithTheWarningOfTheStroke() {
    MicropolisTool.POWERPLANT.beginStroke(fixture.getCity().getToolTarget(), 10, 10).apply();

    fixture
        .getOutcome()
        .apply(MicropolisTool.BULLDOZER.beginStroke(fixture.getCity().getToolTarget(), 10, 10));

    assertThat(fixture.getFeedback().getWarning())
        .isEqualTo(new DemolitionWarning(18, /* undoable= */ false));
  }
}
