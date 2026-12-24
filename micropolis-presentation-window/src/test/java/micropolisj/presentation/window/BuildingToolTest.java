package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.PointerButton;
import org.junit.jupiter.api.Test;

/** Building and bulldozing with the tool controller. */
class BuildingToolTest {
  private final ToolFixture fixture = new ToolFixture();

  private void bulldozePowerPlant() {
    fixture.flatLand();
    MicropolisTool.POWERPLANT.beginStroke(fixture.getCity().getToolTarget(), 10, 10).apply();
    fixture.getTools().setTool(MicropolisTool.BULLDOZER);
    fixture.click(PointerButton.PRIMARY);
  }

  @Test
  void buildingPlaysASound() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.click(PointerButton.PRIMARY);

    assertThat(fixture.getFeedback().getEvents()).containsExactly("built with ROADS", "built");
  }

  @Test
  void missingFundsAreExplained() {
    fixture.flatLand();
    fixture.getCity().getBudget().setTotalFunds(0);
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.click(PointerButton.PRIMARY);

    assertThat(fixture.getFeedback().getEvents()).containsExactly("INSUFFICIENT_FUNDS", "SORRY");
  }

  @Test
  void keepsALargeBuildingWhenThePlayerDeclines() {
    bulldozePowerPlant();

    assertThat(fixture.getFeedback().getEvents()).containsExactly("demolish?");
  }

  @Test
  void bulldozesALargeBuildingOnceThePlayerConfirms() {
    fixture.getFeedback().setDemolitionConfirmed(true);
    bulldozePowerPlant();

    assertThat(fixture.getFeedback().getEvents())
        .containsExactly("demolish?", "built with BULLDOZER", "built");
  }
}
