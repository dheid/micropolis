package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.setting.InterpolationMode;
import org.junit.jupiter.api.Test;

/** The options menu, which also switches how the map is scaled. */
class OptionsMenuTest {
  private static final String OPTIONS = "menu.options";
  private static final String SMOOTH_SCALING = "menu.options.smooth_scaling";

  private final MenuBarFixture fixture = new MenuBarFixture();

  @Test
  void turningSmoothScalingOffKeepsThePixelsSharp() {
    fixture
        .getBar()
        .showOptions(
            fixture.getGame().city().getSettings().getOptions(),
            /* soundOn= */ true,
            /* announcesScenario= */ false,
            InterpolationMode.BILINEAR,
            /* undo= */ false);

    fixture.item(OPTIONS, SMOOTH_SCALING).doClick();

    assertThat(fixture.getGame().getMap().getInterpolationMode())
        .isEqualTo(InterpolationMode.NEAREST_NEIGHBOR);
  }
}
