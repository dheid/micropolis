package micropolisj.gui.setting;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gui.platform.InterfaceTheme;
import micropolisj.gui.render.InterpolationMode;
import org.junit.jupiter.api.Test;

class GameOptionsTest {

  @Test
  void changesOnlyTheSound() {
    assertThat(GameOptions.defaults().withSound(false))
        .isEqualTo(
            new GameOptions(
                false,
                0,
                "",
                16,
                InterpolationMode.BILINEAR,
                false,
                0,
                true,
                InterfaceTheme.LIGHT,
                WheelMode.AUTOMATIC));
  }

  @Test
  void changesOnlyTheInterpolationMode() {
    assertThat(GameOptions.defaults().withInterpolation(InterpolationMode.NEAREST_NEIGHBOR))
        .isEqualTo(
            new GameOptions(
                true,
                0,
                "",
                16,
                InterpolationMode.NEAREST_NEIGHBOR,
                false,
                0,
                true,
                InterfaceTheme.LIGHT,
                WheelMode.AUTOMATIC));
  }

  @Test
  void changesOnlyDifficultyAndZoom() {
    assertThat(GameOptions.defaults().withDifficultyAndZoom(2, 24))
        .isEqualTo(
            new GameOptions(
                true,
                2,
                "",
                24,
                InterpolationMode.BILINEAR,
                false,
                0,
                true,
                InterfaceTheme.LIGHT,
                WheelMode.AUTOMATIC));
  }

  @Test
  void movesByDefault() {
    assertThat(GameOptions.defaults().reducedMotion()).isFalse();
  }
}
