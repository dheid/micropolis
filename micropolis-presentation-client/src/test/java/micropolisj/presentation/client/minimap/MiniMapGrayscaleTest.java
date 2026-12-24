package micropolisj.presentation.client.minimap;

import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.POWERBASE;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.ZoneFilter;
import org.junit.jupiter.api.Test;

/** The colors of the small map stay apart without their hue (AGENTS.md 6.4). */
class MiniMapGrayscaleTest {
  private static final double NEEDED_CONTRAST = 1.5;

  // relative luminance and contrast ratio as WCAG 2.2 defines them
  private static double luminance(int argb) {
    return 0.2126 * linear(argb >> 16) + 0.7152 * linear(argb >> 8) + 0.0722 * linear(argb);
  }

  private static double linear(int channel) {
    double value = (channel & 0xff) / 255.0;
    return value <= 0.040_45 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
  }

  /** The contrast of each color to the next, below 1 where the next one is lighter. */
  private static List<Double> stepsDown(List<Integer> colors) {
    List<Double> steps = new ArrayList<>();
    for (int i = 1; i < colors.size(); i++) {
      steps.add((luminance(colors.get(i - 1)) + 0.05) / (luminance(colors.get(i)) + 0.05));
    }
    return steps;
  }

  private static int powerColor(MapSource city) {
    return MiniMapScene.cellAt(city, MapState.POWER_OVERLAY, ZoneFilter.open(), 1, 1).argb();
  }

  @Test
  void levelsGetDarkerFromLowToHigh() {
    assertThat(stepsDown(MiniMapLevels.LEVELS))
        .allSatisfy(step -> assertThat(step).isGreaterThanOrEqualTo(NEEDED_CONTRAST));
  }

  @Test
  void ratesOfGrowthGetLighterFromFallingToRising() {
    assertThat(stepsDown(MiniMapLevels.GROWTHS.reversed()))
        .allSatisfy(step -> assertThat(step).isGreaterThanOrEqualTo(NEEDED_CONTRAST));
  }

  @Test
  void aLargerChangeIsDarkerInEachDirection() {
    assertThat(
            List.of(
                stepsDown(MiniMapLevels.CHANGES.subList(0, 2)).getFirst(),
                stepsDown(MiniMapLevels.CHANGES.subList(2, 4).reversed()).getFirst()))
        // the falls run from dark to light, so their step down is below 1
        .satisfiesExactly(
            fall -> assertThat(fall).isLessThanOrEqualTo(1 / NEEDED_CONTRAST),
            rise -> assertThat(rise).isLessThanOrEqualTo(1 / NEEDED_CONTRAST));
  }

  @Test
  void theHatchStandsOutOnEveryFallingColor() {
    assertThat(MiniMapLevels.CHANGES.subList(0, 2))
        .allSatisfy(color ->
            assertThat((luminance(color) + 0.05) / (luminance(0xff000000) + 0.05))
                .isGreaterThanOrEqualTo(3));
  }

  @Test
  void poweredConductorAndUnpoweredDifferInLightness() {
    List<Integer> colors =
        List.of(
            powerColor(FixedMap.poweredOrNot(HOSPITAL, /* powered= */ true)),
            powerColor(FixedMap.uniform(POWERBASE)),
            powerColor(FixedMap.poweredOrNot(HOSPITAL, /* powered= */ false)));

    assertThat(stepsDown(colors))
        .allSatisfy(step -> assertThat(step).isGreaterThanOrEqualTo(NEEDED_CONTRAST));
  }
}
