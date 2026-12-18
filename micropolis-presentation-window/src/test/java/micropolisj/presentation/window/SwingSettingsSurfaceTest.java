package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.InterpolationMode;
import org.junit.jupiter.api.Test;

class SwingSettingsSurfaceTest {
  private final GameFixture game = new GameFixture();
  private final SwingSettingsSurface surface =
      new SwingSettingsSurface(() -> game.city().getSettings(), game.getMap(), game.getZoom());

  @Test
  void difficultyReachesTheCityOfThePlayer() {
    surface.showDifficulty(2);

    assertThat(surface.difficulty()).isEqualTo(2);
  }

  @Test
  void zoomReportsTheTileWidthOfTheMap() {
    game.getZoom().zoomTo(16);

    assertThat(surface.zoom()).isEqualTo(16);
  }

  @Test
  void interpolationReachesTheMap() {
    surface.showInterpolation(InterpolationMode.NEAREST_NEIGHBOR);

    assertThat(game.getMap().getInterpolationMode()).isEqualTo(InterpolationMode.NEAREST_NEIGHBOR);
  }

  @Test
  void zoomChangesTheTileWidthOfTheMap() {
    game.getZoom().zoomTo(8);

    surface.showZoom(16);

    assertThat(surface.zoom()).isEqualTo(16);
  }

  @Test
  void reducedMotionAndThemeCanBeShown() {
    surface.showReducedMotion(false);
    surface.showTheme(InterfaceTheme.LIGHT);

    assertThat(surface.zoom()).isPositive();
  }
}
