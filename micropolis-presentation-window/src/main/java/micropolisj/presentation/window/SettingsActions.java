package micropolisj.presentation.window;

import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.CitySettings;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.subsystem.platform.InterfaceLook;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** The changes the player makes to the preferences of the game. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class SettingsActions {
  private final Supplier<CitySettings> choices;
  private final UserSettings settings;
  private final MicropolisDrawingArea map;
  private final ZoomController zoom;
  private final Runnable optionsChanged;

  void toggleSound() {
    settings.setOptions(settings.getOptions().withSound(!settings.getOptions().sound()));
    settings.store();
    optionsChanged.run();
  }

  void setSmoothScaling(boolean smooth) {
    InterpolationMode mode =
        smooth ? InterpolationMode.BILINEAR : InterpolationMode.NEAREST_NEIGHBOR;
    settings.setOptions(settings.getOptions().withInterpolation(mode));
    settings.store();
    map.setInterpolationMode(mode);
    optionsChanged.run();
  }

  /** The options in effect now; a loaded city brings its own difficulty. */
  GameOptions currentOptions() {
    return settings
        .getOptions()
        .withDifficultyAndZoom(choices.get().getOptions().gameLevel(), map.getTileWidth());
  }

  void apply(GameOptions options) {
    settings.setOptions(options);
    settings.store();
    choices.get().setGameLevel(options.difficulty());
    zoom.zoomTo(options.zoom());
    map.setInterpolationMode(options.interpolation());
    map.setReducedMotion(options.reducedMotion());
    InterfaceLook.reduceMotion(options.reducedMotion());
    InterfaceLook.apply(options.theme());
    optionsChanged.run();
  }
}
