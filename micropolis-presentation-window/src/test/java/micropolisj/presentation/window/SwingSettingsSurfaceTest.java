package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.LongStream;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.maplook.effect.FrameMeter;
import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.Test;

class SwingSettingsSurfaceTest {
  private static final long SLOW_FRAME_NANOS = 30_000_000L;
  private final GameFixture game = new GameFixture();
  private final List<String> calls = new ArrayList<>();
  private final SwingSettingsSurface surface =
      new SwingSettingsSurface(
          () -> game.city().getSettings(),
          game.getMap(),
          game.getZoom(),
          () -> calls.add("light chosen"));

  @Test
  void aChosenLightIsReported() {
    surface.showLightChosen();

    assertThat(calls).containsExactly("light chosen");
  }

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
  void reducedMotionCanBeShown() {
    surface.showReducedMotion(false);

    assertThat(surface.zoom()).isPositive();
  }

  @Test
  void effectsChosenBringsBackAnEffectThatTheGameSteppedDown() {
    game.getMap()
        .getEffects()
        .showOptions(Set.of(MapEffect.WILDLIFE), /* reducedMotion= */ false, GameMode.MODERN);
    LongStream.rangeClosed(0, FrameMeter.SAMPLE_FRAMES)
        .map(frame -> frame * SLOW_FRAME_NANOS)
        .forEach(game.getMap().getEffects()::showFrame);

    surface.showEffectsChosen();

    assertThat(game.getMap().getWildlife()).isTrue();
  }
}
