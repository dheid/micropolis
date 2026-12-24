package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The palette offers the landmarks below all other tools, with their rule (#265). */
class LandmarkPaletteTest {

  private final ToolPaletteModel model = new ToolPaletteModel(tool -> {});

  @Test
  void offersTheLandmarksInARowOfTheirOwnAtTheEnd() {
    model.offer(rule -> true);

    assertThat(model.offeredRows()).last().isEqualTo(List.of(MicropolisTool.LANDMARK));
  }

  @Test
  void leavesTheLandmarksOutWithoutTheirRule() {
    model.offer(rule -> rule != CityRule.LANDMARK_REWARDS);

    assertThat(model.offeredRows()).doesNotContain(List.of(MicropolisTool.LANDMARK));
  }

  @Test
  void showsNoPrice() {
    model.offer(rule -> true);
    model.select(MicropolisTool.LANDMARK);

    assertThat(model.cost()).isEmpty();
  }
}
