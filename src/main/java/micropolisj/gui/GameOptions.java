package micropolisj.gui;

import java.util.Objects;
import micropolisj.engine.GameLevel;

/**
 * The options a player can edit in the settings dialog. Out-of-range values are normalized because
 * they may come from a hand-edited preferences file. An empty language follows the system.
 */
record GameOptions(
    boolean sound,
    int difficulty,
    String language,
    int zoom,
    InterpolationMode interpolation,
    boolean reducedMotion) {

  private static final int DEFAULT_ZOOM = 16;

  GameOptions {
    Objects.requireNonNull(language, "language");
    Objects.requireNonNull(interpolation, "interpolation");
    difficulty = Math.max(GameLevel.MIN_LEVEL, Math.min(difficulty, GameLevel.MAX_LEVEL));
    zoom = ZoomLevels.nearest(zoom);
  }

  static GameOptions defaults() {
    return new GameOptions(
        true, GameLevel.MIN_LEVEL, "", DEFAULT_ZOOM, InterpolationMode.BILINEAR, false);
  }

  GameOptions withSound(boolean newSound) {
    return new GameOptions(newSound, difficulty, language, zoom, interpolation, reducedMotion);
  }

  GameOptions withInterpolation(InterpolationMode newMode) {
    return new GameOptions(sound, difficulty, language, zoom, newMode, reducedMotion);
  }

  GameOptions withDifficultyAndZoom(int newDifficulty, int newZoom) {
    return new GameOptions(sound, newDifficulty, language, newZoom, interpolation, reducedMotion);
  }
}
