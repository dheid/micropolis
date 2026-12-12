package micropolisj.gui;

import java.util.function.Supplier;
import micropolisj.engine.Micropolis;
import micropolisj.gui.render.InterpolationMode;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.gui.setting.GameOptions;
import micropolisj.gui.setting.UserSettings;

/** The changes the player makes to the preferences of the game. */
final class SettingsActions {
  private final Supplier<Micropolis> city;
  private final UserSettings settings;
  private final MicropolisDrawingArea map;
  private final ZoomController zoom;
  private final Runnable optionsChanged;

  SettingsActions(
      Supplier<Micropolis> city,
      UserSettings settings,
      MicropolisDrawingArea map,
      ZoomController zoom,
      Runnable optionsChanged) {
    this.city = city;
    this.settings = settings;
    this.map = map;
    this.zoom = zoom;
    this.optionsChanged = optionsChanged;
  }

  void toggleSound() {
    settings.setOptions(settings.options().withSound(!settings.options().sound()));
    settings.store();
    optionsChanged.run();
  }

  void setSmoothScaling(boolean smooth) {
    InterpolationMode mode =
        smooth ? InterpolationMode.BILINEAR : InterpolationMode.NEAREST_NEIGHBOR;
    settings.setOptions(settings.options().withInterpolation(mode));
    settings.store();
    map.setInterpolationMode(mode);
    optionsChanged.run();
  }

  /** The options in effect now; a loaded city brings its own difficulty. */
  GameOptions currentOptions() {
    return settings.options().withDifficultyAndZoom(city.get().getGameLevel(), map.getTileWidth());
  }

  void apply(GameOptions options) {
    settings.setOptions(options);
    settings.store();
    city.get().setGameLevel(options.difficulty());
    zoom.zoomTo(options.zoom());
    map.setInterpolationMode(options.interpolation());
    map.setReducedMotion(options.reducedMotion());
    optionsChanged.run();
  }
}
